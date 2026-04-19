package com.project.user;

import com.project.user.dto.UserResponse;

// utility class for mapping User entity to UserResponse DTO
public class UserMapper {
    //convert
    public static UserResponse toDto(User u) {
        return new UserResponse(
                u.getId(), u.getLogin(), u.getEmail(), u.getFirstName(), u.getLastName(),
                u.getPhone(), u.getRole(), u.getAvatarUrl(),
                u.getCreatedAt()==null?null:u.getCreatedAt().toString(),
                u.getUpdatedAt()==null?null:u.getUpdatedAt().toString()
        );
    }
}