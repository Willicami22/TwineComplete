package edu.co.escuelaing.Twine.post.service.Implementations;

import edu.co.escuelaing.Twine.post.domain.Post;
import edu.co.escuelaing.Twine.post.dto.Request.EditPostRequest;
import edu.co.escuelaing.Twine.post.dto.Request.PostRequest;
import edu.co.escuelaing.Twine.post.dto.Response.PostResponse;
import edu.co.escuelaing.Twine.post.dto.Response.PostResponseMapper;
import edu.co.escuelaing.Twine.post.repository.PostRepository;
import edu.co.escuelaing.Twine.post.service.Interfaces.PostService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class PostServiceImpl implements PostService {
    private final PostRepository postRepository;
    private final PostResponseMapper postResponseMapper;

    @Override
    public PostResponse createPost(String userId, PostRequest request){
        String  id = System.currentTimeMillis()+"-"+userId+"-"+Thread.currentThread().threadId();

        Post Pos = Post.builder()
                .postId(id)
                .userId(userId)
                .date(java.time.LocalDateTime.now())
                .postContent(request.postContent())
                .files(request.files())
                .likeCount(0)
                .parentPostId(request.parentPostId())
                .build();
       return postResponseMapper.toPostResponse(postRepository.save(Pos)) ;
    }

    @Override
    public void deletePost(String postId, String requesterId) {
        Post post = postRepository.findById(postId).orElseThrow(() -> new RuntimeException("Post not found"));
        if (!post.getUserId().equals(requesterId)) {
            throw new RuntimeException("Forbidden: you are not the author of this post");
        }
        postRepository.delete(post);
    }

    @Override
    public PostResponse editPost(String postId, String requesterId, EditPostRequest content) {
        Post p = postRepository.findById(postId).orElseThrow(() -> new RuntimeException("Post not found"));
        if (!p.getUserId().equals(requesterId)) {
            throw new RuntimeException("Forbidden: you are not the author of this post");
        }
        p.setPostContent(content.postContent());
        p.setFiles(content.files());
        return postResponseMapper.toPostResponse(postRepository.save(p));
    }

    @Override
    public List<PostResponse> getPostsByUserId(String userId) {
        return postRepository.findByUserId(userId).stream().map(postResponseMapper::toPostResponse).toList();
    }

    @Override
    public List<PostResponse> getAllPosts() {
        return postRepository.findAll().stream().map(postResponseMapper::toPostResponse).toList();
    }

    @Override
    public PostResponse getPostById(String postId) {
        return postResponseMapper.toPostResponse(postRepository.findById(postId).orElseThrow(() -> new RuntimeException("Post not found")));
    }


}
