package com.project.user.dto;

import com.project.user.Role;

// DTO for sending user data in API responses
public record UserResponse(
        String id, String login, String email, String firstName, String lastName,
        String phone, Role role, String avatarUrl, String createdAt, String updatedAt
) {}
