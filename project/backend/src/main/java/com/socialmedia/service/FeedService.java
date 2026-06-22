package com.socialmedia.service;

import com.socialmedia.dto.PostDTO;
import com.socialmedia.exception.ResourceNotFoundException;
import com.socialmedia.model.Follow;
import com.socialmedia.model.User;
import com.socialmedia.repository.FollowRepository;
import com.socialmedia.repository.PostRepository;
import com.socialmedia.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class FeedService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FollowRepository followRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private PostService postService;

    /** Posts from the current user and everyone they follow, newest first. */
    public List<PostDTO> getFeed(String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Long> userIds = new ArrayList<>();
        userIds.add(currentUser.getId());
        for (Follow follow : followRepository.findByFollowerId(currentUser.getId())) {
            userIds.add(follow.getFollowing().getId());
        }

        return postRepository.findByUserIdInOrderByCreatedAtDesc(userIds).stream()
                .map(p -> postService.mapToDTO(p, currentUser.getId()))
                .toList();
    }
}
