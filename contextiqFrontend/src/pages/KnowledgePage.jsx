import { useEffect, useState } from "react";
import {
  getDocuments,
  uploadDocument,
  getChunks,
  deleteDocument,
} from "../api/knowledgeApi";
import AppShell from "../components/AppShell";
import ConfirmDialog from "../components/ConfirmDialog";

export default function KnowledgePage() {
  const [docs, setDocs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [title, setTitle] = useState("");
  const [file, setFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [openId, setOpenId] = useState(null);
  const [chunks, setChunks] = useState([]);
  const [toDelete, setToDelete] = useState(null);
  const [deleting, setDeleting] = useState(false);

  async function load() {
    try {
      setDocs(await getDocuments());
    } catch {
      setError("Could not load documents.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function handleUpload(e) {
    e.preventDefault();
    setError("");
    setSuccess("");
    if (!file) {
      setError("Please choose a file.");
      return;
    }
    setUploading(true);
    try {
      const doc = await uploadDocument(file, title.trim());
      setSuccess(`"${doc.title}" uploaded. ${doc.chunkCount} chunks created.`);
      setTitle("");
      setFile(null);
      e.target.reset();
      load();
    } catch (err) {
      const s = err.response?.status;
      if (s === 413) setError("File is too big. Maximum is 5 MB.");
      else if (s === 400)
        setError(
          err.response?.data?.message ||
            "Only PDF, TXT and MD files with readable text are allowed."
        );
      else setError("Upload failed. Please try again.");
    } finally {
      setUploading(false);
    }
  }

  async function handleToggle(id) {
    if (openId === id) {
      setOpenId(null);
      return;
    }
    try {
      setChunks(await getChunks(id));
      setOpenId(id);
    } catch {
      setError("Could not load chunks.");
    }
  }

  async function confirmDelete() {
    if (!toDelete) return;
    setError("");
    setSuccess("");
    setDeleting(true);
    try {
      await deleteDocument(toDelete.id);
      if (openId === toDelete.id) setOpenId(null);
      setSuccess(`"${toDelete.title}" deleted.`);
      setToDelete(null);
      load();
    } catch {
      setError("Could not delete the document.");
      setToDelete(null);
    } finally {
      setDeleting(false);
    }
  }

  return (
    <AppShell>
      <h1 className="font-[Bricolage_Grotesque] text-3xl font-bold text-ink">
        Knowledge base
      </h1>
      <p className="mt-1 text-sm text-slate-500">
        Upload company policy documents. The AI will use them to suggest replies.
      </p>

      <form
        onSubmit={handleUpload}
        className="mt-6 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"
      >
        <h2 className="mb-4 font-[Bricolage_Grotesque] text-lg font-semibold text-ink">
          Upload a document
        </h2>
        <div className="grid gap-4 md:grid-cols-2">
          <div>
            <label className="mb-1 block text-xs text-slate-500">
              Title (optional)
            </label>
            <input
              className="w-full rounded-xl border border-slate-300 px-4 py-2 text-sm outline-none focus:border-brand"
              placeholder="Refund Policy"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              maxLength={200}
            />
          </div>
          <div>
            <label className="mb-1 block text-xs text-slate-500">
              File (PDF, TXT or MD, max 5 MB)
            </label>
            <input
              type="file"
              accept=".pdf,.txt,.md"
              onChange={(e) => setFile(e.target.files[0] || null)}
              className="w-full rounded-xl border border-slate-300 bg-white px-3 py-1.5 text-sm file:mr-3 file:rounded-lg file:border-0 file:bg-slate-100 file:px-3 file:py-1.5 file:text-sm"
            />
          </div>
        </div>

        {error && (
          <p className="mt-4 rounded-xl bg-red-50 px-4 py-3 text-sm text-red-700">{error}</p>
        )}
        {success && (
          <p className="mt-4 rounded-xl bg-emerald-50 px-4 py-3 text-sm text-emerald-700">
            {success}
          </p>
        )}

        <div className="mt-4 flex justify-end">
          <button
            disabled={uploading}
            className="rounded-xl bg-brand px-5 py-2 text-sm font-medium text-white hover:bg-brand-dark disabled:opacity-60"
          >
            {uploading ? "Uploading..." : "Upload"}
          </button>
        </div>
      </form>

      <p className="mt-6 text-sm text-slate-600">
        <span className="font-semibold text-ink">Documents:</span> {docs.length}
      </p>

      <div className="mt-2 overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">
        {loading && <p className="p-6 text-slate-500">Loading...</p>}
        {!loading && docs.length === 0 && (
          <p className="p-10 text-center text-slate-500">
            No documents yet. Upload your first policy above.
          </p>
        )}
        <ul className="divide-y divide-slate-100">
          {docs.map((d) => (
            <li key={d.id} className="px-5 py-4">
              <div className="flex items-center justify-between gap-4">
                <div className="min-w-0">
                  <p className="truncate font-medium text-ink">{d.title}</p>
                  <p className="mt-0.5 text-xs text-slate-500">
                    {d.fileName} · {d.chunkCount} chunks · {d.charCount} characters ·{" "}
                    {d.uploadedByEmail} · {new Date(d.createdAt).toLocaleDateString()}
                  </p>
                </div>
                <div className="flex shrink-0 gap-2">
                  <button
                    onClick={() => handleToggle(d.id)}
                    className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-sm hover:bg-slate-50"
                  >
                    {openId === d.id ? "Hide chunks" : "View chunks"}
                  </button>
                  <button
                    onClick={() => setToDelete(d)}
                    className="rounded-lg border border-red-200 bg-white px-3 py-1.5 text-sm text-red-600 hover:bg-red-50"
                  >
                    Delete
                  </button>
                </div>
              </div>

              {openId === d.id && (
                <ol className="mt-4 space-y-3">
                  {chunks.map((c) => (
                    <li
                      key={c.id}
                      className="rounded-xl bg-slate-50 p-4 text-sm leading-relaxed text-slate-700"
                    >
                      <p className="mb-1 text-xs font-semibold text-slate-500">
                        Chunk {c.chunkIndex + 1}
                      </p>
                      <p className="whitespace-pre-wrap">{c.content}</p>
                    </li>
                  ))}
                </ol>
              )}
            </li>
          ))}
        </ul>
      </div>

      <ConfirmDialog
        open={toDelete !== null}
        title="Delete this document?"
        message={
          toDelete
            ? `"${toDelete.title}" and all its ${toDelete.chunkCount} chunks will be removed. This cannot be undone.`
            : ""
        }
        busy={deleting}
        onConfirm={confirmDelete}
        onCancel={() => setToDelete(null)}
      />
    </AppShell>
  );
}