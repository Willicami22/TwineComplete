package edu.co.escuelaing.Twine.post.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.co.escuelaing.Twine.post.dto.Request.EditPostRequest;
import edu.co.escuelaing.Twine.post.dto.Request.PostRequest;
import edu.co.escuelaing.Twine.post.dto.Response.PostResponse;
import edu.co.escuelaing.Twine.post.service.Interfaces.PostService;
import edu.co.escuelaing.Twine.config.SecurityConfig;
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

@WebMvcTest(PostController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
        "AUTH0_ISSUER_URI=https://test.auth0.com/",
        "AUTH0_JWK_SET_URI=https://test.auth0.com/.well-known/jwks.json",
        "AUTH0_AUDIENCE=test-audience"
})
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PostService postService;

    @MockBean
    private JwtDecoder jwtDecoder;

    private PostResponse sampleResponse() {
        return new PostResponse("post-1", "auth0|user1", "Hello World", LocalDateTime.now(), 0, 0);
    }

    // -------------------------------------------------------------------------
    // POST /api/posts — createPost
    // -------------------------------------------------------------------------

    @Test
    void createPost_returnsCreated_withBody() throws Exception {
        PostRequest req = new PostRequest("Hello World", null, null);
        when(postService.createPost(eq("auth0|user1"), any(PostRequest.class))).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/posts")
                        .with(jwt().jwt(j -> j.subject("auth0|user1")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.postId").value("post-1"))
                .andExpect(jsonPath("$.content").value("Hello World"));
    }

    @Test
    void createPost_withoutJwt_returns401() throws Exception {
        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"postContent\":\"test\"}"))
                .andExpect(status().isUnauthorized());
    }

    // -------------------------------------------------------------------------
    // DELETE /api/posts/{id} — deletePost
    // -------------------------------------------------------------------------

    @Test
    void deletePost_asOwner_returnsNoContent() throws Exception {
        doNothing().when(postService).deletePost("post-1", "auth0|user1");

        mockMvc.perform(delete("/api/posts/post-1")
                        .with(jwt().jwt(j -> j.subject("auth0|user1"))))
                .andExpect(status().isNoContent());
    }

    @Test
    void deletePost_postNotFound_returns404() throws Exception {
        doThrow(new RuntimeException("Post not found"))
                .when(postService).deletePost("missing", "auth0|user1");

        mockMvc.perform(delete("/api/posts/missing")
                        .with(jwt().jwt(j -> j.subject("auth0|user1"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletePost_notOwner_returns403() throws Exception {
        doThrow(new RuntimeException("Forbidden: you are not the author of this post"))
                .when(postService).deletePost("post-1", "auth0|user1");

        mockMvc.perform(delete("/api/posts/post-1")
                        .with(jwt().jwt(j -> j.subject("auth0|user1"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void deletePost_withoutJwt_returns401() throws Exception {
        mockMvc.perform(delete("/api/posts/post-1"))
                .andExpect(status().isUnauthorized());
    }

    // -------------------------------------------------------------------------
    // PUT /api/posts/{id} — updatePost
    // -------------------------------------------------------------------------

    @Test
    void updatePost_asOwner_returnsAccepted() throws Exception {
        EditPostRequest edit = new EditPostRequest("Updated content", null);
        when(postService.editPost(eq("post-1"), eq("auth0|user1"), any(EditPostRequest.class)))
                .thenReturn(sampleResponse());

        mockMvc.perform(put("/api/posts/post-1")
                        .with(jwt().jwt(j -> j.subject("auth0|user1")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(edit)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.postId").value("post-1"));
    }

    @Test
    void updatePost_notOwner_returns403() throws Exception {
        EditPostRequest edit = new EditPostRequest("Hack", null);
        doThrow(new RuntimeException("Forbidden: you are not the author of this post"))
                .when(postService).editPost(eq("post-1"), eq("auth0|other"), any());

        mockMvc.perform(put("/api/posts/post-1")
                        .with(jwt().jwt(j -> j.subject("auth0|other")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(edit)))
                .andExpect(status().isForbidden());
    }

    @Test
    void updatePost_postNotFound_returns404() throws Exception {
        EditPostRequest edit = new EditPostRequest("Update", null);
        doThrow(new RuntimeException("Post not found"))
                .when(postService).editPost(eq("missing"), anyString(), any());

        mockMvc.perform(put("/api/posts/missing")
                        .with(jwt().jwt(j -> j.subject("auth0|user1")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(edit)))
                .andExpect(status().isNotFound());
    }

    // -------------------------------------------------------------------------
    // GET /api/posts — getAllPosts
    // -------------------------------------------------------------------------

    @Test
    void getPosts_authenticated_returnsOkWithList() throws Exception {
        when(postService.getAllPosts()).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/posts")
                        .with(jwt().jwt(j -> j.subject("auth0|user1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].postId").value("post-1"))
                .andExpect(jsonPath("$[0].content").value("Hello World"));
    }

    @Test
    void getPosts_withoutJwt_returns401() throws Exception {
        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isUnauthorized());
    }

    // -------------------------------------------------------------------------
    // GET /api/posts/{id} — getPost (public)
    // -------------------------------------------------------------------------

    @Test
    void getPost_publicEndpoint_noAuthRequired() throws Exception {
        when(postService.getPostById("post-1")).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/posts/post-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.postId").value("post-1"));
    }

    @Test
    void getPost_notFound_returns404() throws Exception {
        when(postService.getPostById("bad")).thenThrow(new RuntimeException("Post not found"));

        mockMvc.perform(get("/api/posts/bad"))
                .andExpect(status().isNotFound());
    }

    // -------------------------------------------------------------------------
    // GET /api/posts/user/{userId} — getUserPosts
    // -------------------------------------------------------------------------

    @Test
    void getUserPosts_authenticated_returnsOk() throws Exception {
        when(postService.getPostsByUserId("user-1")).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/posts/user/user-1")
                        .with(jwt().jwt(j -> j.subject("auth0|user1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].postId").value("post-1"));
    }

    @Test
    void getUserPosts_withoutJwt_returns401() throws Exception {
        mockMvc.perform(get("/api/posts/user/user-1"))
                .andExpect(status().isUnauthorized());
    }
}
