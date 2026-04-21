package edu.co.escuelaing.Twine.user.service;

import edu.co.escuelaing.Twine.shared.exception.UserNotFoundException;
import edu.co.escuelaing.Twine.user.domain.User;
import edu.co.escuelaing.Twine.user.dto.SyncUserRequest;
import edu.co.escuelaing.Twine.user.dto.UserResponse;
import edu.co.escuelaing.Twine.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse syncUser(String authId, SyncUserRequest request) {
        User user = userRepository.findById(authId).orElseGet(() -> {
            User newUser = new User();
            newUser.setId(authId);
            newUser.setCreatedAt(Instant.now());
            return newUser;
        });

        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setAvatarUrl(request.avatarUrl());

        return toResponse(userRepository.save(user));
    }

    public UserResponse getMe(String authId) {
        User user = userRepository.findById(authId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        return toResponse(user);
    }

    public User findById(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getAvatarUrl(),
                user.getCreatedAt()
        );
    }
}
