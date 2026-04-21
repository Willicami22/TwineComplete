package twine.postService.dto.Response;


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import twine.postService.domain.Post;

@Mapper(componentModel = "spring")
public interface PostResponseMapper {
    @Mapping(source = "postContent", target = "content")
    @Mapping(target = "commentCount", expression = "java(post.getComments() != null ? post.getComments().size() : 0)")
    PostResponse toPostResponse(Post post);
}
