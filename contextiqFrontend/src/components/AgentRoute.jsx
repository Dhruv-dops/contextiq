import { Navigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function AgentRoute({ children }) {
  const { user } = useAuth();
  if (user && user.role !== "AGENT" && user.role !== "ADMIN") {
    return <Navigate to="/tickets" replace />;
  }
  return children;
}