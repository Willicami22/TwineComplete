package twine.postService.dto.Request;


import twine.postService.domain.Media;

import java.util.List;

public record PostRequest(String postContent, List<Media> files, String parentPostId) {}