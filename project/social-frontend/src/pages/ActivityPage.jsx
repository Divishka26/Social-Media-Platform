import { useEffect, useState } from "react";
import api from "../api/axios.js";

function timeAgo(dateString) {
  const diff = Math.floor((Date.now() - new Date(dateString)) / 1000);
  if (diff < 60) return "just now";
  if (diff < 3600) return `${Math.floor(diff / 60)}m ago`;
  if (diff < 86400) return `${Math.floor(diff / 3600)}h ago`;
  return `${Math.floor(diff / 86400)}d ago`;
}

const ICONS = {
  LIKE: "♥",
  COMMENT: "◯",
  FOLLOW: "＋",
  POST: "✎",
};

export default function ActivityPage() {
  const [activities, setActivities] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const load = async () => {
      try {
        const res = await api.get("/activity");
        setActivities(res.data);
      } catch (err) {
        console.error("Failed to load activity", err);
      } finally {
        setLoading(false);
      }
    };
    load();
  }, []);

  return (
    <div className="page">
      <h2 className="page-title">Activity</h2>
      <p className="page-subtitle">Notifications about your posts and profile.</p>

      {loading ? (
        <p className="muted">Loading activity…</p>
      ) : activities.length === 0 ? (
        <div className="empty-state">
          <p>Nothing to show yet.</p>
          <p className="muted small">When someone likes your post or follows you, it will appear here.</p>
        </div>
      ) : (
        <ul className="activity-list">
          {activities.map((a) => (
            <li key={a.id} className={`activity-item activity-${a.activityType.toLowerCase()}`}>
              <span className="activity-icon">{ICONS[a.activityType] || "•"}</span>
              <span className="activity-desc">{a.description}</span>
              <span className="activity-time">{timeAgo(a.createdAt)}</span>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
