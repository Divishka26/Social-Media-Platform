package com.socialmedia.service;

import com.socialmedia.dto.LikeDTO;
import com.socialmedia.exception.BadRequestException;
import com.socialmedia.exception.ResourceNotFoundException;
import com.socialmedia.model.ActivityFeed;
import com.socialmedia.model.Like;
import com.socialmedia.model.Post;
import com.socialmedia.model.User;
import com.socialmedia.repository.ActivityFeedRepository;
import com.socialmedia.repository.LikeRepository;
import com.socialmedia.repository.PostRepository;
import com.socialmedia.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LikeService {

    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ActivityFeedRepository activityFeedRepository;

    public LikeDTO likePost(Long postId, String currentUserEmail) {
        User user = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));

        if (likeRepository.existsByUserIdAndPostId(user.getId(), postId)) {
            throw new BadRequestException("You already liked this post");
        }

        likeRepository.save(new Like(user, post));

        if (!post.getUser().getId().equals(user.getId())) {
            ActivityFeed activity = new ActivityFeed(
                    "LIKE",
                    user.getUsername() + " liked your post",
                    post.getUser()
            );
            activityFeedRepository.save(activity);
        }

        return buildLikeDTO(user.getId(), postId);
    }

    public LikeDTO unlikePost(Long postId, String currentUserEmail) {
        User user = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }

        likeRepository.deleteByUserIdAndPostId(user.getId(), postId);

        return buildLikeDTO(user.getId(), postId);
    }

    public LikeDTO getLikeInfo(Long postId, String currentUserEmail) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }

        Long currentUserId = null;
        if (currentUserEmail != null) {
            currentUserId = userRepository.findByEmail(currentUserEmail).map(User::getId).orElse(null);
        }

        return buildLikeDTO(currentUserId, postId);
    }

    private LikeDTO buildLikeDTO(Long currentUserId, Long postId) {
        long count = likeRepository.countByPostId(postId);
        boolean liked = currentUserId != null && likeRepository.existsByUserIdAndPostId(currentUserId, postId);
        return new LikeDTO(currentUserId, postId, count, liked);
    }
}
