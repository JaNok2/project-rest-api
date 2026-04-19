package com.project.auth;

import com.project.logs.AuthLogService;
import com.project.user.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository repo;
    private final org.springframework.security.crypto.password.PasswordEncoder enc;
    private final JwtUtil jwt;
    private final AuthLogService authLog;

    // request/response payloads for login
    public record LoginReq(@NotBlank String loginOrEmail, @NotBlank String password) {}
    public record LoginRes(String token, String login, String role) {}

    // POST /auth/login — authenticate and return JWT
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginReq req, HttpServletRequest r){
        String ip = Optional.ofNullable(r.getHeader("X-Forwarded-For")).orElse(r.getRemoteAddr());
        var v = req.loginOrEmail().trim();
        var u = repo.findByLoginOrEmail(v).orElse(null);
        // verify credentials
        if (u == null || !enc.matches(req.password(), u.getPasswordHash())) {
            authLog.error(v, ip, "bad_credentials");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        // generate JWT and return minimal profile
        String token = jwt.generate(u.getLogin(), u.getRole().name());
        authLog.success(u.getLogin(), ip);
        return ResponseEntity.ok(new LoginRes(token, u.getLogin(), u.getRole().name()));
    }

    // GET /auth/me — return current user's basic info
    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication auth){
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equalsIgnoreCase(auth.getName())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        var u = repo.findByLoginIgnoreCase(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user_not_found"));

        return ResponseEntity.ok(Map.of(
                "id", u.getId(),
                "login", u.getLogin(),
                "email", u.getEmail(),
                "firstName", u.getFirstName(),
                "lastName", u.getLastName(),
                "role", u.getRole().name()
        ));
    }
}
