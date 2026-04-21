package edu.co.escuelaing.Twine.post.dto.Request;

import edu.co.escuelaing.Twine.post.domain.Media;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Request body to add a comment to a post")
public record CommentRequest(

    @Schema(description = "Text content of the comment", example = "Great post!")
    String content,

    @Schema(description = "Optional list of media attachments for the comment")
    List<Media> files
) {}
