package twine.postService.service.Interfaces;


import twine.postService.dto.Request.EditPostRequest;
import twine.postService.dto.Request.PostRequest;
import twine.postService.dto.Response.PostResponse;

import java.util.List;

public interface PostService {
    PostResponse createPost(String userId, PostRequest content);
    void deletePost(String postId, String requesterId);
    PostResponse editPost(String postId, String requesterId, EditPostRequest content);
    List<PostResponse> getPostsByUserId(String userId);
    List<PostResponse> getAllPosts();
    PostResponse getPostById(String postId);
}
