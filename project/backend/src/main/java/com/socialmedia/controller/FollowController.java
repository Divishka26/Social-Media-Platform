package com.socialmedia.controller;

import com.socialmedia.dto.MessageResponse;
import com.socialmedia.dto.UserDTO;
import com.socialmedia.security.SecurityUtils;
import com.socialmedia.service.FollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/follows")
public class FollowController {

    @Autowired
    private FollowService followService;

    @PostMapping("/{userId}")
    public ResponseEntity<MessageResponse> followUser(@PathVariable Long userId) {
        String email = SecurityUtils.getCurrentUserEmail();
        followService.followUser(userId, email);
        return ResponseEntity.ok(new MessageResponse("User followed successfully"));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<MessageResponse> unfollowUser(@PathVariable Long userId) {
        String email = SecurityUtils.getCurrentUserEmail();
        followService.unfollowUser(userId, email);
        return ResponseEntity.ok(new MessageResponse("User unfollowed successfully"));
    }

    @GetMapping("/followers/{userId}")
    public ResponseEntity<List<UserDTO>> getFollowers(@PathVariable Long userId) {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(followService.getFollowers(userId, email));
    }

    @GetMapping("/following/{userId}")
    public ResponseEntity<List<UserDTO>> getFollowing(@PathVariable Long userId) {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(followService.getFollowing(userId, email));
    }
}
