import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { getTicket, getReplies, addReply } from "../api/ticketApi";
import StatusBadge from "../components/StatusBadge";
import AppShell from "../components/AppShell";

export default function TicketDetailPage() {
  const { id } = useParams();
  const [ticket, setTicket] = useState(null);
  const [replies, setReplies] = useState([]);
  const [body, setBody] = useState("");
  const [error, setError] = useState("");

  async function load() {
    try {
      setTicket(await getTicket(id));
      setReplies(await getReplies(id));
    } catch {
      setError("Ticket not found.");
    }
  }

  useEffect(() => {
    load();
  }, [id]);

  async function handleSend(e) {
    e.preventDefault();
    setError("");
    try {
      await addReply(id, body);
      setBody("");
      setReplies(await getReplies(id));
    } catch {
      setError("Could not send reply.");
    }
  }

  if (!ticket) {
    return (
      <AppShell>
        <Link to="/tickets" className="text-sm text-brand-dark hover:underline">
          ← Back to tickets
        </Link>
        <p className="mt-4 text-slate-600">{error || "Loading..."}</p>
      </AppShell>
    );
  }

  return (
    <AppShell>
      <Link to="/tickets" className="text-sm text-brand-dark hover:underline">
        ← Back to tickets
      </Link>

      <div className="mt-4 grid gap-6 lg:grid-cols-3">
        {/* LEFT: problem + conversation */}
        <div className="space-y-6 lg:col-span-2">
          <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
            <h1 className="font-[Bricolage_Grotesque] text-2xl font-bold text-ink">
              {ticket.subject}
            </h1>
            <p className="mt-3 whitespace-pre-wrap leading-relaxed text-slate-700">
              {ticket.description}
            </p>
          </div>

          <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
            <h2 className="mb-4 font-[Bricolage_Grotesque] text-lg font-semibold text-ink">
              Conversation
            </h2>

            <ul className="space-y-4">
              {replies.length === 0 && (
                <li className="rounded-xl border border-dashed border-slate-300 p-8 text-center text-sm text-slate-500">
                  No replies yet. Our team will answer soon.
                </li>
              )}
              {replies.map((r) => {
                const mine = r.authorRole === "CUSTOMER";
                return (
                  <li key={r.id} className={`flex gap-3 ${mine ? "flex-row-reverse" : ""}`}>
                    <span
                      className={`grid h-9 w-9 shrink-0 place-items-center rounded-full text-xs font-bold ${
                        mine ? "bg-slate-200 text-slate-700" : "bg-ink text-white"
                      }`}
                    >
                      {mine ? "You" : "SP"}
                    </span>
                    <div className={`max-w-[80%] ${mine ? "text-right" : ""}`}>
                      <p className="mb-1 text-xs text-slate-500">
                        {mine ? "You" : "Support"} · {new Date(r.createdAt).toLocaleString()}
                      </p>
                      <div
                        className={`whitespace-pre-wrap rounded-2xl px-4 py-3 text-left text-sm leading-relaxed ${
                          mine
                            ? "rounded-tr-sm bg-brand text-white"
                            : "rounded-tl-sm bg-slate-100 text-ink"
                        }`}
                      >
                        {r.body}
                      </div>
                    </div>
                  </li>
                );
              })}
            </ul>

            {error && (
              <p className="mt-4 rounded-xl bg-red-50 px-4 py-3 text-sm text-red-700">
                {error}
              </p>
            )}

            {ticket.status === "CLOSED" ? (
              <p className="mt-5 rounded-xl bg-slate-100 px-4 py-3 text-sm text-slate-600">
                This ticket is closed. No new replies allowed.
              </p>
            ) : (
              <form onSubmit={handleSend} className="mt-5 border-t border-slate-100 pt-5">
                <textarea
                  className="w-full resize-none rounded-xl border border-slate-300 px-4 py-2.5 text-sm outline-none focus:border-brand focus:ring-2 focus:ring-brand/20"
                  rows={3}
                  placeholder="Write a reply..."
                  value={body}
                  onChange={(e) => setBody(e.target.value)}
                  required
                />
                <div className="mt-3 flex justify-end">
                  <button className="rounded-xl bg-brand px-5 py-2 text-sm font-medium text-white transition hover:bg-brand-dark">
                    Send reply
                  </button>
                </div>
              </form>
            )}
          </div>
        </div>

        {/* RIGHT: ticket info */}
        <aside className="h-fit rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
          <h2 className="mb-4 font-[Bricolage_Grotesque] text-lg font-semibold text-ink">
            Ticket details
          </h2>
          <dl className="space-y-4 text-sm">
            <div className="flex items-center justify-between">
              <dt className="text-slate-500">Status</dt>
              <dd><StatusBadge status={ticket.status} /></dd>
            </div>
            <div className="flex items-center justify-between">
              <dt className="text-slate-500">Ticket ID</dt>
              <dd className="font-medium text-ink">#{ticket.id}</dd>
            </div>
            {ticket.priority && (
              <div className="flex items-center justify-between">
                <dt className="text-slate-500">Priority</dt>
                <dd className="font-medium text-ink">{ticket.priority}</dd>
              </div>
            )}
            {ticket.createdAt && (
              <div className="flex items-center justify-between">
                <dt className="text-slate-500">Created</dt>
                <dd className="font-medium text-ink">
                  {new Date(ticket.createdAt).toLocaleDateString()}
                </dd>
              </div>
            )}
            <div className="flex items-center justify-between">
              <dt className="text-slate-500">Replies</dt>
              <dd className="font-medium text-ink">{replies.length}</dd>
            </div>
          </dl>
        </aside>
      </div>
    </AppShell>
  );
}