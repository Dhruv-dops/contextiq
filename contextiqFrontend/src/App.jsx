import { Routes, Route, Navigate } from "react-router-dom";
import ProtectedRoute from "./components/ProtectedRoute";
import AgentRoute from "./components/AgentRoute";
import AdminRoute from "./components/AdminRoute";
import { useAuth } from "./context/AuthContext";
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";
import TicketsPage from "./pages/TicketsPage";
import TicketDetailPage from "./pages/TicketDetailPage";
import AgentInboxPage from "./pages/AgentInboxPage";
import AgentTicketPage from "./pages/AgentTicketPage";
import KnowledgePage from "./pages/KnowledgePage";
import KnowledgeSearchPage from "./pages/KnowledgeSearchPage";
import AdminDashboardPage from "./pages/AdminDashboardPage";
import AdminUsersPage from "./pages/AdminUsersPage";
import AdminAuditPage from "./pages/AdminAuditPage";

function HomeRedirect() {
  const { user } = useAuth();
  const target =
    user?.role === "CUSTOMER"
      ? "/tickets"
      : user?.role === "ADMIN"
      ? "/admin/dashboard"
      : "/agent/tickets";
  return <Navigate to={target} replace />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />

      <Route path="/" element={<ProtectedRoute><HomeRedirect /></ProtectedRoute>} />

      <Route path="/tickets" element={<ProtectedRoute><TicketsPage /></ProtectedRoute>} />
      <Route path="/tickets/:id" element={<ProtectedRoute><TicketDetailPage /></ProtectedRoute>} />

      <Route
        path="/agent/tickets"
        element={<ProtectedRoute><AgentRoute><AgentInboxPage /></AgentRoute></ProtectedRoute>}
      />
      <Route
        path="/agent/tickets/:id"
        element={<ProtectedRoute><AgentRoute><AgentTicketPage /></AgentRoute></ProtectedRoute>}
      />

      <Route
        path="/admin/dashboard"
        element={<ProtectedRoute><AdminRoute><AdminDashboardPage /></AdminRoute></ProtectedRoute>}
      />
      <Route
        path="/admin/users"
        element={<ProtectedRoute><AdminRoute><AdminUsersPage /></AdminRoute></ProtectedRoute>}
      />
      <Route
        path="/admin/audit"
        element={<ProtectedRoute><AdminRoute><AdminAuditPage /></AdminRoute></ProtectedRoute>}
      />
      <Route
        path="/admin/knowledge"
        element={<ProtectedRoute><AdminRoute><KnowledgePage /></AdminRoute></ProtectedRoute>}
      />
      <Route
        path="/admin/knowledge/search"
        element={<ProtectedRoute><AdminRoute><KnowledgeSearchPage /></AdminRoute></ProtectedRoute>}
      />
    </Routes>
  );
}