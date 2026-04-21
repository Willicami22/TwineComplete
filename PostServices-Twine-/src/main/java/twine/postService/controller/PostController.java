package twine.postService.controller;



import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import twine.postService.dto.Request.EditPostRequest;
import twine.postService.dto.Request.PostRequest;
import twine.postService.dto.Response.PostResponse;
import twine.postService.service.Interfaces.PostService;

import java.util.List;


@AllArgsConstructor
@RestController
@RequestMapping("/api/posts")
public class PostController {
    private final PostService postService;


    @PostMapping
    public ResponseEntity<PostResponse> createPost(@RequestBody PostRequest post, @AuthenticationPrincipal Jwt jwt) {
        PostResponse p = postService.createPost(jwt.getSubject(), post);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(p);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity deletePost(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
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

    @PutMapping("/{id}")
    public ResponseEntity<PostResponse> updatePost(@RequestBody EditPostRequest post, @PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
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

    @GetMapping
    public ResponseEntity<List<PostResponse>> getPosts() {
        try{
            List<PostResponse> posts = postService.getAllPosts();
            return ResponseEntity.ok(posts);
        }catch(Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getPost(@PathVariable String id) {
        try{
             PostResponse p = postService.getPostById(id);
            return ResponseEntity.ok(p);
        }catch(Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PostResponse>> getUserPosts(@PathVariable String userId) {
        try{
            List<PostResponse> posts = postService.getPostsByUserId(userId);
            return ResponseEntity.ok(posts);
        }catch(Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
