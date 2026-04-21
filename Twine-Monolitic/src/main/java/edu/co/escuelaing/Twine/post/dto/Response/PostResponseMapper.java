package edu.co.escuelaing.Twine.post.dto.Response;


import edu.co.escuelaing.Twine.post.domain.Post;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PostResponseMapper {
    @Mapping(source = "postContent", target = "content")
    @Mapping(target = "commentCount", expression = "java(post.getComments() != null ? post.getComments().size() : 0)")
    PostResponse toPostResponse(Post post);
}
