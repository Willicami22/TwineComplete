package edu.co.escuelaing.TwineStream.stream.service;

import edu.co.escuelaing.TwineStream.stream.client.PostClient;
import edu.co.escuelaing.TwineStream.stream.client.PostClientResponse;
import edu.co.escuelaing.TwineStream.stream.client.UserClient;
import edu.co.escuelaing.TwineStream.stream.client.UserClientResponse;
import edu.co.escuelaing.TwineStream.stream.dto.PageWrapper;
import edu.co.escuelaing.TwineStream.stream.dto.StreamResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class StreamServiceImpl implements StreamService {

    private final PostClient postClient;
    private final UserClient userClient;

    @Override
    public PageWrapper<StreamResponse> getStreamFeed(int page, int size) {
        PageWrapper<PostClientResponse> postsPage = postClient.getPostsFeed(page, size);

        List<StreamResponse> enriched = postsPage.getContent().stream()
                .map(this::enrichWithUserData)
                .toList();

        PageWrapper<StreamResponse> result = new PageWrapper<>();
        result.setContent(enriched);
        result.setTotalElements(postsPage.getTotalElements());
        result.setTotalPages(postsPage.getTotalPages());
        result.setNumber(postsPage.getNumber());
        result.setSize(postsPage.getSize());
        result.setLast(postsPage.isLast());
        result.setFirst(postsPage.isFirst());
        return result;
    }

    private StreamResponse enrichWithUserData(PostClientResponse post) {
        String username = "Unknown";
        String avatarUrl = null;

        Optional<UserClientResponse> userOpt = userClient.findById(post.userId());
        if (userOpt.isPresent()) {
            UserClientResponse user = userOpt.get();
            username = user.username() != null ? user.username() : "Unknown";
            avatarUrl = user.avatarUrl();
        }

        return new StreamResponse(
                post.postId(),
                post.content(),
                post.date(),
                post.likeCount(),
                post.files(),
                post.commentCount(),
                post.userId(),
                username,
                avatarUrl
        );
    }
}
