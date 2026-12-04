import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function HomePage() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  async function handleLogout() {
    await logout();
    navigate("/login");
  }

  return (
    <div className="p-8 space-y-4">
      <h1 className="text-2xl font-bold">Welcome, {user.fullName}</h1>
      <p>Email: {user.email}</p>
      <p>Role: {user.role}</p>
      <button onClick={handleLogout} className="bg-red-600 text-white rounded px-4 py-2">
        Logout
      </button>
    </div>
  );
}