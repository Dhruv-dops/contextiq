import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import {
  getAgentTicket,
  getAgentReplies,
  addAgentReply,
  assignToMe,
  updateStatus,
  analyzeTicket,
} from "../api/agentApi";
import AppShell from "../components/AppShell";
import StatusBadge from "../components/StatusBadge";
import PriorityBadge from "../components/PriorityBadge";
import AiAnalysisCard from "../components/AiAnalysisCard";
import AiPanel from "../components/AiPanel";

export default function AgentTicketPage() {
  const { id } = useParams();
  const [ticket, setTicket] = useState(null);
  const [replies, setReplies] = useState([]);
  const [body, setBody] = useState("");
  const [error, setError] = useState("");
  const [analyzing, setAnalyzing] = useState(false);
  const [aiError, setAiError] = useState("");

  async function load() {
    try {
      setTicket(await getAgentTicket(id));
      setReplies(await getAgentReplies(id));
    } catch {
      setError("Ticket not found.");
    }
  }

  useEffect(() => {
    load();
  }, [id]);

  async function handleAnalyze() {
    setAiError("");
    setAnalyzing(true);
    try {
      await analyzeTicket(id);
      await load();
    } catch {
      setAiError("AI is busy right now. Please try again.");
    } finally {
      setAnalyzing(false);
    }
  }

  async function handleAssign() {
    setError("");
    try {
      await assignToMe(id);
      load();
    } catch (e) {
      setError(
        e.response?.status === 409
          ? "Another agent already has this ticket."
          : "Could not assign ticket."
      );
    }
  }

  async function handleStatus(e) {
    setError("");
    try {
      await updateStatus(id, e.target.value);
      load();
    } catch (err) {
      setError(
        err.response?.status === 403
          ? "Only the assigned agent can change the status."
          : "Could not change status."
      );
    }
  }

  async function handleSend(e) {
    e.preventDefault();
    setError("");
    try {
      await addAgentReply(id, body);
      setBody("");
      setReplies(await getAgentReplies(id));
    } catch {
      setError("Could not send reply.");
    }
  }

  if (!ticket) {
    return (
      <AppShell>
        <Link to="/agent/tickets" className="text-sm text-brand-dark hover:underline">
          ← Back to inbox
        </Link>
        <p className="mt-4 text-slate-600">{error || "Loading..."}</p>
      </AppShell>
    );
  }

  const agent = ticket.assignedAgentEmail || ticket.assignedAgent?.email;
  const customer = ticket.customerEmail || ticket.customer?.email;

  return (
    <AppShell>
      <Link to="/agent/tickets" className="text-sm text-brand-dark hover:underline">
        ← Back to inbox
      </Link>

      <div className="mt-4 grid gap-6 lg:grid-cols-3">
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
                  No replies yet.
                </li>
              )}
              {replies.map((r) => {
                const isCustomer = r.authorRole === "CUSTOMER";
                return (
                  <li key={r.id} className={`flex gap-3 ${isCustomer ? "" : "flex-row-reverse"}`}>
                    <span
                      className={`grid h-9 w-9 shrink-0 place-items-center rounded-full text-xs font-bold ${
                        isCustomer ? "bg-slate-200 text-slate-700" : "bg-ink text-white"
                      }`}
                    >
                      {isCustomer ? "C" : "A"}
                    </span>
                    <div className={`max-w-[80%] ${isCustomer ? "" : "text-right"}`}>
                      <p className="mb-1 text-xs text-slate-500">
                        {r.authorEmail} · {new Date(r.createdAt).toLocaleString()}
                      </p>
                      <div
                        className={`whitespace-pre-wrap rounded-2xl px-4 py-3 text-left text-sm leading-relaxed ${
                          isCustomer
                            ? "rounded-tl-sm bg-slate-100 text-ink"
                            : "rounded-tr-sm bg-brand text-white"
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
                  rows={5}
                  placeholder="Write a reply to the customer..."
                  value={body}
                  onChange={(e) => setBody(e.target.value)}
                  required
                />
                <div className="mt-3 flex justify-end">
                  <button className="rounded-xl bg-brand px-5 py-2 text-sm font-medium text-white hover:bg-brand-dark">
                    Send reply
                  </button>
                </div>
              </form>
            )}
          </div>
        </div>

        <div className="h-fit space-y-6">
          <AiAnalysisCard
            ticket={ticket}
            onAnalyze={handleAnalyze}
            analyzing={analyzing}
            error={aiError}
          />

          <AiPanel ticketId={id} onUseText={setBody} />

          <aside className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
            <h2 className="mb-4 font-[Bricolage_Grotesque] text-lg font-semibold text-ink">
              Ticket details
            </h2>
            <dl className="space-y-4 text-sm">
              <div className="flex items-center justify-between">
                <dt className="text-slate-500">Status</dt>
                <dd><StatusBadge status={ticket.status} /></dd>
              </div>
              <div className="flex items-center justify-between">
                <dt className="text-slate-500">Priority</dt>
                <dd><PriorityBadge priority={ticket.priority} /></dd>
              </div>
              <div className="flex items-center justify-between gap-3">
                <dt className="text-slate-500">Customer</dt>
                <dd className="truncate font-medium text-ink">{customer || "-"}</dd>
              </div>
              <div className="flex items-center justify-between gap-3">
                <dt className="text-slate-500">Assigned</dt>
                <dd className="truncate font-medium text-ink">{agent || "Nobody"}</dd>
              </div>
            </dl>

            <div className="mt-6 space-y-3 border-t border-slate-100 pt-5">
              {!agent && (
                <button
                  onClick={handleAssign}
                  className="w-full rounded-xl bg-brand py-2.5 text-sm font-medium text-white hover:bg-brand-dark"
                >
                  Assign to me
                </button>
              )}
              <label className="block text-xs text-slate-500">Change status</label>
              <select
                value={ticket.status}
                onChange={handleStatus}
                className="w-full rounded-xl border border-slate-300 bg-white px-3 py-2 text-sm outline-none focus:border-brand"
              >
                <option value="OPEN">Open</option>
                <option value="IN_PROGRESS">In progress</option>
                <option value="RESOLVED">Resolved</option>
                <option value="CLOSED">Closed</option>
              </select>
            </div>
          </aside>
        </div>
      </div>
    </AppShell>
  );
}