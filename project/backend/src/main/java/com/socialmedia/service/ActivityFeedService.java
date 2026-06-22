package com.socialmedia.service;

import com.socialmedia.dto.ActivityFeedDTO;
import com.socialmedia.exception.ResourceNotFoundException;
import com.socialmedia.model.ActivityFeed;
import com.socialmedia.model.User;
import com.socialmedia.repository.ActivityFeedRepository;
import com.socialmedia.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ActivityFeedService {

    @Autowired
    private ActivityFeedRepository activityFeedRepository;

    @Autowired
    private UserRepository userRepository;

    /** Notification-style activity for the current user: who liked/commented/followed them. */
    public List<ActivityFeedDTO> getActivityForCurrentUser(String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return activityFeedRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId()).stream()
                .map(this::mapToDTO)
                .toList();
    }

    private ActivityFeedDTO mapToDTO(ActivityFeed activity) {
        ActivityFeedDTO dto = new ActivityFeedDTO();
        dto.setId(activity.getId());
        dto.setActivityType(activity.getActivityType());
        dto.setDescription(activity.getDescription());
        dto.setUsername(activity.getUser().getUsername());
        dto.setCreatedAt(activity.getCreatedAt());
        return dto;
    }
}
