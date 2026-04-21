package edu.co.escuelaing.userservice.service;

import edu.co.escuelaing.userservice.domain.User;
import edu.co.escuelaing.userservice.dto.SyncUserRequest;
import edu.co.escuelaing.userservice.dto.UserResponse;
import edu.co.escuelaing.userservice.exception.UserNotFoundException;
import edu.co.escuelaing.userservice.repository.UserRepository;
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
                .orElseThrow(() -> new UserNotFoundException("User not found: " + authId));
        return toResponse(user);
    }

    public UserResponse findById(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));
        return toResponse(user);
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
