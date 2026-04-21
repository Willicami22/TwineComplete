package twine.postService.dto.Request;


import twine.postService.domain.Media;

import java.util.List;

public record CommentRequest(String content, List<Media> files) {

}
