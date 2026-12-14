import { useEffect, useRef, useState } from "react";
import { askAssistant, streamUrl } from "../api/aiApi";

const card = "rounded-2xl border border-slate-200 bg-white p-6 shadow-sm";
const btn =
  "rounded-xl bg-brand px-4 py-2 text-sm font-medium text-white hover:bg-brand-dark disabled:opacity-60";
const btnLight =
  "rounded-xl border border-slate-300 bg-white px-4 py-2 text-sm hover:bg-slate-50 disabled:opacity-60";

const confCls = {
  HIGH: "bg-emerald-100 text-emerald-700",
  MEDIUM: "bg-amber-100 text-amber-700",
  NONE: "bg-slate-100 text-slate-700",
};

export default function AiPanel({ ticketId, onUseText }) {
  // ----- suggest reply (streaming) -----
  const [streaming, setStreaming] = useState(false);
  const [draft, setDraft] = useState("");
  const [meta, setMeta] = useState(null);
  const [note, setNote] = useState("");
  const [suggestError, setSuggestError] = useState("");
  const sourceRef = useRef(null);

  // ----- ask AI -----
  const [question, setQuestion] = useState("");
  const [asking, setAsking] = useState(false);
  const [answer, setAnswer] = useState(null);
  const [askError, setAskError] = useState("");

  // close the stream when the page changes
  useEffect(() => {
    return () => sourceRef.current?.close();
  }, []);

  // clear everything when the ticket changes
  useEffect(() => {
    sourceRef.current?.close();
    setDraft("");
    setMeta(null);
    setNote("");
    setSuggestError("");
    setStreaming(false);
    setAnswer(null);
  }, [ticketId]);

  function handleSuggest() {
    sourceRef.current?.close();
    setDraft("");
    setMeta(null);
    setNote("");
    setSuggestError("");
    setStreaming(true);

    const es = new EventSource(streamUrl(ticketId), { withCredentials: true });
    sourceRef.current = es;
    let finished = false;

    function finish() {
      finished = true;
      es.close();
      setStreaming(false);
    }

    es.addEventListener("meta", (e) => setMeta(JSON.parse(e.data)));
    es.addEventListener("token", (e) => {
      const t = JSON.parse(e.data).text;
      setDraft((d) => d + t);
    });
    es.addEventListener("done", (e) => {
      setNote(JSON.parse(e.data).note);
      finish();
    });
    es.addEventListener("no_answer", (e) => {
      setNote(JSON.parse(e.data).note);
      finish();
    });
    // "error" is both our server event and the browser's own event
    es.addEventListener("error", (e) => {
      if (finished) return;
      if (e.data) {
        setSuggestError(JSON.parse(e.data).message || "AI error.");
      } else {
        setSuggestError("Connection lost. Please try again.");
      }
      finish();
    });
  }

  async function handleAsk(e) {
    e.preventDefault();
    if (!question.trim()) return;
    setAskError("");
    setAnswer(null);
    setAsking(true);
    try {
      setAnswer(await askAssistant(question.trim(), Number(ticketId)));
    } catch (err) {
      setAskError(
        err.response?.status === 502
          ? "The AI is busy. Please try again."
          : "Could not ask the AI."
      );
    } finally {
      setAsking(false);
    }
  }

  const citations = meta?.citations || [];

  return (
    <div className="space-y-6">
      {/* SUGGEST REPLY */}
      <div className={card}>
        <h2 className="mb-3 font-[Bricolage_Grotesque] text-lg font-semibold text-ink">
          AI reply suggestion
        </h2>
        <button onClick={handleSuggest} disabled={streaming} className={`${btn} w-full`}>
          {streaming ? "Writing..." : "✨ Suggest reply"}
        </button>

        {suggestError && (
          <p className="mt-3 rounded-xl bg-red-50 px-3 py-2 text-sm text-red-700">
            {suggestError}
          </p>
        )}

        {meta && (
          <div className="mt-4 space-y-3 text-sm">
            <div className="flex items-center justify-between">
              <span className="text-slate-500">Confidence</span>
              <span
                className={`rounded-full px-2.5 py-0.5 text-xs font-semibold ${
                  confCls[meta.confidence] || confCls.NONE
                }`}
              >
                {meta.confidence} · {Number(meta.topScore).toFixed(2)}
              </span>
            </div>

            {draft && (
              <div className="whitespace-pre-wrap rounded-xl bg-slate-50 p-3 leading-relaxed text-slate-700">
                {draft}
              </div>
            )}

            {note && (
              <p className="rounded-xl bg-slate-100 px-3 py-2 text-xs text-slate-600">{note}</p>
            )}

            {draft && !streaming && (
              <button onClick={() => onUseText(draft)} className={`${btnLight} w-full`}>
                Use this draft in the reply box
              </button>
            )}

            {citations.length > 0 && (
              <div className="border-t border-slate-100 pt-3">
                <p className="mb-2 text-xs font-semibold text-slate-500">Sources</p>
                <ul className="space-y-2">
                  {citations.map((c, i) => (
                    <li key={i} className="rounded-xl bg-slate-50 p-2 text-xs text-slate-600">
                      <p className="font-medium text-ink">
                        {c.documentTitle} · chunk {c.chunkIndex + 1} · {Number(c.score).toFixed(2)}
                      </p>
                      <p className="mt-1 line-clamp-3">{c.content}</p>
                    </li>
                  ))}
                </ul>
              </div>
            )}
          </div>
        )}
      </div>

      {/* ASK AI */}
      <div className={card}>
        <h2 className="mb-3 font-[Bricolage_Grotesque] text-lg font-semibold text-ink">
          Ask AI
        </h2>
        <form onSubmit={handleAsk}>
          <textarea
            className="w-full resize-none rounded-xl border border-slate-300 px-3 py-2 text-sm outline-none focus:border-brand"
            rows={3}
            maxLength={1000}
            placeholder="For example: Show the other tickets of this customer"
            value={question}
            onChange={(e) => setQuestion(e.target.value)}
          />
          <button disabled={asking || !question.trim()} className={`${btn} mt-2 w-full`}>
            {asking ? "Thinking..." : "Ask"}
          </button>
        </form>

        {askError && (
          <p className="mt-3 rounded-xl bg-red-50 px-3 py-2 text-sm text-red-700">{askError}</p>
        )}

        {answer && (
          <div className="mt-4 text-sm">
            <div className="whitespace-pre-wrap rounded-xl bg-slate-50 p-3 leading-relaxed text-slate-700">
              {answer.answer}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}