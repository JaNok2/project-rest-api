package com.project.user.dto;

import com.project.user.Role;
import jakarta.validation.constraints.*;

//DTO for update user
public class UpdateUserRequest {
    @Email @Size(max=255) public String email;
    @Size(max=100) public String firstName;
    @Size(max=100) public String lastName;
    @Pattern(
            regexp = "(^$)|(^\\+48\\s?\\d{3}\\s?\\d{3}\\s?\\d{3}$)",
            message = "phone must be empty or +48 123 456 789"
    )
    public String phone;
    public Role role;
    public String avatarUrl;
}
