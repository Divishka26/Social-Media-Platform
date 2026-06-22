package com.socialmedia.controller;

import com.socialmedia.dto.CommentCreateDTO;
import com.socialmedia.dto.CommentDTO;
import com.socialmedia.dto.MessageResponse;
import com.socialmedia.security.SecurityUtils;
import com.socialmedia.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping
    public ResponseEntity<CommentDTO> addComment(@Valid @RequestBody CommentCreateDTO request) {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.addComment(request, email));
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<List<CommentDTO>> getComments(@PathVariable Long postId) {
        return ResponseEntity.ok(commentService.getCommentsByPost(postId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteComment(@PathVariable Long id) {
        String email = SecurityUtils.getCurrentUserEmail();
        commentService.deleteComment(id, email);
        return ResponseEntity.ok(new MessageResponse("Comment deleted successfully"));
    }
}
