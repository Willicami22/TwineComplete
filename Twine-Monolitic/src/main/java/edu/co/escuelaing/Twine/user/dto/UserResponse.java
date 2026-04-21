package edu.co.escuelaing.Twine.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "User profile returned by the API")
public record UserResponse(

    @Schema(description = "Internal Twine user ID (MongoDB ObjectId)", example = "664abc123def456789012345")
    String id,

    @Schema(description = "Display name", example = "john_doe")
    String username,

    @Schema(description = "Email address", example = "john@example.com")
    String email,

    @Schema(description = "Profile picture URL", example = "https://cdn.example.com/avatars/john.jpg")
    String avatarUrl,

    @Schema(description = "Account creation timestamp")
    Instant createdAt
) {}
