package edu.co.escuelaing.TwineStream.stream.client;

import java.time.Instant;

public record UserClientResponse(
        String id,
        String username,
        String email,
        String avatarUrl,
        Instant createdAt
) {}
