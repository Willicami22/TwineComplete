package edu.co.escuelaing.Twine.post.service.Interfaces;

import edu.co.escuelaing.Twine.post.dto.Request.EditPostRequest;
import edu.co.escuelaing.Twine.post.dto.Request.PostRequest;
import edu.co.escuelaing.Twine.post.dto.Response.PostResponse;

import java.util.List;

public interface PostService {
    PostResponse createPost(String userId, PostRequest content);
    void deletePost(String postId, String requesterId);
    PostResponse editPost(String postId, String requesterId, EditPostRequest content);
    List<PostResponse> getPostsByUserId(String userId);
    List<PostResponse> getAllPosts();
    PostResponse getPostById(String postId);
}
