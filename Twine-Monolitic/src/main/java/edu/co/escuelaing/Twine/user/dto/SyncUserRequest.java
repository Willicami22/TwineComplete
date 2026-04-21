package edu.co.escuelaing.Twine.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request body to create or update a Twine user profile from Auth0 identity data")
public record SyncUserRequest(

    @Schema(description = "Desired display name in Twine", example = "john_doe")
    @NotBlank String username,

    @Schema(description = "User's email address from Auth0", example = "john@example.com")
    @NotBlank @Email String email,

    @Schema(description = "URL of the user's profile picture", example = "https://cdn.example.com/avatars/john.jpg")
    String avatarUrl
) {}
