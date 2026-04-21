package edu.co.escuelaing.Twine.stream.dto.Response;

import edu.co.escuelaing.Twine.post.domain.Media;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "A single item in the public stream feed, combining post data with author information")
public class StreamResponse {

    @Schema(description = "Unique post identifier", example = "664abc123def456")
    private String postId;

    @Schema(description = "Text content of the post", example = "Hello Twine!")
    private String postContent;

    @Schema(description = "Timestamp when the post was created")
    private LocalDateTime date;

    @Schema(description = "Total number of likes on the post", example = "42")
    private int likeCount;

    @Schema(description = "Media attachments on the post")
    private List<Media> files;

    @Schema(description = "Total number of comments on the post", example = "7")
    private int commentCount;

    @Schema(description = "Auth0 subject ID of the post author", example = "auth0|63f1a2b3c4d5e6f7")
    private String userId;

    @Schema(description = "Display name of the post author", example = "john_doe")
    private String username;

    @Schema(description = "URL of the author's profile picture", example = "https://cdn.example.com/avatars/john.jpg")
    private String avatarUrl;
}
