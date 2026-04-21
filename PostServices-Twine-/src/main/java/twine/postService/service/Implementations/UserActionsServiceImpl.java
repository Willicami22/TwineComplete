package twine.postService.service.Implementations;


import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import twine.postService.domain.Interactions.Comment;
import twine.postService.domain.Post;
import twine.postService.dto.CommentDTO;
import twine.postService.dto.Request.CommentRequest;
import twine.postService.dto.Request.PostRequest;
import twine.postService.repository.PostRepository;
import twine.postService.service.Interfaces.UserActionsService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;


@Service
@AllArgsConstructor
public class UserActionsServiceImpl implements UserActionsService {
    private final PostRepository postRepository;


    @Override
    public void likePost(String userId, String postId) {
        Post p = postRepository.findById(postId).orElseThrow(() -> new RuntimeException("Post not found"));
        if(p.getLikes()==null) p.setLikes(new HashSet<>());
        if(p.getLikes().contains(userId)) return;
        p.getLikes().add(userId);
        p.setLikeCount(p.getLikeCount()+1);
        postRepository.save(p);
    }

    @Override
    public void unlikePost(String userId, String postId) {
        Post p = postRepository.findById(postId).orElseThrow(() -> new RuntimeException("Post not found"));
        if(p.getLikes()==null) return;
        if(!p.getLikes().contains(userId)) return;
        p.getLikes().remove(userId);
        p.setLikeCount(p.getLikeCount()-1);
        postRepository.save(p);
    }

    @Override
    public void repostPost(String userId, PostRequest request) {
        String  id = System.currentTimeMillis()+"-"+userId+"-"+Thread.currentThread().threadId();

        Post Pos = Post.builder()
                .postId(id)
                .userId(userId)
                .date(java.time.LocalDateTime.now())
                .postContent(request.postContent())
                .files(request.files())
                .likeCount(0)
                .parentPostId(request.parentPostId())
                .build();
        postRepository.save(Pos);
    }

    @Override
    public void undoRepost(String userId, String postId) {
        postRepository.deleteById(postId);
    }

    @Override
    public List<CommentDTO> getComments(String postId) {
        Post p = postRepository.findById(postId).orElseThrow(() -> new RuntimeException("Post not found"));
        if (p.getComments() == null) return new ArrayList<>();
        return p.getComments().stream().map(c -> {
            CommentDTO dto = new CommentDTO();
            dto.setCommentId(c.getInteractionId());
            dto.setUserId(c.getUserId());
            dto.setContent(c.getComment());
            dto.setDate(c.getDate());
            dto.setFiles(c.getFiles());
            return dto;
        }).toList();
    }

    @Override
    public void commentPost(String userId,String postId,  CommentRequest request) {
        Post p = postRepository.findById(postId).orElseThrow(() -> new RuntimeException("Post not found"));
        String  id = System.currentTimeMillis()+"|/|"+userId+"|/|"+Thread.currentThread().threadId();
        Comment c = Comment.builder()
                .interactionId(id)
                .postId(postId)
                .userId(userId)
                .date(java.time.LocalDateTime.now())
                .comment(request.content())
                .files(request.files())
                .build();
        if(p.getComments()==null) p.setComments(new ArrayList<>());
        p.getComments().add(c);
        postRepository.save(p);
    }

}
