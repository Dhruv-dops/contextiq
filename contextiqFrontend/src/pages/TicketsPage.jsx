import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getMyTickets, createTicket } from "../api/ticketApi";
import StatusBadge from "../components/StatusBadge";
import AppShell from "../components/AppShell";

export default function TicketsPage() {
  const [tickets, setTickets] = useState([]);
  const [subject, setSubject] = useState("");
  const [description, setDescription] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);

  async function load() {
    try {
      const data = await getMyTickets();
      setTickets(Array.isArray(data) ? data : data.content);
    } catch {
      setError("Could not load tickets.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    try {
      await createTicket({ subject, description });
      setSubject("");
      setDescription("");
      setShowForm(false);
      load();
    } catch {
      setError("Could not create ticket. Check the fields.");
    }
  }

  const total = tickets.length;
  const open = tickets.filter((t) => t.status === "OPEN" || t.status === "IN_PROGRESS").length;
  const resolved = tickets.filter((t) => t.status === "RESOLVED" || t.status === "CLOSED").length;

  return (
    <AppShell>
      <div className="mb-6 flex items-end justify-between">
        <div>
          <h1 className="font-[Bricolage_Grotesque] text-3xl font-bold text-ink">
            My tickets
          </h1>
          <p className="mt-1 text-sm text-slate-500">
            Track your support requests in one place.
          </p>
        </div>
        <button
          onClick={() => setShowForm(!showForm)}
          className="rounded-xl bg-brand px-4 py-2.5 text-sm font-medium text-white shadow-sm transition hover:bg-brand-dark"
        >
          {showForm ? "Cancel" : "+ New ticket"}
        </button>
      </div>

      <div className="mb-8 grid grid-cols-3 gap-4">
        {[
          ["Total", total],
          ["Active", open],
          ["Done", resolved],
        ].map(([label, value]) => (
          <div key={label} className="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm">
            <p className="text-xs uppercase tracking-wide text-slate-500">{label}</p>
            <p className="mt-1 font-[Bricolage_Grotesque] text-3xl font-bold text-ink">
              {value}
            </p>
          </div>
        ))}
      </div>

      {showForm && (
        <form
          onSubmit={handleSubmit}
          className="mb-8 space-y-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"
        >
          <h2 className="font-[Bricolage_Grotesque] text-lg font-semibold text-ink">
            Create a new ticket
          </h2>
          <input
            className="w-full rounded-xl border border-slate-300 px-4 py-2.5 outline-none focus:border-brand focus:ring-2 focus:ring-brand/20"
            placeholder="Subject"
            value={subject}
            onChange={(e) => setSubject(e.target.value)}
            required
          />
          <textarea
            className="w-full rounded-xl border border-slate-300 px-4 py-2.5 outline-none focus:border-brand focus:ring-2 focus:ring-brand/20"
            rows={4}
            placeholder="Describe your problem"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            required
          />
          <button className="rounded-xl bg-brand px-5 py-2.5 text-sm font-medium text-white transition hover:bg-brand-dark">
            Submit ticket
          </button>
        </form>
      )}

      {error && (
        <p className="mb-4 rounded-xl bg-red-50 px-4 py-3 text-sm text-red-700">{error}</p>
      )}
      {loading && <p className="text-slate-500">Loading...</p>}

      {!loading && tickets.length === 0 && (
        <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-12 text-center">
          <p className="font-medium text-ink">No tickets yet</p>
          <p className="mt-1 text-sm text-slate-500">
            Click "New ticket" to ask for help.
          </p>
        </div>
      )}

      <ul className="space-y-3">
        {tickets.map((t) => (
          <li key={t.id}>
            <Link
              to={`/tickets/${t.id}`}
              className="group flex items-center justify-between gap-4 rounded-2xl border border-slate-200 bg-white p-5 shadow-sm transition hover:-translate-y-0.5 hover:border-brand/40 hover:shadow-md"
            >
              <div className="min-w-0">
                <p className="truncate font-medium text-ink group-hover:text-brand-dark">
                  {t.subject}
                </p>
                <p className="mt-0.5 text-xs text-slate-500">
                  #{t.id}
                  {t.createdAt && ` · ${new Date(t.createdAt).toLocaleDateString()}`}
                </p>
              </div>
              <StatusBadge status={t.status} />
            </Link>
          </li>
        ))}
      </ul>
    </AppShell>
  );
}