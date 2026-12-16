import { useEffect, useState } from "react";
import AppShell from "../components/AppShell";
import { useAuth } from "../context/AuthContext";
import { getUsers, changeRole, setUserEnabled } from "../api/adminApi";

const ROLES = ["CUSTOMER", "AGENT", "ADMIN"];

export default function AdminUsersPage() {
  const { user: me } = useAuth();
  const [data, setData] = useState(null);
  const [q, setQ] = useState("");
  const [page, setPage] = useState(0);
  const [error, setError] = useState("");

  function load() {
    getUsers({ q, page, size: 10 })
      .then((d) => {
        setData(d);
        setError("");
      })
      .catch(() => setError("Could not load users."));
  }

  useEffect(load, [q, page]);

  async function run(action) {
    try {
      await action();
      load();
    } catch (err) {
      setError(err.response?.data?.message || "Action failed.");
    }
  }

  function onRole(u, role) {
    if (role === u.role) return;
    if (window.confirm(`Change ${u.email} to ${role}?`)) {
      run(() => changeRole(u.id, role));
    }
  }

  function onToggle(u) {
    const word = u.enabled ? "disable" : "enable";
    if (window.confirm(`Do you want to ${word} ${u.email}?`)) {
      run(() => setUserEnabled(u.id, !u.enabled));
    }
  }

  return (
    <AppShell>
      <div className="mb-6 flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-bold text-slate-900">Users</h1>
        <input
          value={q}
          onChange={(e) => {
            setPage(0);
            setQ(e.target.value);
          }}
          placeholder="Search name or email"
          className="w-full rounded-xl border border-slate-300 px-4 py-2 text-sm sm:w-72"
        />
      </div>

      {error && <p className="mb-4 text-red-600">{error}</p>}

      <div className="overflow-x-auto rounded-2xl border border-slate-200 bg-white">
        <table className="w-full text-left text-sm">
          <thead className="bg-slate-50 text-slate-500">
            <tr>
              <th className="px-4 py-3">Name</th>
              <th className="px-4 py-3">Email</th>
              <th className="px-4 py-3">Role</th>
              <th className="px-4 py-3">Status</th>
              <th className="px-4 py-3"></th>
            </tr>
          </thead>
          <tbody>
            {data?.items.map((u) => {
              const isMe = u.email === me?.email;
              return (
                <tr key={u.id} className="border-t border-slate-100">
                  <td className="px-4 py-3 font-medium">{u.fullName}</td>
                  <td className="px-4 py-3">{u.email}</td>
                  <td className="px-4 py-3">
                    <select
                      value={u.role}
                      disabled={isMe}
                      onChange={(e) => onRole(u, e.target.value)}
                      className="rounded-lg border border-slate-300 px-2 py-1 disabled:opacity-50"
                    >
                      {ROLES.map((r) => (
                        <option key={r}>{r}</option>
                      ))}
                    </select>
                  </td>
                  <td className="px-4 py-3">
                    <span
                      className={`rounded-full px-2 py-1 text-xs font-medium ${
                        u.enabled
                          ? "bg-green-100 text-green-700"
                          : "bg-red-100 text-red-700"
                      }`}
                    >
                      {u.enabled ? "Active" : "Disabled"}
                    </span>
                  </td>
                  <td className="px-4 py-3 text-right">
                    <button
                      disabled={isMe}
                      onClick={() => onToggle(u)}
                      className="rounded-lg border border-slate-300 px-3 py-1 text-xs hover:bg-slate-50 disabled:opacity-40"
                    >
                      {u.enabled ? "Disable" : "Enable"}
                    </button>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>

      {data && (
        <div className="mt-4 flex items-center justify-between text-sm text-slate-600">
          <span>
            Page {data.page + 1} of {Math.max(data.totalPages, 1)} ({data.totalItems} users)
          </span>
          <div className="flex gap-2">
            <button
              disabled={page === 0}
              onClick={() => setPage(page - 1)}
              className="rounded-lg border border-slate-300 px-3 py-1 disabled:opacity-40"
            >
              Previous
            </button>
            <button
              disabled={page + 1 >= data.totalPages}
              onClick={() => setPage(page + 1)}
              className="rounded-lg border border-slate-300 px-3 py-1 disabled:opacity-40"
            >
              Next
            </button>
          </div>
        </div>
      )}
    </AppShell>
  );
}