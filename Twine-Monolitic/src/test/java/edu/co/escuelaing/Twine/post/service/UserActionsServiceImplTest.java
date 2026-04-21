package edu.co.escuelaing.Twine.post.service;

import edu.co.escuelaing.Twine.post.domain.Interactions.Comment;
import edu.co.escuelaing.Twine.post.domain.Post;
import edu.co.escuelaing.Twine.post.dto.CommentDTO;
import edu.co.escuelaing.Twine.post.dto.Request.CommentRequest;
import edu.co.escuelaing.Twine.post.dto.Request.PostRequest;
import edu.co.escuelaing.Twine.post.repository.PostRepository;
import edu.co.escuelaing.Twine.post.service.Implementations.UserActionsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserActionsServiceImplTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private UserActionsServiceImpl userActionsService;

    private Post samplePost;

    @BeforeEach
    void setUp() {
        samplePost = Post.builder()
                .postId("post-1")
                .userId("user-1")
                .date(LocalDateTime.now())
                .postContent("Hello World")
                .likeCount(0)
                .likes(new HashSet<>())
                .comments(new ArrayList<>())
                .build();
    }

    // -------------------------------------------------------------------------
    // likePost
    // -------------------------------------------------------------------------

    @Test
    void likePost_addsLikeAndIncrementsCount() {
        when(postRepository.findById("post-1")).thenReturn(Optional.of(samplePost));

        userActionsService.likePost("user-2", "post-1");

        assertThat(samplePost.getLikes()).contains("user-2");
        assertThat(samplePost.getLikeCount()).isEqualTo(1);
        verify(postRepository).save(samplePost);
    }

    @Test
    void likePost_idempotent_doesNotDoubleLike() {
        samplePost.getLikes().add("user-2");
        samplePost.setLikeCount(1);
        when(postRepository.findById("post-1")).thenReturn(Optional.of(samplePost));

        userActionsService.likePost("user-2", "post-1");

        assertThat(samplePost.getLikeCount()).isEqualTo(1);
        verify(postRepository, never()).save(any());
    }

    @Test
    void likePost_initializesNullLikesSet() {
        samplePost.setLikes(null);
        when(postRepository.findById("post-1")).thenReturn(Optional.of(samplePost));

        userActionsService.likePost("user-2", "post-1");

        assertThat(samplePost.getLikes()).contains("user-2");
        assertThat(samplePost.getLikeCount()).isEqualTo(1);
        verify(postRepository).save(samplePost);
    }

    @Test
    void likePost_postNotFound_throwsException() {
        when(postRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userActionsService.likePost("user-1", "missing"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Post not found");
    }

    // -------------------------------------------------------------------------
    // unlikePost
    // -------------------------------------------------------------------------

    @Test
    void unlikePost_removesLikeAndDecrementsCount() {
        samplePost.getLikes().add("user-2");
        samplePost.setLikeCount(1);
        when(postRepository.findById("post-1")).thenReturn(Optional.of(samplePost));

        userActionsService.unlikePost("user-2", "post-1");

        assertThat(samplePost.getLikes()).doesNotContain("user-2");
        assertThat(samplePost.getLikeCount()).isEqualTo(0);
        verify(postRepository).save(samplePost);
    }

    @Test
    void unlikePost_notPreviouslyLiked_isNoOp() {
        when(postRepository.findById("post-1")).thenReturn(Optional.of(samplePost));

        userActionsService.unlikePost("user-2", "post-1");

        assertThat(samplePost.getLikeCount()).isEqualTo(0);
        verify(postRepository, never()).save(any());
    }

    @Test
    void unlikePost_nullLikesSet_isNoOp() {
        samplePost.setLikes(null);
        when(postRepository.findById("post-1")).thenReturn(Optional.of(samplePost));

        userActionsService.unlikePost("user-2", "post-1");

        verify(postRepository, never()).save(any());
    }

    @Test
    void unlikePost_postNotFound_throwsException() {
        when(postRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userActionsService.unlikePost("user-1", "missing"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Post not found");
    }

    // -------------------------------------------------------------------------
    // commentPost
    // -------------------------------------------------------------------------

    @Test
    void commentPost_addsCommentToPost() {
        CommentRequest req = new CommentRequest("Nice post!", null);
        when(postRepository.findById("post-1")).thenReturn(Optional.of(samplePost));

        userActionsService.commentPost("user-2", "post-1", req);

        assertThat(samplePost.getComments()).hasSize(1);
        assertThat(samplePost.getComments().get(0).getComment()).isEqualTo("Nice post!");
        assertThat(samplePost.getComments().get(0).getUserId()).isEqualTo("user-2");
        verify(postRepository).save(samplePost);
    }

    @Test
    void commentPost_initializesNullCommentList() {
        samplePost.setComments(null);
        CommentRequest req = new CommentRequest("First!", null);
        when(postRepository.findById("post-1")).thenReturn(Optional.of(samplePost));

        userActionsService.commentPost("user-2", "post-1", req);

        assertThat(samplePost.getComments()).hasSize(1);
    }

    @Test
    void commentPost_multipleComments_allPreserved() {
        CommentRequest req = new CommentRequest("Second comment", null);
        Comment existing = Comment.builder()
                .interactionId("c-0").userId("user-3").comment("First!").build();
        samplePost.getComments().add(existing);
        when(postRepository.findById("post-1")).thenReturn(Optional.of(samplePost));

        userActionsService.commentPost("user-2", "post-1", req);

        assertThat(samplePost.getComments()).hasSize(2);
    }

    // -------------------------------------------------------------------------
    // getComments
    // -------------------------------------------------------------------------

    @Test
    void getComments_returnsMappedCommentDTOs() {
        Comment c = Comment.builder()
                .interactionId("c-1")
                .userId("user-2")
                .comment("Hello!")
                .date(LocalDateTime.now())
                .build();
        samplePost.setComments(List.of(c));
        when(postRepository.findById("post-1")).thenReturn(Optional.of(samplePost));

        List<CommentDTO> result = userActionsService.getComments("post-1");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCommentId()).isEqualTo("c-1");
        assertThat(result.get(0).getUserId()).isEqualTo("user-2");
        assertThat(result.get(0).getContent()).isEqualTo("Hello!");
    }

    @Test
    void getComments_nullComments_returnsEmptyList() {
        samplePost.setComments(null);
        when(postRepository.findById("post-1")).thenReturn(Optional.of(samplePost));

        List<CommentDTO> result = userActionsService.getComments("post-1");

        assertThat(result).isEmpty();
    }

    @Test
    void getComments_emptyComments_returnsEmptyList() {
        samplePost.setComments(new ArrayList<>());
        when(postRepository.findById("post-1")).thenReturn(Optional.of(samplePost));

        List<CommentDTO> result = userActionsService.getComments("post-1");

        assertThat(result).isEmpty();
    }

    // -------------------------------------------------------------------------
    // repostPost
    // -------------------------------------------------------------------------

    @Test
    void repostPost_savesNewPostWithCorrectFields() {
        PostRequest req = new PostRequest("Repost content", null, "original-post-1");

        userActionsService.repostPost("user-2", req);

        verify(postRepository).save(argThat(p ->
                "user-2".equals(p.getUserId()) &&
                "Repost content".equals(p.getPostContent()) &&
                "original-post-1".equals(p.getParentPostId())
        ));
    }

    @Test
    void repostPost_generatesUniquePostId() {
        PostRequest req = new PostRequest("Content", null, "parent-1");

        userActionsService.repostPost("user-2", req);

        verify(postRepository).save(argThat(p -> p.getPostId() != null && !p.getPostId().isEmpty()));
    }

    // -------------------------------------------------------------------------
    // undoRepost
    // -------------------------------------------------------------------------

    @Test
    void undoRepost_deletesByPostId() {
        userActionsService.undoRepost("user-1", "post-2");

        verify(postRepository).deleteById("post-2");
    }
}
