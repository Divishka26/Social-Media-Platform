package com.socialmedia.service;

import com.socialmedia.dto.UserDTO;
import com.socialmedia.exception.BadRequestException;
import com.socialmedia.exception.ResourceNotFoundException;
import com.socialmedia.model.ActivityFeed;
import com.socialmedia.model.Follow;
import com.socialmedia.model.User;
import com.socialmedia.repository.ActivityFeedRepository;
import com.socialmedia.repository.FollowRepository;
import com.socialmedia.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FollowService {

    @Autowired
    private FollowRepository followRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ActivityFeedRepository activityFeedRepository;

    @Autowired
    private UserService userService;

    public void followUser(Long targetUserId, String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (currentUser.getId().equals(targetUserId)) {
            throw new BadRequestException("You cannot follow yourself");
        }

        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + targetUserId));

        if (followRepository.existsByFollowerIdAndFollowingId(currentUser.getId(), targetUserId)) {
            throw new BadRequestException("You already follow this user");
        }

        followRepository.save(new Follow(currentUser, target));

        ActivityFeed activity = new ActivityFeed(
                "FOLLOW",
                currentUser.getUsername() + " started following you",
                target
        );
        activityFeedRepository.save(activity);
    }

    public void unfollowUser(Long targetUserId, String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!userRepository.existsById(targetUserId)) {
            throw new ResourceNotFoundException("User not found with id: " + targetUserId);
        }

        followRepository.deleteByFollowerIdAndFollowingId(currentUser.getId(), targetUserId);
    }

    public List<UserDTO> getFollowers(Long userId, String currentUserEmail) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        Long currentUserId = resolveCurrentUserId(currentUserEmail);
        return followRepository.findByFollowingId(userId).stream()
                .map(f -> userService.mapToDTO(f.getFollower(), currentUserId))
                .toList();
    }

    public List<UserDTO> getFollowing(Long userId, String currentUserEmail) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        Long currentUserId = resolveCurrentUserId(currentUserEmail);
        return followRepository.findByFollowerId(userId).stream()
                .map(f -> userService.mapToDTO(f.getFollowing(), currentUserId))
                .toList();
    }

    private Long resolveCurrentUserId(String currentUserEmail) {
        if (currentUserEmail == null) {
            return null;
        }
        return userRepository.findByEmail(currentUserEmail).map(User::getId).orElse(null);
    }
}
