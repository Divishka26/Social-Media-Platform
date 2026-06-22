package com.socialmedia.dto;

public class LikeDTO {

    private Long userId;
    private Long postId;
    private long likesCount;
    private boolean likedByCurrentUser;

    public LikeDTO() {
    }

    public LikeDTO(Long userId, Long postId, long likesCount, boolean likedByCurrentUser) {
        this.userId = userId;
        this.postId = postId;
        this.likesCount = likesCount;
        this.likedByCurrentUser = likedByCurrentUser;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public long getLikesCount() {
        return likesCount;
    }

    public void setLikesCount(long likesCount) {
        this.likesCount = likesCount;
    }

    public boolean isLikedByCurrentUser() {
        return likedByCurrentUser;
    }

    public void setLikedByCurrentUser(boolean likedByCurrentUser) {
        this.likedByCurrentUser = likedByCurrentUser;
    }
}
