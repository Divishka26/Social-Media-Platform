import { useState } from "react";
import { Link } from "react-router-dom";
import api from "../api/axios.js";
import CommentBox from "./CommentBox.jsx";

function timeAgo(dateString) {
  const diff = Math.floor((Date.now() - new Date(dateString)) / 1000);
  if (diff < 60) return "just now";
  if (diff < 3600) return `${Math.floor(diff / 60)}m ago`;
  if (diff < 86400) return `${Math.floor(diff / 3600)}h ago`;
  return `${Math.floor(diff / 86400)}d ago`;
}

function initials(name) {
  return name ? name.slice(0, 2).toUpperCase() : "??";
}

export default function PostCard({ post, currentUsername, currentUserId, onDeleted }) {
  const [liked, setLiked] = useState(post.likedByCurrentUser);
  const [likeCount, setLikeCount] = useState(post.likesCount);
  const [commentCount, setCommentCount] = useState(post.commentsCount);
  const [showComments, setShowComments] = useState(false);
  const [busy, setBusy] = useState(false);

  const isOwner = currentUserId && String(post.userId) === String(currentUserId);

  const toggleLike = async () => {
    if (busy) return;
    setBusy(true);
    try {
      if (liked) {
        const res = await api.delete(`/likes/${post.id}`);
        setLiked(false);
        setLikeCount(res.data.likesCount);
      } else {
        const res = await api.post(`/likes/${post.id}`);
        setLiked(true);
        setLikeCount(res.data.likesCount);
      }
    } catch (err) {
      console.error("Failed to toggle like", err);
    } finally {
      setBusy(false);
    }
  };

  const handleDelete = async () => {
    if (!window.confirm("Delete this post?")) return;
    try {
      await api.delete(`/posts/${post.id}`);
      if (onDeleted) onDeleted(post.id);
    } catch (err) {
      console.error("Failed to delete post", err);
    }
  };

  return (
    <article className="post-card">
      <div className="post-header">
        <Link to={`/profile/${post.userId}`} className="avatar">
          {initials(post.username)}
        </Link>
        <div className="post-meta">
          <Link to={`/profile/${post.userId}`} className="post-author">
            @{post.username}
          </Link>
          <span className="post-time">{timeAgo(post.createdAt)}</span>
        </div>
        {isOwner && (
          <button className="link-btn danger" onClick={handleDelete}>
            delete
          </button>
        )}
      </div>

      <p className="post-content">{post.content}</p>

      {post.imageUrl && <img className="post-image" src={post.imageUrl} alt="" />}

      <div className="post-actions">
        <button className={liked ? "action-btn liked" : "action-btn"} onClick={toggleLike} disabled={busy}>
          {liked ? "♥" : "♡"} {likeCount}
        </button>
        <button className="action-btn" onClick={() => setShowComments((s) => !s)}>
          ◯ {commentCount} {showComments ? "Hide" : "Comments"}
        </button>
      </div>

      {showComments && (
        <CommentBox
          postId={post.id}
          currentUsername={currentUsername}
          onCommentAdded={() => setCommentCount((c) => c + 1)}
        />
      )}
    </article>
  );
}
