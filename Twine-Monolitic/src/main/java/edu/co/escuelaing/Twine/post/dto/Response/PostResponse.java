package edu.co.escuelaing.Twine.post.dto.Response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Represents a post returned by the API")
public class PostResponse {

    @Schema(description = "Unique post identifier", example = "664abc123def456")
    private String postId;

    @Schema(description = "Auth0 subject ID of the post author", example = "auth0|63f1a2b3c4d5e6f7")
    private String userId;

    @Schema(description = "Text content of the post", example = "Hello Twine!")
    private String content;

    @Schema(description = "Creation timestamp of the post")
    private LocalDateTime date;

    @Schema(description = "Total number of likes", example = "42")
    private int likeCount;

    @Schema(description = "Total number of comments", example = "7")
    private int commentCount;
}
