package edu.co.escuelaing.Twine.stream.controller;

import edu.co.escuelaing.Twine.config.SecurityConfig;
import edu.co.escuelaing.Twine.stream.dto.Response.StreamResponse;
import edu.co.escuelaing.Twine.stream.service.Interfaces.StreamService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StreamController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
        "AUTH0_ISSUER_URI=https://test.auth0.com/",
        "AUTH0_JWK_SET_URI=https://test.auth0.com/.well-known/jwks.json",
        "AUTH0_AUDIENCE=test-audience"
})
class StreamControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StreamService streamService;

    @MockBean
    private JwtDecoder jwtDecoder;

    private StreamResponse sampleStreamResponse() {
        return new StreamResponse(
                "post-1", "Hello World", LocalDateTime.now(),
                5, null, 2, "user-1", "johndoe", "https://avatar.com/pic.jpg"
        );
    }

    @Test
    void getStream_publicEndpoint_noAuthRequired() throws Exception {
        Page<StreamResponse> page = new PageImpl<>(List.of(sampleStreamResponse()), PageRequest.of(0, 10), 1);
        when(streamService.getStreamFeed(0, 10)).thenReturn(page);

        mockMvc.perform(get("/api/stream"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].postId").value("post-1"))
                .andExpect(jsonPath("$.content[0].username").value("johndoe"))
                .andExpect(jsonPath("$.content[0].likeCount").value(5))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getStream_withCustomPagination_passesParamsToService() throws Exception {
        Page<StreamResponse> page = new PageImpl<>(List.of(), PageRequest.of(2, 5), 0);
        when(streamService.getStreamFeed(2, 5)).thenReturn(page);

        mockMvc.perform(get("/api/stream?page=2&size=5"))
                .andExpect(status().isOk());

        verify(streamService).getStreamFeed(2, 5);
    }

    @Test
    void getStream_defaultPaginationValues_usedWhenNotProvided() throws Exception {
        Page<StreamResponse> page = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
        when(streamService.getStreamFeed(0, 10)).thenReturn(page);

        mockMvc.perform(get("/api/stream"))
                .andExpect(status().isOk());

        verify(streamService).getStreamFeed(0, 10);
    }

    @Test
    void getStream_emptyFeed_returnsOkWithEmptyContent() throws Exception {
        Page<StreamResponse> page = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
        when(streamService.getStreamFeed(0, 10)).thenReturn(page);

        mockMvc.perform(get("/api/stream"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void getStream_serviceThrows_returns500() throws Exception {
        when(streamService.getStreamFeed(anyInt(), anyInt()))
                .thenThrow(new RuntimeException("DB error"));

        mockMvc.perform(get("/api/stream"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void getStream_multiplePosts_allReturnedInContent() throws Exception {
        StreamResponse r1 = new StreamResponse("p1", "Post 1", LocalDateTime.now(), 0, null, 0, "u1", "alice", null);
        StreamResponse r2 = new StreamResponse("p2", "Post 2", LocalDateTime.now(), 3, null, 1, "u2", "bob", null);
        Page<StreamResponse> page = new PageImpl<>(List.of(r1, r2), PageRequest.of(0, 10), 2);
        when(streamService.getStreamFeed(0, 10)).thenReturn(page);

        mockMvc.perform(get("/api/stream"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].postId").value("p1"))
                .andExpect(jsonPath("$.content[1].postId").value("p2"))
                .andExpect(jsonPath("$.totalElements").value(2));
    }
}
