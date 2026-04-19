package com.project.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// DTO for password change request
public class ChangePasswordRequest {
    public String oldPassword;
    @NotBlank @Size(min=6, max=100)
    public String newPassword;
    public String confirmNewPassword;
}
