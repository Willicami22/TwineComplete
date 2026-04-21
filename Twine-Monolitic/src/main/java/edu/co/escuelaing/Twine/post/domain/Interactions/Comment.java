package edu.co.escuelaing.Twine.post.domain.Interactions;


import edu.co.escuelaing.Twine.post.domain.Media;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
