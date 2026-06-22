import { useState } from "react";
import api from "../api/axios.js";

export default function FollowButton({ userId, initiallyFollowing, onChange }) {
  const [following, setFollowing] = useState(!!initiallyFollowing);
  const [busy, setBusy] = useState(false);

  const toggle = async () => {
    setBusy(true);
    try {
      if (following) {
        await api.delete(`/follows/${userId}`);
        setFollowing(false);
        if (onChange) onChange(false);
      } else {
        await api.post(`/follows/${userId}`);
        setFollowing(true);
        if (onChange) onChange(true);
      }
    } catch (err) {
      console.error("Failed to toggle follow", err);
    } finally {
      setBusy(false);
    }
  };

  return (
    <button
      className={following ? "btn btn-outline btn-small" : "btn btn-primary btn-small"}
      onClick={toggle}
      disabled={busy}
    >
      {following ? "Following" : "Follow"}
    </button>
  );
}
