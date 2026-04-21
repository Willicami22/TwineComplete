package edu.co.escuelaing.Twine.post.domain;


import edu.co.escuelaing.Twine.post.domain.Interactions.Comment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Document(collection = "posts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Post {
    @Id
    private String postId;
    private String userId;
    private LocalDateTime date;
    private String postContent;
    private List<Media> files;
    private List<Comment> comments;
    private Set<String> likes;
    private int likeCount;
    private String parentPostId;

}
