package twine.postService.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import twine.postService.domain.Post;

import java.util.List;

@Repository
public interface PostRepository  extends MongoRepository<Post, String>  {
    List<Post> findByUserId(String userId);
}
