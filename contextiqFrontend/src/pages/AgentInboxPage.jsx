import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getAgentTickets, getTicketCounts } from "../api/agentApi";
import AppShell from "../components/AppShell";
import StatusBadge from "../components/StatusBadge";
import PriorityBadge from "../components/PriorityBadge";

const selectCls =
  "rounded-xl border border-slate-300 bg-white px-3 py-2 text-sm outline-none focus:border-brand";

const cards = [
  { key: "", label: "All tickets", count: "ALL", color: "text-ink" },
  { key: "OPEN", label: "Open", count: "OPEN", color: "text-blue-600" },
  { key: "IN_PROGRESS", label: "In progress", count: "IN_PROGRESS", color: "text-amber-600" },
  { key: "RESOLVED", label: "Resolved", count: "RESOLVED", color: "text-emerald-600" },
  { key: "CLOSED", label: "Closed", count: "CLOSED", color: "text-slate-500" },
];

export default function AgentInboxPage() {
  const [data, setData] = useState({ items: [], totalPages: 0 });
  const [counts, setCounts] = useState({});
  const [page, setPage] = useState(0);
  const [status, setStatus] = useState("");
  const [priority, setPriority] = useState("");
  const [assigned, setAssigned] = useState("");
  const [q, setQ] = useState("");
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    getTicketCounts()
      .then(setCounts)
      .catch(() => {});
  }, []);

  useEffect(() => {
    setLoading(true);
    const params = { page, size: 10 };
    if (status) params.status = status;
    if (priority) params.priority = priority;
    if (assigned) params.assigned = assigned;
    if (search) params.q = search;
    getAgentTickets(params)
      .then((d) => {
        setData(d);
        setError("");
      })
      .catch(() => setError("Could not load tickets."))
      .finally(() => setLoading(false));
  }, [page, status, priority, assigned, search]);

  function change(setter) {
    return (e) => {
      setter(e.target.value);
      setPage(0);
    };
  }

  function pickStatus(value) {
    setStatus(value);
    setPage(0);
  }

  function handleSearch(e) {
    e.preventDefault();
    setSearch(q.trim());
    setPage(0);
  }

  const tickets = data.items || [];

  return (
    <AppShell>
      <h1 className="font-[Bricolage_Grotesque] text-3xl font-bold text-ink">
        Agent inbox
      </h1>
      <p className="mt-1 text-sm text-slate-500">
        All customer tickets, newest first.
      </p>

      <div className="mt-6 grid grid-cols-2 gap-4 md:grid-cols-5">
        {cards.map((c) => (
          <button
            key={c.label}
            onClick={() => pickStatus(c.key)}
            className={`rounded-2xl border bg-white p-4 text-left shadow-sm transition hover:shadow-md ${
              status === c.key ? "border-brand ring-2 ring-brand/20" : "border-slate-200"
            }`}
          >
            <p className="text-xs text-slate-500">{c.label}</p>
            <p className={`mt-1 font-[Bricolage_Grotesque] text-3xl font-bold ${c.color}`}>
              {counts[c.count] ?? 0}
            </p>
          </button>
        ))}
      </div>

      <div className="mt-6 flex flex-wrap items-center gap-3">
        <form onSubmit={handleSearch} className="flex gap-2">
          <input
            className="w-64 rounded-xl border border-slate-300 px-4 py-2 text-sm outline-none focus:border-brand"
            placeholder="Search subject..."
            value={q}
            onChange={(e) => setQ(e.target.value)}
          />
          <button className="rounded-xl bg-brand px-4 py-2 text-sm font-medium text-white hover:bg-brand-dark">
            Search
          </button>
        </form>

        <select className={selectCls} value={status} onChange={change(setStatus)}>
          <option value="">All status</option>
          <option value="OPEN">Open</option>
          <option value="IN_PROGRESS">In progress</option>
          <option value="RESOLVED">Resolved</option>
          <option value="CLOSED">Closed</option>
        </select>

        <select className={selectCls} value={priority} onChange={change(setPriority)}>
          <option value="">All priority</option>
          <option value="LOW">Low</option>
          <option value="MEDIUM">Medium</option>
          <option value="HIGH">High</option>
          <option value="URGENT">Urgent</option>
        </select>

        <select className={selectCls} value={assigned} onChange={change(setAssigned)}>
          <option value="">Anyone</option>
          <option value="ME">Assigned to me</option>
          <option value="UNASSIGNED">Unassigned</option>
        </select>
      </div>

      {error && (
        <p className="mt-4 rounded-xl bg-red-50 px-4 py-3 text-sm text-red-700">{error}</p>
      )}

      <p className="mt-6 text-sm text-slate-600">
        <span className="font-semibold text-ink">
          {cards.find((c) => c.key === status)?.label || "All tickets"}:
        </span>{" "}
        {data.totalItems ?? 0} {data.totalItems === 1 ? "ticket" : "tickets"}
      </p>

      <div className="mt-2 overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">
        {loading && <p className="p-6 text-slate-500">Loading...</p>}
        {!loading && tickets.length === 0 && (
          <p className="p-10 text-center text-slate-500">No tickets found.</p>
        )}
        <ul className="divide-y divide-slate-100">
          {tickets.map((t) => {
            const agent = t.assignedAgentEmail || t.assignedAgent?.email;
            const customer = t.customerEmail || t.customer?.email;
            return (
              <li key={t.id}>
                <Link
                  to={`/agent/tickets/${t.id}`}
                  className="flex items-center justify-between gap-4 px-5 py-4 transition hover:bg-slate-50"
                >
                  <div className="min-w-0">
                    <p className="flex items-center gap-2 font-medium text-ink">
                      {t.urgent && (
                        <span className="shrink-0 rounded-full bg-red-100 px-2 py-0.5 text-xs font-semibold text-red-700">
                          🚩 Urgent
                        </span>
                      )}
                      <span className="truncate">{t.subject}</span>
                    </p>
                    {t.summary && (
                      <p className="mt-0.5 truncate text-sm text-slate-600">{t.summary}</p>
                    )}
                    <p className="mt-0.5 text-xs text-slate-500">
                      #{t.id}
                      {customer && ` · ${customer}`}
                      {` · ${agent ? "Agent: " + agent : "Unassigned"}`}
                    </p>
                  </div>
                  <div className="flex shrink-0 items-center gap-2">
                    <PriorityBadge priority={t.priority} />
                    <StatusBadge status={t.status} />
                  </div>
                </Link>
              </li>
            );
          })}
        </ul>
      </div>

      <div className="mt-4 flex items-center justify-between text-sm">
        <button
          disabled={page === 0}
          onClick={() => setPage(page - 1)}
          className="rounded-lg border border-slate-300 bg-white px-4 py-2 disabled:opacity-40"
        >
          ← Previous
        </button>
        <span className="text-slate-500">
          Page {page + 1} of {Math.max(data.totalPages || 1, 1)}
        </span>
        <button
          disabled={page + 1 >= (data.totalPages || 1)}
          onClick={() => setPage(page + 1)}
          className="rounded-lg border border-slate-300 bg-white px-4 py-2 disabled:opacity-40"
        >
          Next →
        </button>
      </div>
    </AppShell>
  );
}