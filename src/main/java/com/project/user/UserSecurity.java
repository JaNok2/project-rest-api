package com.project.user;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class UserSecurity {
    private final UserRepository repo;
    public UserSecurity(UserRepository repo) { this.repo = repo; }

    // checks if the given userId belongs to the currently authenticated user
    public boolean isSelf(String userId) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false; // no authentication = not self
        return repo.findById(userId)
                .map(u -> u.getLogin().equalsIgnoreCase(auth.getName()))
                .orElse(false); // user not found
    }
}
