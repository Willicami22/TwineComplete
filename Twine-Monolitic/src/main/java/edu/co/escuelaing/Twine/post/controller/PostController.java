package edu.co.escuelaing.Twine.post.controller;


import edu.co.escuelaing.Twine.post.dto.Request.EditPostRequest;
import edu.co.escuelaing.Twine.post.dto.Request.PostRequest;
import edu.co.escuelaing.Twine.post.dto.Response.PostResponse;
import edu.co.escuelaing.Twine.post.service.Interfaces.PostService;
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


@AllArgsConstructor
@RestController
@RequestMapping("/api/posts")
@Tag(name = "Posts", description = "Create, read, update and delete posts")
public class PostController {
    private final PostService postService;


    @Operation(
        summary = "Create a post",
        description = "Creates a new post for the authenticated user.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Post created",
            content = @Content(schema = @Schema(implementation = PostResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized — missing or invalid JWT", content = @Content)
    })
    @PostMapping
    public ResponseEntity<PostResponse> createPost(@RequestBody PostRequest post, @AuthenticationPrincipal Jwt jwt) {
        PostResponse p = postService.createPost(jwt.getSubject(), post);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(p);
    }

    @Operation(
        summary = "Delete a post",
        description = "Deletes the post identified by `id`. Only the post owner can delete it.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Post deleted", content = @Content),
        @ApiResponse(responseCode = "403", description = "Forbidden — authenticated user is not the post owner", content = @Content),
        @ApiResponse(responseCode = "404", description = "Post not found", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity deletePost(
            @Parameter(description = "Post ID", required = true) @PathVariable String id,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            postService.deletePost(id, jwt.getSubject());
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            if (e.getMessage().startsWith("Forbidden")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(
        summary = "Update a post",
        description = "Edits the content and/or media of an existing post. Only the post owner can edit it.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "202", description = "Post updated",
            content = @Content(schema = @Schema(implementation = PostResponse.class))),
        @ApiResponse(responseCode = "403", description = "Forbidden — authenticated user is not the post owner", content = @Content),
        @ApiResponse(responseCode = "404", description = "Post not found", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<PostResponse> updatePost(
            @RequestBody EditPostRequest post,
            @Parameter(description = "Post ID", required = true) @PathVariable String id,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            PostResponse p = postService.editPost(id, jwt.getSubject(), post);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(p);
        } catch (RuntimeException e) {
            if (e.getMessage().startsWith("Forbidden")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(
        summary = "Get all posts",
        description = "Returns all posts in the system. Requires authentication.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of posts",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = PostResponse.class)))),
        @ApiResponse(responseCode = "404", description = "No posts found", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<PostResponse>> getPosts() {
        try{
            List<PostResponse> posts = postService.getAllPosts();
            return ResponseEntity.ok(posts);
        }catch(Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(
        summary = "Get a post by ID",
        description = "Returns a single post. This endpoint is **public** — no authentication required."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Post found",
            content = @Content(schema = @Schema(implementation = PostResponse.class))),
        @ApiResponse(responseCode = "404", description = "Post not found", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getPost(
            @Parameter(description = "Post ID", required = true) @PathVariable String id) {
        try{
             PostResponse p = postService.getPostById(id);
            return ResponseEntity.ok(p);
        }catch(Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(
        summary = "Get posts by user",
        description = "Returns all posts created by the specified user.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of posts",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = PostResponse.class)))),
        @ApiResponse(responseCode = "404", description = "User or posts not found", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PostResponse>> getUserPosts(
            @Parameter(description = "Auth0 user ID", required = true) @PathVariable String userId) {
        try{
            List<PostResponse> posts = postService.getPostsByUserId(userId);
            return ResponseEntity.ok(posts);
        }catch(Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
