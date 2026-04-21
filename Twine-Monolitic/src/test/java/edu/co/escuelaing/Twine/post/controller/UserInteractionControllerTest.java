package edu.co.escuelaing.Twine.post.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.co.escuelaing.Twine.config.SecurityConfig;
import edu.co.escuelaing.Twine.post.dto.CommentDTO;
import edu.co.escuelaing.Twine.post.dto.Request.CommentRequest;
import edu.co.escuelaing.Twine.post.dto.Request.PostRequest;
import edu.co.escuelaing.Twine.post.service.Interfaces.UserActionsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserInteractionController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
        "AUTH0_ISSUER_URI=https://test.auth0.com/",
        "AUTH0_JWK_SET_URI=https://test.auth0.com/.well-known/jwks.json",
        "AUTH0_AUDIENCE=test-audience"
})
class UserInteractionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserActionsService userActionsService;

    @MockBean
    private JwtDecoder jwtDecoder;

    // -------------------------------------------------------------------------
    // POST /api/posts/{postId}/like — likePost
    // -------------------------------------------------------------------------

    @Test
    void likePost_authenticated_returnsAccepted() throws Exception {
        doNothing().when(userActionsService).likePost("auth0|user1", "post-1");

        mockMvc.perform(post("/api/posts/post-1/like")
                        .with(jwt().jwt(j -> j.subject("auth0|user1"))))
                .andExpect(status().isAccepted());
    }

    @Test
    void likePost_serviceThrows_returnsBadRequest() throws Exception {
        doThrow(new RuntimeException("Post not found"))
                .when(userActionsService).likePost(anyString(), eq("bad-post"));

        mockMvc.perform(post("/api/posts/bad-post/like")
                        .with(jwt().jwt(j -> j.subject("auth0|user1"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void likePost_withoutJwt_returns401() throws Exception {
        mockMvc.perform(post("/api/posts/post-1/like"))
                .andExpect(status().isUnauthorized());
    }

    // -------------------------------------------------------------------------
    // DELETE /api/posts/{postId}/like — unlikePost
    // -------------------------------------------------------------------------

    @Test
    void unlikePost_authenticated_returnsAccepted() throws Exception {
        doNothing().when(userActionsService).unlikePost("auth0|user1", "post-1");

        mockMvc.perform(delete("/api/posts/post-1/like")
                        .with(jwt().jwt(j -> j.subject("auth0|user1"))))
                .andExpect(status().isAccepted());
    }

    @Test
    void unlikePost_serviceThrows_returnsBadRequest() throws Exception {
        doThrow(new RuntimeException("Post not found"))
                .when(userActionsService).unlikePost(anyString(), eq("bad-post"));

        mockMvc.perform(delete("/api/posts/bad-post/like")
                        .with(jwt().jwt(j -> j.subject("auth0|user1"))))
                .andExpect(status().isBadRequest());
    }

    // -------------------------------------------------------------------------
    // GET /api/posts/{postId}/comments — getComments (public)
    // -------------------------------------------------------------------------

    @Test
    void getComments_authenticated_returnsOkWithList() throws Exception {
        CommentDTO dto = new CommentDTO("c-1", "user-2", "Great post!", LocalDateTime.now(), null);
        when(userActionsService.getComments("post-1")).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/posts/post-1/comments")
                        .with(jwt().jwt(j -> j.subject("auth0|user1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].commentId").value("c-1"))
                .andExpect(jsonPath("$[0].content").value("Great post!"));
    }

    @Test
    void getComments_postNotFound_returns404() throws Exception {
        when(userActionsService.getComments("bad")).thenThrow(new RuntimeException("Post not found"));

        mockMvc.perform(get("/api/posts/bad/comments")
                        .with(jwt().jwt(j -> j.subject("auth0|user1"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void getComments_authenticated_returnsEmptyList_whenNoComments() throws Exception {
        when(userActionsService.getComments("post-1")).thenReturn(List.of());

        mockMvc.perform(get("/api/posts/post-1/comments")
                        .with(jwt().jwt(j -> j.subject("auth0|user1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getComments_withoutJwt_returns401() throws Exception {
        mockMvc.perform(get("/api/posts/post-1/comments"))
                .andExpect(status().isUnauthorized());
    }

    // -------------------------------------------------------------------------
    // POST /api/posts/{postId}/comments — commentPost
    // -------------------------------------------------------------------------

    @Test
    void commentPost_authenticated_returnsCreated() throws Exception {
        CommentRequest req = new CommentRequest("Nice post!", null);
        doNothing().when(userActionsService).commentPost(eq("auth0|user1"), eq("post-1"), any(CommentRequest.class));

        mockMvc.perform(post("/api/posts/post-1/comments")
                        .with(jwt().jwt(j -> j.subject("auth0|user1")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());
    }

    @Test
    void commentPost_serviceThrows_returnsBadRequest() throws Exception {
        CommentRequest req = new CommentRequest("Bad", null);
        doThrow(new RuntimeException("Post not found"))
                .when(userActionsService).commentPost(anyString(), eq("bad-post"), any());

        mockMvc.perform(post("/api/posts/bad-post/comments")
                        .with(jwt().jwt(j -> j.subject("auth0|user1")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void commentPost_withoutJwt_returns401() throws Exception {
        mockMvc.perform(post("/api/posts/post-1/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"test\"}"))
                .andExpect(status().isUnauthorized());
    }

    // -------------------------------------------------------------------------
    // POST /api/posts/{postId}/repost — repostPost
    // -------------------------------------------------------------------------

    @Test
    void repostPost_authenticated_returnsCreated() throws Exception {
        PostRequest req = new PostRequest("", null, "post-1");
        doNothing().when(userActionsService).repostPost(eq("auth0|user1"), any(PostRequest.class));

        mockMvc.perform(post("/api/posts/post-1/repost")
                        .with(jwt().jwt(j -> j.subject("auth0|user1")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());
    }

    @Test
    void repostPost_withoutJwt_returns401() throws Exception {
        mockMvc.perform(post("/api/posts/post-1/repost")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    // -------------------------------------------------------------------------
    // DELETE /api/posts/{postId}/repost — undoRepost
    // -------------------------------------------------------------------------

    @Test
    void undoRepost_authenticated_returnsAccepted() throws Exception {
        doNothing().when(userActionsService).undoRepost("auth0|user1", "post-1");

        mockMvc.perform(delete("/api/posts/post-1/repost")
                        .with(jwt().jwt(j -> j.subject("auth0|user1"))))
                .andExpect(status().isAccepted());
    }

    @Test
    void undoRepost_withoutJwt_returns401() throws Exception {
        mockMvc.perform(delete("/api/posts/post-1/repost"))
                .andExpect(status().isUnauthorized());
    }
}
