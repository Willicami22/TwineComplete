package edu.co.escuelaing.Twine.user.controller;

import edu.co.escuelaing.Twine.user.dto.SyncUserRequest;
import edu.co.escuelaing.Twine.user.dto.UserResponse;
import edu.co.escuelaing.Twine.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Users", description = "User profile synchronization and retrieval")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
        summary = "Sync user from Auth0",
        description = """
                Creates or updates the Twine user profile using the authenticated Auth0 identity.
                Call this endpoint after a successful Auth0 login to ensure the local profile is up to date.
                """,
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User profile synced",
            content = @Content(schema = @Schema(implementation = UserResponse.class))),
        @ApiResponse(responseCode = "400", description = "Validation error — missing or invalid fields", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @PostMapping("/api/users/sync")
    public ResponseEntity<UserResponse> syncUser(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody SyncUserRequest request) {
        String authId = jwt.getSubject();
        return ResponseEntity.ok(userService.syncUser(authId, request));
    }

    @Operation(
        summary = "Get current user profile",
        description = "Returns the Twine profile of the authenticated user derived from their JWT.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Current user profile",
            content = @Content(schema = @Schema(implementation = UserResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
        @ApiResponse(responseCode = "404", description = "User not found — profile has not been synced yet", content = @Content)
    })
    @GetMapping("/api/me")
    public ResponseEntity<UserResponse> getMe(@AuthenticationPrincipal Jwt jwt) {
        String authId = jwt.getSubject();
        return ResponseEntity.ok(userService.getMe(authId));
    }

}
