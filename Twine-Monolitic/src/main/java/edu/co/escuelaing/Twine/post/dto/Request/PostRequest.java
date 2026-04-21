package edu.co.escuelaing.Twine.post.dto.Request;

import edu.co.escuelaing.Twine.post.domain.Media;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Request body to create a new post or repost")
public record PostRequest(

    @Schema(description = "Text content of the post", example = "Hello Twine!")
    String postContent,

    @Schema(description = "Optional list of media attachments")
    List<Media> files,

    @Schema(description = "ID of the original post when this is a repost; null for original posts", example = "664abc123def456")
    String parentPostId
) {}
