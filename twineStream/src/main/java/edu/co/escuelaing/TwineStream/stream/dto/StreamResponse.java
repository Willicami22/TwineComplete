package edu.co.escuelaing.TwineStream.stream.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StreamResponse {
    private String postId;
    private String content;
    private LocalDateTime date;
    private int likeCount;
    private List<MediaInfo> files;
    private int commentCount;
    private String userId;
    private String username;
    private String avatarUrl;
}
