// src/main/java/com/project/user/UserController.java
package com.project.user;

import com.project.user.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/users")    // base path for all endpoints in this controller
public class UserController {
    private final UserService svc;
    private final UserRepository repo;

    public UserController(UserService svc, UserRepository repo) {
        this.svc = svc;
        this.repo = repo;
    }

    // get list of all users
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER_EDIT')")
    public List<UserResponse> list() {
        return svc.listAll().stream().map(UserMapper::toDto).toList();
    }

    // get a specific user by id
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @userSecurity.isSelf(#id)")
    public UserResponse get(@PathVariable String id) {
        return UserMapper.toDto(svc.get(id));
    }

    //  get currently authenticated user (no id need)
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public UserResponse me(Authentication auth) {
        var u = repo.findByLoginIgnoreCase(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("user_not_found"));
        return UserMapper.toDto(u);
    }

    // CREATE / UPDATE / DELETE

    // create a new user(ADMIN)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> create(@RequestBody @Valid CreateUserRequest r) {
        var saved = svc.create(r);
        return ResponseEntity.status(HttpStatus.CREATED).body(UserMapper.toDto(saved));
    }

    // update any user(ADMIN)
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse updateAdmin(@PathVariable String id, @RequestBody @Valid UpdateUserRequest r) {
        return UserMapper.toDto(svc.updateAdmin(id, r));
    }

    // update own profile (any authenticated user)
    @PatchMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public UserResponse updateSelf(@RequestBody @Valid SelfUpdateRequest r, Authentication auth) {
        var u = repo.findByLoginIgnoreCase(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("user_not_found"));
        return UserMapper.toDto(svc.updateSelf(u.getId(), r));
    }

    // delete a user (ADMIN)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        svc.delete(id);
        return ResponseEntity.noContent().build();
    }

    //PASSWORD

    @PostMapping("/{id}/password")
    @PreAuthorize("hasRole('ADMIN') or @userSecurity.isSelf(#id)")
    public ResponseEntity<Void> changePasswordAdminOrSelf(@PathVariable String id,
                                                          @RequestBody @Valid ChangePasswordRequest r) {
        svc.changePassword(id, r);
        return ResponseEntity.noContent().build();
    }

    // change own password
    @PostMapping("/me/password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> changeMyPassword(@RequestBody @Valid ChangePasswordRequest r,
                                                 Authentication auth) {
        var u = repo.findByLoginIgnoreCase(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("user_not_found"));
        svc.changePassword(u.getId(), r);
        return ResponseEntity.noContent().build();
    }
}
