package twine.postService.dto.Request;


import twine.postService.domain.Media;

import java.util.List;

public record EditPostRequest(String postContent, List<Media> files) {
}
