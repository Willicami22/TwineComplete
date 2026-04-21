package edu.co.escuelaing.Twine.stream.service;

import edu.co.escuelaing.Twine.post.domain.Post;
import edu.co.escuelaing.Twine.post.repository.PostRepository;
import edu.co.escuelaing.Twine.shared.exception.UserNotFoundException;
import edu.co.escuelaing.Twine.stream.dto.Response.StreamResponse;
import edu.co.escuelaing.Twine.stream.service.Implementations.StreamServiceImpl;
import edu.co.escuelaing.Twine.user.domain.User;
import edu.co.escuelaing.Twine.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StreamServiceImplTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private StreamServiceImpl streamService;

    private Post samplePost;
    private User sampleUser;

    @BeforeEach
    void setUp() {
        samplePost = Post.builder()
                .postId("post-1")
                .userId("user-1")
                .date(LocalDateTime.now())
                .postContent("Hello World")
                .likeCount(5)
                .build();

        sampleUser = new User("user-1", "johndoe", "john@example.com", "https://avatar.com/pic.jpg", Instant.now());
    }

    @Test
    void getStreamFeed_enrichesPostWithUserData() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Post> postPage = new PageImpl<>(List.of(samplePost), pageable, 1);
        when(postRepository.findAll(pageable)).thenReturn(postPage);
        when(userService.findById("user-1")).thenReturn(sampleUser);

        Page<StreamResponse> result = streamService.getStreamFeed(0, 10);

        assertThat(result.getContent()).hasSize(1);
        StreamResponse resp = result.getContent().get(0);
        assertThat(resp.getPostId()).isEqualTo("post-1");
        assertThat(resp.getPostContent()).isEqualTo("Hello World");
        assertThat(resp.getUsername()).isEqualTo("johndoe");
        assertThat(resp.getAvatarUrl()).isEqualTo("https://avatar.com/pic.jpg");
        assertThat(resp.getLikeCount()).isEqualTo(5);
        assertThat(resp.getUserId()).isEqualTo("user-1");
    }

    @Test
    void getStreamFeed_usesDefaultsWhenUserNotFound() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Post> postPage = new PageImpl<>(List.of(samplePost), pageable, 1);
        when(postRepository.findAll(pageable)).thenReturn(postPage);
        when(userService.findById("user-1")).thenThrow(new UserNotFoundException("Not found"));

        Page<StreamResponse> result = streamService.getStreamFeed(0, 10);

        assertThat(result.getContent()).hasSize(1);
        StreamResponse resp = result.getContent().get(0);
        assertThat(resp.getUsername()).isEqualTo("Unknown");
        assertThat(resp.getAvatarUrl()).isNull();
    }

    @Test
    void getStreamFeed_emptyFeed_returnsEmptyPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Post> postPage = new PageImpl<>(List.of(), pageable, 0);
        when(postRepository.findAll(pageable)).thenReturn(postPage);

        Page<StreamResponse> result = streamService.getStreamFeed(0, 10);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isEqualTo(0);
    }

    @Test
    void getStreamFeed_countsCommentsCorrectly_whenCommentsPresent() {
        samplePost.setComments(List.of(
                edu.co.escuelaing.Twine.post.domain.Interactions.Comment.builder()
                        .interactionId("c1").userId("u2").comment("hi").build(),
                edu.co.escuelaing.Twine.post.domain.Interactions.Comment.builder()
                        .interactionId("c2").userId("u3").comment("nice").build()
        ));
        Pageable pageable = PageRequest.of(0, 10);
        Page<Post> postPage = new PageImpl<>(List.of(samplePost), pageable, 1);
        when(postRepository.findAll(pageable)).thenReturn(postPage);
        when(userService.findById("user-1")).thenReturn(sampleUser);

        Page<StreamResponse> result = streamService.getStreamFeed(0, 10);

        assertThat(result.getContent().get(0).getCommentCount()).isEqualTo(2);
    }

    @Test
    void getStreamFeed_countsCommentsAsZero_whenCommentsNull() {
        samplePost.setComments(null);
        Pageable pageable = PageRequest.of(0, 10);
        Page<Post> postPage = new PageImpl<>(List.of(samplePost), pageable, 1);
        when(postRepository.findAll(pageable)).thenReturn(postPage);
        when(userService.findById("user-1")).thenReturn(sampleUser);

        Page<StreamResponse> result = streamService.getStreamFeed(0, 10);

        assertThat(result.getContent().get(0).getCommentCount()).isEqualTo(0);
    }

    @Test
    void getStreamFeed_paginationMetadataIsPreserved() {
        Pageable pageable = PageRequest.of(1, 5);
        Page<Post> postPage = new PageImpl<>(List.of(samplePost), pageable, 20);
        when(postRepository.findAll(pageable)).thenReturn(postPage);
        when(userService.findById("user-1")).thenReturn(sampleUser);

        Page<StreamResponse> result = streamService.getStreamFeed(1, 5);

        assertThat(result.getTotalElements()).isEqualTo(20);
        assertThat(result.getTotalPages()).isEqualTo(4);
        assertThat(result.getNumber()).isEqualTo(1);
        assertThat(result.getSize()).isEqualTo(5);
    }

    @Test
    void getStreamFeed_usesUnknownUsername_whenUserHasNullUsername() {
        sampleUser.setUsername(null);
        Pageable pageable = PageRequest.of(0, 10);
        Page<Post> postPage = new PageImpl<>(List.of(samplePost), pageable, 1);
        when(postRepository.findAll(pageable)).thenReturn(postPage);
        when(userService.findById("user-1")).thenReturn(sampleUser);

        Page<StreamResponse> result = streamService.getStreamFeed(0, 10);

        assertThat(result.getContent().get(0).getUsername()).isEqualTo("Unknown");
    }
}
