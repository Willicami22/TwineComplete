package edu.co.escuelaing.Twine.stream.service.Implementations;

import edu.co.escuelaing.Twine.post.repository.PostRepository;
import edu.co.escuelaing.Twine.post.domain.Post;
import edu.co.escuelaing.Twine.shared.exception.UserNotFoundException;
import edu.co.escuelaing.Twine.stream.dto.Response.StreamResponse;
import edu.co.escuelaing.Twine.stream.service.Interfaces.StreamService;
import edu.co.escuelaing.Twine.user.domain.User;
import edu.co.escuelaing.Twine.user.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class StreamServiceImpl implements StreamService {
    
    private final PostRepository postRepository;
    private final UserService userService;
    
    @Override
    public Page<StreamResponse> getStreamFeed(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Post> postsPage = postRepository.findAll(pageable);
        
        List<StreamResponse> streamResponses = postsPage.getContent()
                .stream()
                .map(post -> enrichPostWithUserData(post))
                .collect(Collectors.toList());
        
        return new PageImpl<>(streamResponses, pageable, postsPage.getTotalElements());
    }
    
    private StreamResponse enrichPostWithUserData(Post post) {
        String username = "Unknown";
        String avatarUrl = null;
        
        try {
            User user = userService.findById(post.getUserId());
            username = user.getUsername() != null ? user.getUsername() : "Unknown";
            avatarUrl = user.getAvatarUrl();
        } catch (UserNotFoundException e) {
            // Si el usuario no existe, usar valores por defecto
        }
        
        return new StreamResponse(
                post.getPostId(),
                post.getPostContent(),
                post.getDate(),
                post.getLikeCount(),
                post.getFiles(),
                post.getComments() != null ? post.getComments().size() : 0,
                post.getUserId(),
                username,
                avatarUrl
        );
    }
}
