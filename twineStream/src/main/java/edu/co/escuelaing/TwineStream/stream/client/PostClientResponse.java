package edu.co.escuelaing.TwineStream.stream.client;

import edu.co.escuelaing.TwineStream.stream.dto.MediaInfo;

import java.time.LocalDateTime;
import java.util.List;

public record PostClientResponse(
        String postId,
        String userId,
        String content,
        LocalDateTime date,
        int likeCount,
        int commentCount,
        List<MediaInfo> files
) {}
