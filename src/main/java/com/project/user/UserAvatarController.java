package com.project.user;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserAvatarController {

    private final UserRepository repo;
    public UserAvatarController(UserRepository r){ this.repo = r; }

    // avatars directory path
    @Value("${app.avatars-dir}")
    private String avatarsDir;

    private Path avaDir() {
        return Paths.get(avatarsDir).toAbsolutePath().normalize();
    }

    private static final Map<String, String> ALLOWED_TYPES = Map.of(
            "image/jpeg", "jpg",
            "image/png",  "png",
            "image/webp", "webp",
            "image/gif",  "gif"
    );

    //limit 5md(picture)
    private static final long MAX_BYTES = 5L * 1024 * 1024;

    // upload user avatar (admin or self only)
    @PostMapping(path = "/{id}/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> upload(@PathVariable String id,
                                    @RequestParam("file") MultipartFile file,
                                    Authentication auth) throws IOException {
        var user = repo.findById(id).orElseThrow();
        // only admin or the same user can upload
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && !user.getLogin().equalsIgnoreCase(auth.getName())) {
            return ResponseEntity.status(403).body("forbidden");
        }

        // validation: empty, too large, invalid type
        if (file == null || file.isEmpty()) return ResponseEntity.badRequest().body("file is empty");
        if (file.getSize() > MAX_BYTES) return ResponseEntity.badRequest().body("file too large (max 5MB)");

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.containsKey(contentType.toLowerCase())) {
            return ResponseEntity.badRequest().body("only images (jpg, png, webp, gif) are allowed");
        }

        // resolve extension from content type or filename
        String ext = ALLOWED_TYPES.get(contentType.toLowerCase());
        if (!StringUtils.hasText(ext)) {
            String fromName = StringUtils.getFilenameExtension(file.getOriginalFilename());
            ext = (fromName != null) ? fromName.toLowerCase() : "jpg";
        }

        Files.createDirectories(avaDir());

        String filename = UUID.randomUUID() + "." + ext;
        Path target = avaDir().resolve(filename).normalize();
        if (!target.startsWith(avaDir())) return ResponseEntity.badRequest().body("invalid file path");

        file.transferTo(target);

        if (!Files.exists(target) || Files.size(target) == 0) {
            return ResponseEntity.status(500).body("saved empty/missing file");
        }

        // build public URL for avatar
        String publicUrl = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/static/avatars/")
                .path(filename)
                .toUriString();

        user.setAvatarUrl(publicUrl);
        repo.save(user);

        return ResponseEntity.ok(publicUrl);
    }

    // delete user avatar (admin or self only)
    @DeleteMapping("/{id}/avatar")
    public ResponseEntity<?> delete(@PathVariable String id, Authentication auth) throws IOException {
        var user = repo.findById(id).orElseThrow();

        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && !user.getLogin().equalsIgnoreCase(auth.getName())) {
            return ResponseEntity.status(403).body("forbidden");
        }

        String url = user.getAvatarUrl();
        if (url == null || url.isBlank()) return ResponseEntity.ok("no avatar");

        // ожидаем /static/avatars/<filename>
        String prefix = "/static/avatars/";
        String filename = null;

        if (url.startsWith("http")) {
            int idx = url.indexOf(prefix);
            if (idx >= 0) filename = url.substring(idx + prefix.length());
        } else if (url.startsWith(prefix)) {
            filename = url.substring(prefix.length());
        }

        if (filename != null && !filename.isBlank()) {
            Path path = avaDir().resolve(filename).normalize();
            if (path.startsWith(avaDir()) && Files.exists(path)) {
                try {
                    Files.delete(path);
                } catch (IOException e) {
                    return ResponseEntity.status(409).body("cannot delete file: " + e.getMessage());
                }
            }
        }

        user.setAvatarUrl(null);
        repo.save(user);
        return ResponseEntity.ok("deleted");
    }

    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public ResponseEntity<?> handleMaxSize() {
        return ResponseEntity.badRequest().body("file too large");
    }

    @ExceptionHandler(IOException.class)
    public ResponseEntity<?> handleIO(IOException ex) {
        return ResponseEntity.status(500).body("io error: " + ex.getMessage());
    }
}
