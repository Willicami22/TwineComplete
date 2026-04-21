package edu.co.escuelaing.Twine.post.dto;

import edu.co.escuelaing.Twine.post.domain.Media;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Schema(description = "A comment on a post")
public class CommentDTO {

    @Schema(description = "Unique comment identifier", example = "664cba987fed321")
    private String commentId;

    @Schema(description = "Auth0 subject ID of the comment author", example = "auth0|63f1a2b3c4d5e6f7")
    private String userId;

    @Schema(description = "Text content of the comment", example = "Great post!")
    private String content;

    @Schema(description = "Timestamp when the comment was created")
    private LocalDateTime date;

    @Schema(description = "Optional media attachments on the comment")
    private List<Media> files;
}
