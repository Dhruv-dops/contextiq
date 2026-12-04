export default function AuthLayout({ children }) {
  return (
    <div className="min-h-screen lg:grid lg:grid-cols-2">
      <aside className="hidden flex-col justify-between bg-ink p-12 text-white lg:flex">
        <p className="font-display text-2xl font-bold">ContextIQ</p>

        <div className="max-w-md">
          <h2 className="font-display text-4xl font-bold leading-tight">
            Answers that come from your own policies.
          </h2>
          <p className="mt-4 text-teal-100/80">
            ContextIQ drafts a reply and shows where it found the facts. Your
            agent reviews it and decides.
          </p>

          <div className="mt-10 space-y-3">
            <div className="max-w-xs rounded-2xl rounded-bl-sm bg-white/10 px-4 py-3 text-sm">
              I was charged twice for order #4821. Can I get a refund?
            </div>
            <div className="ml-auto rounded-2xl rounded-br-sm bg-white p-4 text-sm text-slate-700 shadow-lg">
              <p className="font-semibold text-slate-900">Suggested reply</p>
              <p className="mt-1">
                Sorry about the double charge. Duplicate payments are refunded
                within 5 business days. I have sent your case for review.
              </p>
              <div className="mt-3 flex flex-wrap gap-2 text-xs">
                <span className="rounded-full bg-teal-50 px-2.5 py-1 font-medium text-brand">
                  Refund policy, section 3
                </span>
                <span className="rounded-full bg-signal/25 px-2.5 py-1 font-medium text-amber-900">
                  92% confident
                </span>
              </div>
            </div>
          </div>
        </div>

        <p className="text-sm text-teal-100/60">
          An agent always makes the final call before a reply is sent.
        </p>
      </aside>

      <main className="flex items-center justify-center bg-white px-6 py-12">
        <div className="w-full max-w-sm">
          <p className="mb-8 font-display text-2xl font-bold text-ink lg:hidden">
            ContextIQ
          </p>
          {children}
        </div>
      </main>
    </div>
  );
}