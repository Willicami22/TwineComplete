package edu.co.escuelaing.userservice.dto;

import java.time.Instant;

public record UserResponse(
        String id,
        String username,
        String email,
        String avatarUrl,
        Instant createdAt
) {}
