import { useEffect, useState } from "react";
import api from "../api/axios.js";
import { useAuth } from "../context/AuthContext.jsx";
import PostCard from "../components/PostCard.jsx";

export default function PostPage() {
  const { user } = useAuth();
  const [posts, setPosts] = useState([]);
  const [content, setContent] = useState("");
  const [imageUrl, setImageUrl] = useState("");
  const [loading, setLoading] = useState(true);
  const [posting, setPosting] = useState(false);
  const [error, setError] = useState("");

  const loadPosts = async () => {
    setLoading(true);
    try {
      const res = await api.get("/posts");
      setPosts(res.data);
    } catch (err) {
      console.error("Failed to load posts", err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadPosts();
  }, []);

  const createPost = async (e) => {
    e.preventDefault();
    if (!content.trim()) return;
    setPosting(true);
    setError("");
    try {
      await api.post("/posts", { content: content.trim(), imageUrl: imageUrl.trim() || null });
      setContent("");
      setImageUrl("");
      await loadPosts();
    } catch (err) {
      setError(err.response?.data?.message || "Could not publish your post.");
    } finally {
      setPosting(false);
    }
  };

  const handleDeleted = (id) => {
    setPosts((prev) => prev.filter((p) => p.id !== id));
  };

  return (
    <div className="page">
      <h2 className="page-title">Create a post</h2>
      <p className="page-subtitle">Share something with everyone on the platform.</p>

      <form className="composer" onSubmit={createPost}>
        <textarea
          placeholder="Write your post…"
          value={content}
          onChange={(e) => setContent(e.target.value)}
          maxLength={2000}
          rows={4}
        />
        <input
          type="text"
          className="composer-image-input"
          placeholder="Optional image URL"
          value={imageUrl}
          onChange={(e) => setImageUrl(e.target.value)}
        />
        <div className="composer-row">
          {error && <span className="auth-error">{error}</span>}
          <button type="submit" className="btn btn-primary" disabled={posting || !content.trim()}>
            {posting ? "Posting…" : "Publish"}
          </button>
        </div>
      </form>

      <h3 className="section-title">All posts</h3>

      {loading ? (
        <p className="muted">Loading posts…</p>
      ) : posts.length === 0 ? (
        <div className="empty-state">
          <p>No posts yet — be the first to publish one.</p>
        </div>
      ) : (
        <div className="post-list">
          {posts.map((post) => (
            <PostCard
              key={post.id}
              post={post}
              currentUsername={user?.username}
              currentUserId={user?.userId}
              onDeleted={handleDeleted}
            />
          ))}
        </div>
      )}
    </div>
  );
}
