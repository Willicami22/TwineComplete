package twine.postService.controller;



import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import twine.postService.dto.CommentDTO;
import twine.postService.dto.Request.CommentRequest;
import twine.postService.dto.Request.PostRequest;
import twine.postService.service.Interfaces.UserActionsService;

import java.util.List;

@RequestMapping("/api/posts/{postId}")
@RestController
@AllArgsConstructor
public class UserInteractionController {
    private final UserActionsService userActionsService;

    @PostMapping("/like")
    public ResponseEntity<String> likePost(@PathVariable String postId, @AuthenticationPrincipal Jwt jwt) {
        try {
            userActionsService.likePost(jwt.getSubject(), postId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @DeleteMapping("/like")
    public ResponseEntity<String> unlikePost(@PathVariable String postId, @AuthenticationPrincipal Jwt jwt) {
        try {
            userActionsService.unlikePost(jwt.getSubject(), postId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/comments")
    public ResponseEntity<List<CommentDTO>> getComments(@PathVariable String postId) {
        try {
            return ResponseEntity.ok(userActionsService.getComments(postId));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/comments")
    public ResponseEntity<String> commentPost(@PathVariable String postId, @RequestBody CommentRequest request, @AuthenticationPrincipal Jwt jwt) {
        try {
            userActionsService.commentPost(jwt.getSubject(), postId, request);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping("/repost")
    public ResponseEntity<String> repostPost(@PathVariable String postId, @RequestBody PostRequest request, @AuthenticationPrincipal Jwt jwt) {
        try {
            userActionsService.repostPost(jwt.getSubject(), request);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @DeleteMapping("/repost")
    public ResponseEntity<Void> undoRepost(@PathVariable String postId, @AuthenticationPrincipal Jwt jwt) {
        userActionsService.undoRepost(jwt.getSubject(), postId);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

}
