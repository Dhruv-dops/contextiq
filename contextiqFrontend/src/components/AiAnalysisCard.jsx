const sentimentCls = {
  ANGRY: "bg-red-100 text-red-700",
  NEGATIVE: "bg-orange-100 text-orange-700",
  NEUTRAL: "bg-slate-100 text-slate-700",
  POSITIVE: "bg-emerald-100 text-emerald-700",
};

export default function AiAnalysisCard({ ticket, onAnalyze, analyzing, error }) {
  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
      <h2 className="mb-4 font-[Bricolage_Grotesque] text-lg font-semibold text-ink">
        AI analysis
      </h2>

        {!ticket.aiAnalyzed ? (
        <div className="space-y-3">
          <p className="text-sm text-slate-500">
            This ticket has no AI analysis yet.
          </p>
          {error && (
            <p className="rounded-xl bg-red-50 px-3 py-2 text-sm text-red-700">{error}</p>
          )}
          <button
            onClick={onAnalyze}
            disabled={analyzing}
            className="w-full rounded-xl bg-brand py-2.5 text-sm font-medium text-white hover:bg-brand-dark disabled:opacity-60"
          >
            {analyzing ? "Analyzing... (up to 15 seconds)" : "✨ Analyze with AI"}
          </button>
        </div>
      ) : (

        <div className="space-y-4 text-sm">
          {ticket.urgent && (
            <p className="rounded-xl bg-red-50 px-3 py-2 font-medium text-red-700">
              🚩 Urgent: needs attention first
            </p>
          )}

          <p className="leading-relaxed text-slate-700">{ticket.summary}</p>

          <dl className="space-y-3">
            <div className="flex items-center justify-between">
              <dt className="text-slate-500">Sentiment</dt>
              <dd>
                <span
                  className={`rounded-full px-2.5 py-0.5 text-xs font-semibold ${
                    sentimentCls[ticket.sentiment] || sentimentCls.NEUTRAL
                  }`}
                >
                  {ticket.sentiment}
                </span>
              </dd>
            </div>
            <div className="flex items-center justify-between">
              <dt className="text-slate-500">Category</dt>
              <dd className="font-medium text-ink">{ticket.category}</dd>
            </div>
            <div className="flex items-center justify-between">
              <dt className="text-slate-500">Language</dt>
              <dd className="font-medium text-ink">{ticket.language}</dd>
            </div>
          </dl>

          {ticket.tags?.length > 0 && (
            <div className="flex flex-wrap gap-2 border-t border-slate-100 pt-4">
              {ticket.tags.map((tag) => (
                <span
                  key={tag}
                  className="rounded-full bg-slate-100 px-2.5 py-0.5 text-xs text-slate-600"
                >
                  #{tag}
                </span>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  );
}