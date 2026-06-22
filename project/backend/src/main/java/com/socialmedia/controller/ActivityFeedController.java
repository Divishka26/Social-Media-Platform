package com.socialmedia.controller;

import com.socialmedia.dto.ActivityFeedDTO;
import com.socialmedia.security.SecurityUtils;
import com.socialmedia.service.ActivityFeedService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Returns notification-style activity ("X liked your post", "Y started following you")
 * for the current user. This powers the ActivityPage in the React frontend.
 */
@RestController
@RequestMapping("/api/activity")
public class ActivityFeedController {

    @Autowired
    private ActivityFeedService activityFeedService;

    @GetMapping
    public ResponseEntity<List<ActivityFeedDTO>> getActivity() {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(activityFeedService.getActivityForCurrentUser(email));
    }
}
