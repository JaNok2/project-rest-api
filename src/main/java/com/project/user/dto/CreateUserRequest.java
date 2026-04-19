package com.project.user.dto;

import com.project.user.Role;
import jakarta.validation.constraints.*;

//DTO for user create
public class CreateUserRequest {
    @NotBlank @Size(max=50) public String login;
    @NotBlank @Email @Size(max=255) public String email;
    @NotBlank @Size(max=100) public String firstName;
    @NotBlank @Size(max=100) public String lastName;
    @Pattern(
            regexp = "(^$)|(^\\+48\\s?\\d{3}\\s?\\d{3}\\s?\\d{3}$)",
            message = "phone must be empty or +48 123 456 789"
    )
    public String phone;
    public Role role = Role.USER;                 // ADMIN / USER_EDIT / USER
    @NotBlank @Size(min=6, max=100) public String password;
    public String confirmPassword;
}
