package twine.postService.dto.Response;


import twine.postService.domain.Media;
import twine.postService.dto.CommentDTO;

import java.time.LocalDateTime;
import java.util.List;

public class CompletePostResponse {
    private String postId;
    private String userId;
    private String content;
    private LocalDateTime date;
    private List<Media> files;
    private int likeCount;
    private List<CommentDTO> comments;
}
