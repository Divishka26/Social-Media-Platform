package com.socialmedia.controller;

import com.socialmedia.dto.MessageResponse;
import com.socialmedia.dto.PostCreateDTO;
import com.socialmedia.dto.PostDTO;
import com.socialmedia.security.SecurityUtils;
import com.socialmedia.service.PostService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private PostService postService;

    @PostMapping
    public ResponseEntity<PostDTO> createPost(@Valid @RequestBody PostCreateDTO request) {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.createPost(request, email));
    }

    @GetMapping
    public ResponseEntity<List<PostDTO>> getAllPosts() {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(postService.getAllPosts(email));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostDTO> getPost(@PathVariable Long id) {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(postService.getPostById(id, email));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PostDTO>> getPostsByUser(@PathVariable Long userId) {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(postService.getPostsByUser(userId, email));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostDTO> updatePost(@PathVariable Long id, @Valid @RequestBody PostCreateDTO request) {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(postService.updatePost(id, request, email));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deletePost(@PathVariable Long id) {
        String email = SecurityUtils.getCurrentUserEmail();
        postService.deletePost(id, email);
        return ResponseEntity.ok(new MessageResponse("Post deleted successfully"));
    }
}
