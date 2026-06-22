package com.socialmedia.controller;

import com.socialmedia.dto.PostDTO;
import com.socialmedia.security.SecurityUtils;
import com.socialmedia.service.FeedService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Returns posts from the current user and the people they follow,
 * which is what the FeedPage in the React frontend displays.
 */
@RestController
@RequestMapping("/api/feed")
public class FeedController {

    @Autowired
    private FeedService feedService;

    @GetMapping
    public ResponseEntity<List<PostDTO>> getFeed() {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(feedService.getFeed(email));
    }
}
