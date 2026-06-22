package com.socialmedia.controller;

import com.socialmedia.dto.LikeDTO;
import com.socialmedia.security.SecurityUtils;
import com.socialmedia.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/likes")
public class LikeController {

    @Autowired
    private LikeService likeService;

    @PostMapping("/{postId}")
    public ResponseEntity<LikeDTO> likePost(@PathVariable Long postId) {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(likeService.likePost(postId, email));
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<LikeDTO> unlikePost(@PathVariable Long postId) {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(likeService.unlikePost(postId, email));
    }

    @GetMapping("/{postId}")
    public ResponseEntity<LikeDTO> getLikes(@PathVariable Long postId) {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(likeService.getLikeInfo(postId, email));
    }
}
