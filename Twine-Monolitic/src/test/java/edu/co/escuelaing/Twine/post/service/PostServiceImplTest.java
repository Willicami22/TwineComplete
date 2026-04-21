package edu.co.escuelaing.Twine.post.service;

import edu.co.escuelaing.Twine.post.domain.Post;
import edu.co.escuelaing.Twine.post.dto.Request.EditPostRequest;
import edu.co.escuelaing.Twine.post.dto.Request.PostRequest;
import edu.co.escuelaing.Twine.post.dto.Response.PostResponse;
import edu.co.escuelaing.Twine.post.dto.Response.PostResponseMapper;
import edu.co.escuelaing.Twine.post.repository.PostRepository;
import edu.co.escuelaing.Twine.post.service.Implementations.PostServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceImplTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private PostResponseMapper postResponseMapper;

    @InjectMocks
    private PostServiceImpl postService;

    private Post samplePost;
    private PostResponse sampleResponse;

    @BeforeEach
    void setUp() {
        samplePost = Post.builder()
                .postId("post-1")
                .userId("user-1")
                .date(LocalDateTime.now())
                .postContent("Hello World")
                .likeCount(0)
                .build();

        sampleResponse = new PostResponse("post-1", "user-1", "Hello World", LocalDateTime.now(), 0, 0);
    }

    @Test
    void createPost_savesAndReturnsResponse() {
        PostRequest req = new PostRequest("Hello World", null, null);
        when(postRepository.save(any(Post.class))).thenReturn(samplePost);
        when(postResponseMapper.toPostResponse(samplePost)).thenReturn(sampleResponse);

        PostResponse result = postService.createPost("user-1", req);

        assertThat(result).isEqualTo(sampleResponse);
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void createPost_setsUserIdAndContent() {
        PostRequest req = new PostRequest("My content", null, "parent-1");
        when(postRepository.save(argThat(p ->
                "user-1".equals(p.getUserId()) &&
                "My content".equals(p.getPostContent()) &&
                "parent-1".equals(p.getParentPostId())
        ))).thenReturn(samplePost);
        when(postResponseMapper.toPostResponse(samplePost)).thenReturn(sampleResponse);

        postService.createPost("user-1", req);

        verify(postRepository).save(argThat(p ->
                "user-1".equals(p.getUserId()) &&
                "My content".equals(p.getPostContent())
        ));
    }

    @Test
    void deletePost_ownerCanDelete() {
        when(postRepository.findById("post-1")).thenReturn(Optional.of(samplePost));

        postService.deletePost("post-1", "user-1");

        verify(postRepository).delete(samplePost);
    }

    @Test
    void deletePost_nonOwnerThrowsForbidden() {
        when(postRepository.findById("post-1")).thenReturn(Optional.of(samplePost));

        assertThatThrownBy(() -> postService.deletePost("post-1", "other-user"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Forbidden");

        verify(postRepository, never()).delete(any());
    }

    @Test
    void deletePost_notFoundThrowsException() {
        when(postRepository.findById("nonexistent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> postService.deletePost("nonexistent", "user-1"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Post not found");
    }

    @Test
    void editPost_ownerCanEdit() {
        EditPostRequest edit = new EditPostRequest("Updated content", null);
        when(postRepository.findById("post-1")).thenReturn(Optional.of(samplePost));
        when(postRepository.save(samplePost)).thenReturn(samplePost);
        when(postResponseMapper.toPostResponse(samplePost)).thenReturn(sampleResponse);

        PostResponse result = postService.editPost("post-1", "user-1", edit);

        assertThat(result).isEqualTo(sampleResponse);
        assertThat(samplePost.getPostContent()).isEqualTo("Updated content");
    }

    @Test
    void editPost_nonOwnerThrowsForbidden() {
        EditPostRequest edit = new EditPostRequest("Updated", null);
        when(postRepository.findById("post-1")).thenReturn(Optional.of(samplePost));

        assertThatThrownBy(() -> postService.editPost("post-1", "other-user", edit))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Forbidden");

        verify(postRepository, never()).save(any());
    }

    @Test
    void editPost_notFoundThrowsException() {
        EditPostRequest edit = new EditPostRequest("Updated", null);
        when(postRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> postService.editPost("missing", "user-1", edit))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Post not found");
    }

    @Test
    void getPostsByUserId_returnsMappedList() {
        when(postRepository.findByUserId("user-1")).thenReturn(List.of(samplePost));
        when(postResponseMapper.toPostResponse(samplePost)).thenReturn(sampleResponse);

        List<PostResponse> results = postService.getPostsByUserId("user-1");

        assertThat(results).hasSize(1).contains(sampleResponse);
    }

    @Test
    void getPostsByUserId_returnsEmptyListForUnknownUser() {
        when(postRepository.findByUserId("nobody")).thenReturn(List.of());

        List<PostResponse> results = postService.getPostsByUserId("nobody");

        assertThat(results).isEmpty();
    }

    @Test
    void getAllPosts_returnsMappedList() {
        when(postRepository.findAll()).thenReturn(List.of(samplePost));
        when(postResponseMapper.toPostResponse(samplePost)).thenReturn(sampleResponse);

        List<PostResponse> results = postService.getAllPosts();

        assertThat(results).hasSize(1).contains(sampleResponse);
    }

    @Test
    void getPostById_returnsResponse() {
        when(postRepository.findById("post-1")).thenReturn(Optional.of(samplePost));
        when(postResponseMapper.toPostResponse(samplePost)).thenReturn(sampleResponse);

        PostResponse result = postService.getPostById("post-1");

        assertThat(result).isEqualTo(sampleResponse);
    }

    @Test
    void getPostById_notFoundThrowsException() {
        when(postRepository.findById("bad")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> postService.getPostById("bad"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Post not found");
    }
}
