import { useEffect, useState } from "react";
import AppShell from "../components/AppShell";
import { getDashboard } from "../api/adminApi";

function Stat({ label, value }) {
  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-5">
      <p className="text-sm text-slate-500">{label}</p>
      <p className="mt-1 text-3xl font-bold text-slate-900">{value}</p>
    </div>
  );
}

function Bars({ title, data }) {
  const entries = Object.entries(data || {}).filter(([k]) => k !== "ALL");
  const max = Math.max(1, ...entries.map(([, v]) => v));
  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-5">
      <h2 className="mb-4 font-semibold text-slate-900">{title}</h2>
      <div className="space-y-3">
        {entries.map(([name, value]) => (
          <div key={name}>
            <div className="mb-1 flex justify-between text-sm text-slate-600">
              <span>{name}</span>
              <span className="font-medium">{value}</span>
            </div>
            <div className="h-2 rounded-full bg-slate-100">
              <div
                className="h-2 rounded-full bg-brand"
                style={{ width: `${(value / max) * 100}%` }}
              />
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

export default function AdminDashboardPage() {
  const [stats, setStats] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    getDashboard()
      .then(setStats)
      .catch(() => setError("Could not load the dashboard."));
  }, []);

  return (
    <AppShell>
      <h1 className="mb-6 text-2xl font-bold text-slate-900">Dashboard</h1>

      {error && <p className="text-red-600">{error}</p>}
      {!stats && !error && <p className="text-slate-500">Loading...</p>}

      {stats && (
        <div className="space-y-6">
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            <Stat label="All tickets" value={stats.ticketsByStatus.ALL} />
            <Stat label="Urgent tickets" value={stats.urgentTickets} />
            <Stat label="Open and unassigned" value={stats.unassignedOpenTickets} />
            <Stat label="Analyzed by AI" value={stats.aiAnalyzedTickets} />
          </div>

          <div className="grid gap-6 lg:grid-cols-2">
            <Bars title="Tickets by status" data={stats.ticketsByStatus} />
            <Bars title="Users by role" data={stats.usersByRole} />
          </div>

          <p className="text-sm text-slate-500">
            Audit events in the last 24 hours: {stats.auditEventsLast24h}. Updated{" "}
            {new Date(stats.generatedAt).toLocaleTimeString()} (cached for 30 seconds).
          </p>
        </div>
      )}
    </AppShell>
  );
}