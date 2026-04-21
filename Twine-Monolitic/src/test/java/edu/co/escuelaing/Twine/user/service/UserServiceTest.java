package edu.co.escuelaing.Twine.user.service;

import edu.co.escuelaing.Twine.shared.exception.UserNotFoundException;
import edu.co.escuelaing.Twine.user.domain.User;
import edu.co.escuelaing.Twine.user.dto.SyncUserRequest;
import edu.co.escuelaing.Twine.user.dto.UserResponse;
import edu.co.escuelaing.Twine.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User(
                "auth0|abc123",
                "johndoe",
                "john@example.com",
                "https://cdn.example.com/avatar.jpg",
                Instant.now()
        );
    }

    // -------------------------------------------------------------------------
    // syncUser
    // -------------------------------------------------------------------------

    @Test
    void syncUser_createsNewUser_whenNotExists() {
        SyncUserRequest req = new SyncUserRequest("johndoe", "john@example.com", "https://avatar.com/pic.jpg");
        when(userRepository.findById("auth0|abc123")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        UserResponse result = userService.syncUser("auth0|abc123", req);

        assertThat(result.id()).isEqualTo("auth0|abc123");
        assertThat(result.username()).isEqualTo("johndoe");
        verify(userRepository).save(argThat(u -> "auth0|abc123".equals(u.getId())));
    }

    @Test
    void syncUser_updatesExistingUser_withNewValues() {
        SyncUserRequest req = new SyncUserRequest("newname", "new@example.com", "https://new-avatar.com/pic.jpg");
        when(userRepository.findById("auth0|abc123")).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(sampleUser)).thenReturn(sampleUser);

        userService.syncUser("auth0|abc123", req);

        assertThat(sampleUser.getUsername()).isEqualTo("newname");
        assertThat(sampleUser.getEmail()).isEqualTo("new@example.com");
        assertThat(sampleUser.getAvatarUrl()).isEqualTo("https://new-avatar.com/pic.jpg");
        verify(userRepository).save(sampleUser);
    }

    @Test
    void syncUser_preservesCreatedAtForExistingUser() {
        Instant originalCreatedAt = sampleUser.getCreatedAt();
        SyncUserRequest req = new SyncUserRequest("newname", "new@example.com", null);
        when(userRepository.findById("auth0|abc123")).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(sampleUser)).thenReturn(sampleUser);

        userService.syncUser("auth0|abc123", req);

        assertThat(sampleUser.getCreatedAt()).isEqualTo(originalCreatedAt);
    }

    @Test
    void syncUser_setsCreatedAtForNewUser() {
        SyncUserRequest req = new SyncUserRequest("johndoe", "john@example.com", null);
        when(userRepository.findById("auth0|newid")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        userService.syncUser("auth0|newid", req);

        verify(userRepository).save(argThat(u -> u.getCreatedAt() != null));
    }

    // -------------------------------------------------------------------------
    // getMe
    // -------------------------------------------------------------------------

    @Test
    void getMe_returnsUserResponse() {
        when(userRepository.findById("auth0|abc123")).thenReturn(Optional.of(sampleUser));

        UserResponse result = userService.getMe("auth0|abc123");

        assertThat(result.id()).isEqualTo("auth0|abc123");
        assertThat(result.username()).isEqualTo("johndoe");
        assertThat(result.email()).isEqualTo("john@example.com");
        assertThat(result.avatarUrl()).isEqualTo("https://cdn.example.com/avatar.jpg");
    }

    @Test
    void getMe_throwsUserNotFoundException_whenNotFound() {
        when(userRepository.findById("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getMe("unknown"))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("User not found");
    }

    // -------------------------------------------------------------------------
    // findById
    // -------------------------------------------------------------------------

    @Test
    void findById_returnsUser() {
        when(userRepository.findById("auth0|abc123")).thenReturn(Optional.of(sampleUser));

        User result = userService.findById("auth0|abc123");

        assertThat(result.getId()).isEqualTo("auth0|abc123");
        assertThat(result.getUsername()).isEqualTo("johndoe");
    }

    @Test
    void findById_throwsUserNotFoundException_whenNotFound() {
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findById("missing"))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("User not found");
    }
}
