// src/main/java/com/project/notify/NotificationController.java
package com.project.notify;

import com.project.notify.dto.NotificationDto;
import com.project.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@PreAuthorize("isAuthenticated()")
public class NotificationController {
    private final NotificationRepository repo;
    private final UserRepository users;

    public NotificationController(NotificationRepository r, UserRepository u){
        this.repo=r; this.users=u;
    }

    private com.project.user.User me(Authentication auth){
        return users.findByLoginIgnoreCase(auth.getName()).orElseThrow();
    }

    @GetMapping
    public List<NotificationDto> list(@RequestParam(defaultValue="false") boolean onlyUnread,
                                      Authentication auth) {
        var user = me(auth);
        var list = onlyUnread ? repo.findUnreadFor(user) : repo.findAllFor(user);
        return list.stream().map(n -> new NotificationDto(
                n.getId(),
                n.getType(),
                n.getTitle(),
                n.getBody(),
                n.getEvent() != null ? n.getEvent().getId() : null,
                n.getCreatedAt(),
                n.getReadAt()!=null
        )).toList();
    }

    @GetMapping("/count")
    public ResponseEntity<?> count(Authentication auth) {
        var user = me(auth);
        long c = repo.countUnread(user);
        return ResponseEntity.ok(java.util.Map.of("unread", c));
    }

    @PostMapping("/{id}/read")
    @Transactional
    public ResponseEntity<?> markRead(@PathVariable long id, Authentication auth) {
        var user = me(auth);
        var n = repo.findById(id).orElseThrow();
        if (!n.getUser().getId().equals(user.getId())) return ResponseEntity.status(403).build();
        if (n.getReadAt()==null) n.setReadAt(java.time.Instant.now());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/read-all")
    public ResponseEntity<?> markAllRead(Authentication auth) {
        var user = me(auth);
        repo.markAllRead(user);
        return ResponseEntity.noContent().build();
    }
}
