import { NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";

function PulseMark() {
  return (
    <svg width="22" height="22" viewBox="0 0 22 22" fill="none" aria-hidden="true">
      <path
        d="M1 11h4l2-7 4 14 3-9 2 2h5"
        stroke="var(--accent)"
        strokeWidth="2.2"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
    </svg>
  );
}

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/");
  };

  return (
    <header className="navbar">
      <div className="navbar-brand">
        <PulseMark />
        <span>Pulse</span>
      </div>

      <nav className="navbar-links">
        <NavLink to="/feed" className={({ isActive }) => (isActive ? "nav-link active" : "nav-link")}>
          Feed
        </NavLink>
        <NavLink to="/posts" className={({ isActive }) => (isActive ? "nav-link active" : "nav-link")}>
          Create
        </NavLink>
        <NavLink to="/activity" className={({ isActive }) => (isActive ? "nav-link active" : "nav-link")}>
          Activity
        </NavLink>
        <NavLink to="/profile" className={({ isActive }) => (isActive ? "nav-link active" : "nav-link")}>
          Profile
        </NavLink>
      </nav>

      <div className="navbar-user">
        <span className="navbar-username">@{user?.username}</span>
        <button className="btn btn-ghost" onClick={handleLogout}>
          Log out
        </button>
      </div>
    </header>
  );
}
