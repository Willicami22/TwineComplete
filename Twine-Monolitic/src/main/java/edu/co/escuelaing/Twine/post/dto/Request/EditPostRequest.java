package edu.co.escuelaing.Twine.post.dto.Request;

import edu.co.escuelaing.Twine.post.domain.Media;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Request body to update an existing post")
public record EditPostRequest(

    @Schema(description = "New text content for the post", example = "Updated post content")
    String postContent,

    @Schema(description = "Replacement list of media attachments (replaces all previous media)")
    List<Media> files
) {}
