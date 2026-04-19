package com.project.user.dto;

import jakarta.validation.constraints.*;

//DTO for self update
public class SelfUpdateRequest {
    @Email @Size(max=255) public String email;
    @Size(max=100) public String firstName;
    @Size(max=100) public String lastName;
    @Pattern(
            regexp = "(^$)|(^\\+48\\s?\\d{3}\\s?\\d{3}\\s?\\d{3}$)",
            message = "phone must be empty or +48 123 456 789"
    )
    public String phone;
    public String avatarUrl;
}