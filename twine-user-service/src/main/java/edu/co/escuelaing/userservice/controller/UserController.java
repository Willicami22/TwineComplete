package edu.co.escuelaing.userservice.controller;

import edu.co.escuelaing.userservice.dto.SyncUserRequest;
import edu.co.escuelaing.userservice.dto.UserResponse;
import edu.co.escuelaing.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/api/users/sync")
    public ResponseEntity<UserResponse> syncUser(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody SyncUserRequest request) {
        return ResponseEntity.ok(userService.syncUser(jwt.getSubject(), request));
    }

    @GetMapping("/api/me")
    public ResponseEntity<UserResponse> getMe(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(userService.getMe(jwt.getSubject()));
    }

    // Público — usado internamente por el Stream service para enriquecer el feed
    @GetMapping("/api/users/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable String id) {
        return ResponseEntity.ok(userService.findById(id));
    }
}
