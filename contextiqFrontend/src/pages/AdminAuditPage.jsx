import { useEffect, useState } from "react";
import AppShell from "../components/AppShell";
import { getAuditLogs } from "../api/adminApi";

const ACTIONS = [
  "LOGIN",
  "LOGIN_FAILED",
  "ROLE_CHANGED",
  "USER_ENABLED",
  "USER_DISABLED",
  "TICKET_ASSIGNED",
  "TICKET_STATUS_CHANGED",
  "KNOWLEDGE_UPLOADED",
  "KNOWLEDGE_DELETED",
];

export default function AdminAuditPage() {
  const [data, setData] = useState(null);
  const [action, setAction] = useState("");
  const [page, setPage] = useState(0);
  const [error, setError] = useState("");

  useEffect(() => {
    getAuditLogs({ action, page, size: 15 })
      .then((d) => {
        setData(d);
        setError("");
      })
      .catch(() => setError("Could not load audit logs."));
  }, [action, page]);

  return (
    <AppShell>
      <div className="mb-6 flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-bold text-slate-900">Audit log</h1>
        <select
          value={action}
          onChange={(e) => {
            setPage(0);
            setAction(e.target.value);
          }}
          className="rounded-xl border border-slate-300 px-3 py-2 text-sm"
        >
          <option value="">All actions</option>
          {ACTIONS.map((a) => (
            <option key={a}>{a}</option>
          ))}
        </select>
      </div>

      {error && <p className="mb-4 text-red-600">{error}</p>}

      <div className="overflow-x-auto rounded-2xl border border-slate-200 bg-white">
        <table className="w-full text-left text-sm">
          <thead className="bg-slate-50 text-slate-500">
            <tr>
              <th className="px-4 py-3">Time</th>
              <th className="px-4 py-3">Who</th>
              <th className="px-4 py-3">Action</th>
              <th className="px-4 py-3">Target</th>
              <th className="px-4 py-3">Details</th>
            </tr>
          </thead>
          <tbody>
            {data?.items.map((l) => (
              <tr key={l.id} className="border-t border-slate-100">
                <td className="whitespace-nowrap px-4 py-3">
                  {new Date(l.createdAt).toLocaleString()}
                </td>
                <td className="px-4 py-3">{l.actorEmail || "-"}</td>
                <td className="px-4 py-3 font-medium">{l.action}</td>
                <td className="px-4 py-3">
                  {l.targetType ? `${l.targetType} ${l.targetId ?? ""}` : "-"}
                </td>
                <td className="px-4 py-3 text-slate-600">{l.details || "-"}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {data && (
        <div className="mt-4 flex items-center justify-between text-sm text-slate-600">
          <span>
            Page {data.page + 1} of {Math.max(data.totalPages, 1)} ({data.totalItems} events)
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