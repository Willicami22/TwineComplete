package edu.co.escuelaing.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record SyncUserRequest(
        @NotBlank String username,
        @NotBlank @Email String email,
        String avatarUrl
) {}
