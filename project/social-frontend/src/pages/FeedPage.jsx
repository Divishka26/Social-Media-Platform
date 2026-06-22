import { useEffect, useState } from "react";
import api from "../api/axios.js";
import { useAuth } from "../context/AuthContext.jsx";
import PostCard from "../components/PostCard.jsx";

export default function FeedPage() {
  const { user } = useAuth();
  const [posts, setPosts] = useState([]);
  const [content, setContent] = useState("");
  const [loading, setLoading] = useState(true);
  const [posting, setPosting] = useState(false);
  const [error, setError] = useState("");

  const fetchFeed = async () => {
    setLoading(true);
    try {
      const res = await api.get("/feed");
      setPosts(res.data);
    } catch (err) {
      console.error("Failed to load feed", err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchFeed();
  }, []);

  const createPost = async (e) => {
    e.preventDefault();
    if (!content.trim()) return;
    setPosting(true);
    setError("");
    try {
      await api.post("/posts", { content: content.trim() });
      setContent("");
      await fetchFeed();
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
    <div className="page feed-page">
      <h2 className="page-title">Your feed</h2>
      <p className="page-subtitle">Posts from you and the people you follow.</p>

      <form className="composer" onSubmit={createPost}>
        <textarea
          placeholder={`What's on your mind, @${user?.username}?`}
          value={content}
          onChange={(e) => setContent(e.target.value)}
          maxLength={2000}
          rows={3}
        />
        <div className="composer-row">
          {error && <span className="auth-error">{error}</span>}
          <button type="submit" className="btn btn-primary" disabled={posting || !content.trim()}>
            {posting ? "Posting…" : "Post"}
          </button>
        </div>
      </form>

      {loading ? (
        <p className="muted">Loading feed…</p>
      ) : posts.length === 0 ? (
        <div className="empty-state">
          <p>Your feed is quiet right now.</p>
          <p className="muted small">Follow a few people from Profile search, or write the first post above.</p>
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
