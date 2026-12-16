import { NavLink } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

function Logo() {
  return (
    <div className="flex items-center gap-2 font-[Bricolage_Grotesque] text-xl font-bold">
      <span className="grid h-9 w-9 place-items-center rounded-lg bg-brand text-sm">
        IQ
      </span>
      ContextIQ
    </div>
  );
}

const linkCls = ({ isActive }) =>
  `flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition ${
    isActive
      ? "bg-white/15 text-white"
      : "text-white/70 hover:bg-white/10 hover:text-white"
  }`;

export default function AppShell({ children }) {
  const { user, logout } = useAuth();
  const initial = user?.email?.[0]?.toUpperCase() || "?";

  return (
    <div className="min-h-screen bg-slate-50 lg:pl-64">
      {/* Sidebar (desktop) */}
      <aside className="fixed inset-y-0 left-0 hidden w-64 flex-col bg-ink text-white lg:flex">
        <div className="px-6 py-6">
          <Logo />
        </div>

        <nav className="flex-1 space-y-1 px-3">
          {user?.role === "ADMIN" && (
            <NavLink to="/admin/dashboard" className={linkCls}>
              <span>📊</span> Dashboard
            </NavLink>
          )}

          <NavLink
            to={user?.role === "CUSTOMER" ? "/tickets" : "/agent/tickets"}
            className={linkCls}
          >
            <span>🎫</span>{" "}
            {user?.role === "CUSTOMER" ? "My tickets" : "Inbox"}
          </NavLink>

          {user?.role === "ADMIN" && (
            <>
              <NavLink to="/admin/knowledge" end className={linkCls}>
                <span>📚</span> Knowledge
              </NavLink>
              <NavLink to="/admin/knowledge/search" className={linkCls}>
                <span>🔎</span> Knowledge search
              </NavLink>
              <NavLink to="/admin/users" className={linkCls}>
                <span>👥</span> Users
              </NavLink>
              <NavLink to="/admin/audit" className={linkCls}>
                <span>🧾</span> Audit log
              </NavLink>
            </>
          )}
        </nav>

        <div className="border-t border-white/10 p-4">
          <div className="flex items-center gap-3">
            <span className="grid h-10 w-10 place-items-center rounded-full bg-brand font-semibold">
              {initial}
            </span>
            <div className="min-w-0">
              <p className="truncate text-sm font-medium">{user?.email}</p>
              <p className="text-xs text-white/60">{user?.role}</p>
            </div>
          </div>
          <button
            onClick={logout}
            className="mt-3 w-full rounded-lg border border-white/25 py-2 text-sm transition hover:bg-white/10"
          >
            Logout
          </button>
        </div>
      </aside>

      {/* Top bar (mobile) */}
      <header className="flex items-center justify-between bg-ink px-4 py-3 text-white lg:hidden">
        <Logo />
        <button
          onClick={logout}
          className="rounded-lg border border-white/25 px-3 py-1.5 text-sm"
        >
          Logout
        </button>
      </header>

      <main className="px-6 py-8 lg:px-10">{children}</main>
    </div>
  );
}