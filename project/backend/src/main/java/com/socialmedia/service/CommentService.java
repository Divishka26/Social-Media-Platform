package com.socialmedia.service;

import com.socialmedia.dto.CommentCreateDTO;
import com.socialmedia.dto.CommentDTO;
import com.socialmedia.exception.ResourceNotFoundException;
import com.socialmedia.model.ActivityFeed;
import com.socialmedia.model.Comment;
import com.socialmedia.model.Post;
import com.socialmedia.model.User;
import com.socialmedia.repository.ActivityFeedRepository;
import com.socialmedia.repository.CommentRepository;
import com.socialmedia.repository.PostRepository;
import com.socialmedia.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ActivityFeedRepository activityFeedRepository;

    public CommentDTO addComment(CommentCreateDTO dto, String currentUserEmail) {
        User user = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Post post = postRepository.findById(dto.getPostId())
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + dto.getPostId()));

        Comment comment = new Comment(dto.getContent(), user, post);
        Comment saved = commentRepository.save(comment);

        // Notify the post owner, unless they are commenting on their own post.
        if (!post.getUser().getId().equals(user.getId())) {
            ActivityFeed activity = new ActivityFeed(
                    "COMMENT",
                    user.getUsername() + " commented on your post",
                    post.getUser()
            );
            activityFeedRepository.save(activity);
        }

        return mapToDTO(saved);
    }

    public List<CommentDTO> getCommentsByPost(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }
        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId).stream()
                .map(this::mapToDTO)
                .toList();
    }

    public void deleteComment(Long id, String currentUserEmail) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + id));

        boolean isCommentOwner = comment.getUser().getEmail().equals(currentUserEmail);
        boolean isPostOwner = comment.getPost().getUser().getEmail().equals(currentUserEmail);

        if (!isCommentOwner && !isPostOwner) {
            throw new AccessDeniedException("You can only delete your own comments");
        }

        commentRepository.delete(comment);
    }

    private CommentDTO mapToDTO(Comment comment) {
        CommentDTO dto = new CommentDTO();
        dto.setId(comment.getId());
        dto.setContent(comment.getContent());
        dto.setUsername(comment.getUser().getUsername());
        dto.setUserId(comment.getUser().getId());
        dto.setPostId(comment.getPost().getId());
        dto.setCreatedAt(comment.getCreatedAt());
        return dto;
    }
}
