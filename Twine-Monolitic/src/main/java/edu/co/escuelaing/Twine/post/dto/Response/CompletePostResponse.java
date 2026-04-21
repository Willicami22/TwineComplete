package edu.co.escuelaing.Twine.post.dto.Response;

import edu.co.escuelaing.Twine.post.domain.Media;
import edu.co.escuelaing.Twine.post.dto.CommentDTO;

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
