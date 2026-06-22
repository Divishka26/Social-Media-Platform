import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import api from "../api/axios.js";
import { useAuth } from "../context/AuthContext.jsx";
import PostCard from "../components/PostCard.jsx";
import FollowButton from "../components/FollowButton.jsx";

export default function ProfilePage() {
  const { id } = useParams();
  const { user: authUser } = useAuth();

  const [profile, setProfile] = useState(null);
  const [posts, setPosts] = useState([]);
  const [loading, setLoading] = useState(true);

  const [editing, setEditing] = useState(false);
  const [bio, setBio] = useState("");
  const [profilePicture, setProfilePicture] = useState("");
  const [saving, setSaving] = useState(false);

  const [query, setQuery] = useState("");
  const [results, setResults] = useState([]);
  const [searching, setSearching] = useState(false);

  const isOwnProfile = !id || String(id) === String(authUser?.userId);

  const loadProfile = async () => {
    setLoading(true);
    try {
      const profileRes = id && !isOwnProfile ? await api.get(`/users/${id}`) : await api.get("/users/profile");
      setProfile(profileRes.data);
      setBio(profileRes.data.bio || "");
      setProfilePicture(profileRes.data.profilePicture || "");

      const postsRes = await api.get(`/posts/user/${profileRes.data.id}`);
      setPosts(postsRes.data);
    } catch (err) {
      console.error("Failed to load profile", err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadProfile();
    setEditing(false);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  const saveProfile = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const res = await api.put(`/users/${profile.id}`, { bio, profilePicture });
      setProfile(res.data);
      setEditing(false);
    } catch (err) {
      console.error("Failed to update profile", err);
    } finally {
      setSaving(false);
    }
  };

  const handleSearch = async (e) => {
    e.preventDefault();
    if (!query.trim()) {
      setResults([]);
      return;
    }
    setSearching(true);
    try {
      const res = await api.get("/users/search", { params: { query: query.trim() } });
      setResults(res.data.filter((u) => String(u.id) !== String(authUser?.userId)));
    } catch (err) {
      console.error("Search failed", err);
    } finally {
      setSearching(false);
    }
  };

  const handleDeleted = (postId) => {
    setPosts((prev) => prev.filter((p) => p.id !== postId));
  };

  if (loading || !profile) {
    return (
      <div className="page">
        <p className="muted">Loading profile…</p>
      </div>
    );
  }

  return (
    <div className="page">
      <div className="profile-header">
        <div className="avatar avatar-lg">{profile.username.slice(0, 2).toUpperCase()}</div>
        <div className="profile-info">
          <h2>@{profile.username}</h2>
          <p className="muted">{profile.bio || "No bio yet."}</p>
          <div className="profile-stats">
            <span>
              <strong>{profile.postsCount}</strong> posts
            </span>
            <span>
              <strong>{profile.followersCount}</strong> followers
            </span>
            <span>
              <strong>{profile.followingCount}</strong> following
            </span>
          </div>
        </div>
        <div className="profile-actions">
          {isOwnProfile ? (
            <button className="btn btn-outline btn-small" onClick={() => setEditing((e) => !e)}>
              {editing ? "Cancel" : "Edit profile"}
            </button>
          ) : (
            <FollowButton userId={profile.id} initiallyFollowing={profile.followedByCurrentUser} />
          )}
        </div>
      </div>

      {editing && (
        <form className="composer" onSubmit={saveProfile}>
          <label className="field">
            <span>Bio</span>
            <textarea value={bio} onChange={(e) => setBio(e.target.value)} maxLength={500} rows={3} />
          </label>
          <label className="field">
            <span>Profile picture URL</span>
            <input type="text" value={profilePicture} onChange={(e) => setProfilePicture(e.target.value)} />
          </label>
          <div className="composer-row">
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? "Saving…" : "Save changes"}
            </button>
          </div>
        </form>
      )}

      {isOwnProfile && (
        <div className="discover-section">
          <h3 className="section-title">Discover people</h3>
          <form className="search-form" onSubmit={handleSearch}>
            <input
              type="text"
              placeholder="Search by username…"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
            />
            <button type="submit" className="btn btn-small" disabled={searching}>
              Search
            </button>
          </form>
          {results.length > 0 && (
            <ul className="user-results">
              {results.map((u) => (
                <li key={u.id} className="user-result">
                  <div className="avatar">{u.username.slice(0, 2).toUpperCase()}</div>
                  <span>@{u.username}</span>
                  <FollowButton userId={u.id} initiallyFollowing={u.followedByCurrentUser} />
                </li>
              ))}
            </ul>
          )}
        </div>
      )}

      <h3 className="section-title">{isOwnProfile ? "Your posts" : `Posts by @${profile.username}`}</h3>

      {posts.length === 0 ? (
        <p className="muted small">No posts yet.</p>
      ) : (
        <div className="post-list">
          {posts.map((post) => (
            <PostCard
              key={post.id}
              post={post}
              currentUsername={authUser?.username}
              currentUserId={authUser?.userId}
              onDeleted={handleDeleted}
            />
          ))}
        </div>
      )}
    </div>
  );
}
