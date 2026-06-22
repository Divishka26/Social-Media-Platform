package com.socialmedia.service;

import com.socialmedia.dto.PostCreateDTO;
import com.socialmedia.dto.PostDTO;
import com.socialmedia.exception.ResourceNotFoundException;
import com.socialmedia.model.Post;
import com.socialmedia.model.User;
import com.socialmedia.repository.CommentRepository;
import com.socialmedia.repository.LikeRepository;
import com.socialmedia.repository.PostRepository;
import com.socialmedia.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PostService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private CommentRepository commentRepository;

    public PostDTO createPost(PostCreateDTO dto, String currentUserEmail) {
        User user = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Post post = new Post();
        post.setContent(dto.getContent());
        post.setImageUrl(dto.getImageUrl());
        post.setUser(user);

        Post saved = postRepository.save(post);
        return mapToDTO(saved, user.getId());
    }

    public List<PostDTO> getAllPosts(String currentUserEmail) {
        Long currentUserId = resolveCurrentUserId(currentUserEmail);
        return postRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(p -> mapToDTO(p, currentUserId))
                .toList();
    }

    public PostDTO getPostById(Long id, String currentUserEmail) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));
        Long currentUserId = resolveCurrentUserId(currentUserEmail);
        return mapToDTO(post, currentUserId);
    }

    public List<PostDTO> getPostsByUser(Long userId, String currentUserEmail) {
        Long currentUserId = resolveCurrentUserId(currentUserEmail);
        return postRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(p -> mapToDTO(p, currentUserId))
                .toList();
    }

    public PostDTO updatePost(Long id, PostCreateDTO dto, String currentUserEmail) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));

        if (!post.getUser().getEmail().equals(currentUserEmail)) {
            throw new AccessDeniedException("You can only edit your own posts");
        }

        post.setContent(dto.getContent());
        if (dto.getImageUrl() != null) {
            post.setImageUrl(dto.getImageUrl());
        }

        Post saved = postRepository.save(post);
        return mapToDTO(saved, post.getUser().getId());
    }

    public void deletePost(Long id, String currentUserEmail) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));

        if (!post.getUser().getEmail().equals(currentUserEmail)) {
            throw new AccessDeniedException("You can only delete your own posts");
        }

        postRepository.delete(post);
    }

    private Long resolveCurrentUserId(String currentUserEmail) {
        if (currentUserEmail == null) {
            return null;
        }
        return userRepository.findByEmail(currentUserEmail).map(User::getId).orElse(null);
    }

    public PostDTO mapToDTO(Post post, Long currentUserId) {
        PostDTO dto = new PostDTO();
        dto.setId(post.getId());
        dto.setContent(post.getContent());
        dto.setImageUrl(post.getImageUrl());
        dto.setCreatedAt(post.getCreatedAt());
        dto.setUserId(post.getUser().getId());
        dto.setUsername(post.getUser().getUsername());
        dto.setProfilePicture(post.getUser().getProfilePicture());
        dto.setLikesCount(likeRepository.countByPostId(post.getId()));
        dto.setCommentsCount(commentRepository.countByPostId(post.getId()));

        if (currentUserId != null) {
            dto.setLikedByCurrentUser(likeRepository.existsByUserIdAndPostId(currentUserId, post.getId()));
        }

        return dto;
    }
}
