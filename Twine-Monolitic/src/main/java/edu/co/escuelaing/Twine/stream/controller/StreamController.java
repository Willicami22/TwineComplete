package edu.co.escuelaing.Twine.stream.controller;

import edu.co.escuelaing.Twine.stream.dto.Response.StreamResponse;
import edu.co.escuelaing.Twine.stream.service.Interfaces.StreamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stream")
@AllArgsConstructor
@Tag(name = "Stream", description = "Public paginated feed of posts enriched with user data")
public class StreamController {

    private final StreamService streamService;

    @Operation(
        summary = "Get the stream feed",
        description = """
                Returns a paginated list of posts enriched with author information (username, avatar).
                This endpoint is **public** — no authentication required.
                """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paginated stream feed",
            content = @Content(schema = @Schema(implementation = StreamResponse.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @GetMapping
    public ResponseEntity<Page<StreamResponse>> getStream(
            @Parameter(description = "Zero-based page index", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of posts per page", example = "10")
            @RequestParam(defaultValue = "10") int size) {
        try {
            Page<StreamResponse> streamFeed = streamService.getStreamFeed(page, size);
            return ResponseEntity.ok(streamFeed);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
