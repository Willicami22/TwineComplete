package edu.co.escuelaing.Twine.post.controller;


import edu.co.escuelaing.Twine.post.dto.CommentDTO;
import edu.co.escuelaing.Twine.post.dto.Request.CommentRequest;
import edu.co.escuelaing.Twine.post.dto.Request.PostRequest;
import edu.co.escuelaing.Twine.post.service.Interfaces.UserActionsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/posts/{postId}")
@RestController
@AllArgsConstructor
@Tag(name = "Post Interactions", description = "Like, comment and repost operations on posts")
public class UserInteractionController {
    private final UserActionsService userActionsService;

    @Operation(
        summary = "Like a post",
        description = "Adds a like to the specified post from the authenticated user.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "202", description = "Like registered", content = @Content),
        @ApiResponse(responseCode = "400", description = "Bad request — e.g. post already liked",
            content = @Content(schema = @Schema(implementation = String.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @PostMapping("/like")
    public ResponseEntity<String> likePost(
            @Parameter(description = "Post ID", required = true) @PathVariable String postId,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            userActionsService.likePost(jwt.getSubject(), postId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @Operation(
        summary = "Unlike a post",
        description = "Removes the authenticated user's like from the specified post.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "202", description = "Like removed", content = @Content),
        @ApiResponse(responseCode = "400", description = "Bad request — e.g. post was not liked",
            content = @Content(schema = @Schema(implementation = String.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @DeleteMapping("/like")
    public ResponseEntity<String> unlikePost(
            @Parameter(description = "Post ID", required = true) @PathVariable String postId,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            userActionsService.unlikePost(jwt.getSubject(), postId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @Operation(
        summary = "Get comments on a post",
        description = "Returns all comments for the specified post. Requires authentication."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of comments",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = CommentDTO.class)))),
        @ApiResponse(responseCode = "404", description = "Post not found", content = @Content)
    })
    @GetMapping("/comments")
    public ResponseEntity<List<CommentDTO>> getComments(
            @Parameter(description = "Post ID", required = true) @PathVariable String postId) {
        try {
            return ResponseEntity.ok(userActionsService.getComments(postId));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(
        summary = "Add a comment to a post",
        description = "Adds a comment (optionally with media) to the specified post.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Comment added", content = @Content),
        @ApiResponse(responseCode = "400", description = "Bad request",
            content = @Content(schema = @Schema(implementation = String.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @PostMapping("/comments")
    public ResponseEntity<String> commentPost(
            @Parameter(description = "Post ID", required = true) @PathVariable String postId,
            @RequestBody CommentRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            userActionsService.commentPost(jwt.getSubject(), postId, request);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @Operation(
        summary = "Repost a post",
        description = "Creates a repost of the specified post on behalf of the authenticated user.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Repost created", content = @Content),
        @ApiResponse(responseCode = "400", description = "Bad request",
            content = @Content(schema = @Schema(implementation = String.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @PostMapping("/repost")
    public ResponseEntity<String> repostPost(
            @Parameter(description = "Original post ID", required = true) @PathVariable String postId,
            @RequestBody PostRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            userActionsService.repostPost(jwt.getSubject(), request);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @Operation(
        summary = "Undo a repost",
        description = "Removes the authenticated user's repost of the specified post.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "202", description = "Repost removed", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @DeleteMapping("/repost")
    public ResponseEntity<Void> undoRepost(
            @Parameter(description = "Post ID", required = true) @PathVariable String postId,
            @AuthenticationPrincipal Jwt jwt) {
        userActionsService.undoRepost(jwt.getSubject(), postId);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

}
