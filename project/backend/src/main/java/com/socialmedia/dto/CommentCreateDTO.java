package com.socialmedia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CommentCreateDTO {

    @NotNull(message = "postId is required")
    private Long postId;

    @NotBlank(message = "Comment content cannot be empty")
    @Size(max = 1000, message = "Comment must be under 1000 characters")
    private String content;

    public CommentCreateDTO() {
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
