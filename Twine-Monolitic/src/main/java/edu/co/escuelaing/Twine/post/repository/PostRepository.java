package edu.co.escuelaing.Twine.post.repository;

import edu.co.escuelaing.Twine.post.domain.Post;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository  extends MongoRepository<Post, String>  {
    List<Post> findByUserId(String userId);
}
