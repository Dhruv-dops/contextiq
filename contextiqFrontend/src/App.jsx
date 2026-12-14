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

function HomeRedirect() {
  const { user } = useAuth();
  return (
    <Navigate to={user?.role === "CUSTOMER" ? "/tickets" : "/agent/tickets"} replace />
  );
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