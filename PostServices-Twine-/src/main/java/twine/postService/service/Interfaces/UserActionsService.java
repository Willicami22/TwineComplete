package twine.postService.service.Interfaces;



import twine.postService.dto.CommentDTO;
import twine.postService.dto.Request.CommentRequest;
import twine.postService.dto.Request.PostRequest;

import java.util.List;

public interface UserActionsService {
    void likePost(String userId,String postId);
    void repostPost(String userId, PostRequest request);
    void commentPost(String userId,String postId, CommentRequest request);
    void unlikePost(String userId,String postId);
    void undoRepost(String userId,String postId);
    List<CommentDTO> getComments(String postId);
}
