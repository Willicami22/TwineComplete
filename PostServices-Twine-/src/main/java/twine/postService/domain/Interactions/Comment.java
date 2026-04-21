package twine.postService.domain.Interactions;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import twine.postService.domain.Media;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Comment{
    private String interactionId;
    private String postId;
    private String userId;
    private LocalDateTime date;
    private String comment;
    private List<Media> files;
}
