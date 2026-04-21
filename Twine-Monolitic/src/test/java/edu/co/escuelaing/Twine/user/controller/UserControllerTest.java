package edu.co.escuelaing.Twine.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.co.escuelaing.Twine.config.SecurityConfig;
import edu.co.escuelaing.Twine.shared.exception.UserNotFoundException;
import edu.co.escuelaing.Twine.user.dto.SyncUserRequest;
import edu.co.escuelaing.Twine.user.dto.UserResponse;
import edu.co.escuelaing.Twine.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
        "AUTH0_ISSUER_URI=https://test.auth0.com/",
        "AUTH0_JWK_SET_URI=https://test.auth0.com/.well-known/jwks.json",
        "AUTH0_AUDIENCE=test-audience"
})
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtDecoder jwtDecoder;

    private UserResponse sampleUserResponse() {
        return new UserResponse(
                "auth0|user1",
                "johndoe",
                "john@example.com",
                "https://cdn.example.com/avatar.jpg",
                Instant.now()
        );
    }

    // -------------------------------------------------------------------------
    // POST /api/users/sync — syncUser
    // -------------------------------------------------------------------------

    @Test
    void syncUser_authenticated_returnsOkWithUserResponse() throws Exception {
        SyncUserRequest req = new SyncUserRequest("johndoe", "john@example.com", "https://avatar.com/pic.jpg");
        when(userService.syncUser(eq("auth0|user1"), any(SyncUserRequest.class)))
                .thenReturn(sampleUserResponse());

        mockMvc.perform(post("/api/users/sync")
                        .with(jwt().jwt(j -> j.subject("auth0|user1")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("auth0|user1"))
                .andExpect(jsonPath("$.username").value("johndoe"))
                .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    void syncUser_withoutJwt_returns401() throws Exception {
        SyncUserRequest req = new SyncUserRequest("johndoe", "john@example.com", null);

        mockMvc.perform(post("/api/users/sync")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void syncUser_extractsAuthIdFromJwtSubject() throws Exception {
        SyncUserRequest req = new SyncUserRequest("alice", "alice@example.com", null);
        when(userService.syncUser(eq("auth0|alice"), any())).thenReturn(sampleUserResponse());

        mockMvc.perform(post("/api/users/sync")
                        .with(jwt().jwt(j -> j.subject("auth0|alice")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());

        verify(userService).syncUser(eq("auth0|alice"), any(SyncUserRequest.class));
    }

    // -------------------------------------------------------------------------
    // GET /api/me — getMe
    // -------------------------------------------------------------------------

    @Test
    void getMe_authenticated_returnsCurrentUserProfile() throws Exception {
        when(userService.getMe("auth0|user1")).thenReturn(sampleUserResponse());

        mockMvc.perform(get("/api/me")
                        .with(jwt().jwt(j -> j.subject("auth0|user1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("auth0|user1"))
                .andExpect(jsonPath("$.username").value("johndoe"))
                .andExpect(jsonPath("$.email").value("john@example.com"))
                .andExpect(jsonPath("$.avatarUrl").value("https://cdn.example.com/avatar.jpg"));
    }

    @Test
    void getMe_withoutJwt_returns401() throws Exception {
        mockMvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getMe_userNotSynced_returns404() throws Exception {
        when(userService.getMe("auth0|user1")).thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(get("/api/me")
                        .with(jwt().jwt(j -> j.subject("auth0|user1"))))
                .andExpect(status().isNotFound());
    }
}
