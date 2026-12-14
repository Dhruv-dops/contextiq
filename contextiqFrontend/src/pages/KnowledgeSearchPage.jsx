import { useState } from "react";
import { searchKnowledge } from "../api/aiApi";
import AppShell from "../components/AppShell";

export default function KnowledgeSearchPage() {
  const [query, setQuery] = useState("");
  const [results, setResults] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  async function handleSearch(e) {
    e.preventDefault();
    if (!query.trim()) return;
    setError("");
    setLoading(true);
    try {
      setResults(await searchKnowledge(query.trim(), 5));
    } catch {
      setError("Search failed. Please try again.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <AppShell>
      <h1 className="font-[Bricolage_Grotesque] text-3xl font-bold text-ink">
        Knowledge search
      </h1>
      <p className="mt-1 text-sm text-slate-500">
        Test what the AI finds in your policy documents. A higher score means a better match.
      </p>

      <form
        onSubmit={handleSearch}
        className="mt-6 flex gap-3 rounded-2xl border border-slate-200 bg-white p-4 shadow-sm"
      >
        <input
          className="min-w-0 flex-1 rounded-xl border border-slate-300 px-4 py-2 text-sm outline-none focus:border-brand"
          placeholder="For example: How long does a refund take?"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          maxLength={500}
        />
        <button
          disabled={loading}
          className="rounded-xl bg-brand px-5 py-2 text-sm font-medium text-white hover:bg-brand-dark disabled:opacity-60"
        >
          {loading ? "Searching..." : "Search"}
        </button>
      </form>

      {error && (
        <p className="mt-4 rounded-xl bg-red-50 px-4 py-3 text-sm text-red-700">{error}</p>
      )}

      {results && results.length === 0 && (
        <p className="mt-6 text-slate-500">No results.</p>
      )}

      {results && results.length > 0 && (
        <ul className="mt-6 space-y-4">
          {results.map((r) => (
            <li
              key={r.id}
              className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm"
            >
              <div className="mb-2 flex items-center justify-between gap-3">
                <p className="font-medium text-ink">
                  {r.documentTitle ?? r.title ?? `Document ${r.documentId}`} · chunk{" "}
                  {r.chunkIndex + 1}
                </p>
                <span className="rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-semibold text-slate-700">
                  score {Number(r.score).toFixed(2)}
                </span>
              </div>
              <p className="whitespace-pre-wrap text-sm leading-relaxed text-slate-700">
                {r.content}
              </p>
            </li>
          ))}
        </ul>
      )}
    </AppShell>
  );
}