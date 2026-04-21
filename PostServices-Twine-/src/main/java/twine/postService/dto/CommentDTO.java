package twine.postService.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import twine.postService.domain.Media;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class CommentDTO {
    private String commentId;
    private String userId;
    private String content;
    private LocalDateTime date;
    private List<Media> files;
}