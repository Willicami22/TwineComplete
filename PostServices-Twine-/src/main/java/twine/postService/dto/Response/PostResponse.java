package twine.postService.dto.Response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PostResponse {
    private String postId;
    private String userId;
    private String content;
    private LocalDateTime date;
    private int likeCount;
    private int commentCount;
}
