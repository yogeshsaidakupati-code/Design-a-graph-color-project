import React, { useState } from 'react';
import { CheckCircle2, GraduationCap, Send } from 'lucide-react';

export default function ContactFooter() {
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [sent, setSent] = useState(false);

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!name.trim()) return setError('Please enter your name.');
    if (!email.includes('@')) return setError('Please enter a valid email address.');
    if (!message.trim()) return setError('Please enter feedback or a question.');
    setError('');
    setSent(true);
  };

  return (
    <>
      <section id="contact" className="mx-auto max-w-7xl px-4 py-14 sm:px-6">
        <div className="mb-8">
          <p className="font-mono text-xs font-bold uppercase tracking-widest text-cyan-600 dark:text-cyan-400">
            Academic Credits & Feedback
          </p>
          <h2 className="mt-1 font-display text-3xl font-bold text-slate-900 dark:text-white">
            Contact & Project Information
          </h2>
        </div>

        <div className="grid gap-6 lg:grid-cols-2">
          <div className="rounded-2xl border border-cyan-500/25 bg-white/85 p-6 shadow-lg dark:bg-slate-900/70">
            <div className="flex items-center gap-3">
              <span className="flex h-11 w-11 items-center justify-center rounded-xl bg-cyan-500/15 text-cyan-500">
                <GraduationCap className="h-6 w-6" />
              </span>
              <div>
                <h3 className="font-display text-lg font-bold text-slate-900 dark:text-white">
                  Graph Coloring Visualizer
                </h3>
                <p className="text-xs text-slate-500">Project Topic: Design a Graph Color</p>
              </div>
            </div>

            <dl className="mt-5 space-y-3 text-sm">
              <div className="flex justify-between border-b border-slate-200 pb-2 dark:border-slate-800">
                <dt className="text-slate-500">Student Name</dt>
                <dd className="font-semibold text-slate-900 dark:text-white">[Student Name Placeholder]</dd>
              </div>
              <div className="flex justify-between border-b border-slate-200 pb-2 dark:border-slate-800">
                <dt className="text-slate-500">Roll / ID Number</dt>
                <dd className="font-mono font-semibold text-cyan-600 dark:text-cyan-400">[CS-2026-042]</dd>
              </div>
              <div className="flex justify-between border-b border-slate-200 pb-2 dark:border-slate-800">
                <dt className="text-slate-500">Department</dt>
                <dd className="font-semibold text-slate-900 dark:text-white">Computer Science & Engineering</dd>
              </div>
              <div className="flex justify-between border-b border-slate-200 pb-2 dark:border-slate-800">
                <dt className="text-slate-500">Faculty Guide</dt>
                <dd className="font-semibold text-slate-900 dark:text-white">[Prof. Mentor Placeholder]</dd>
              </div>
              <div className="flex justify-between">
                <dt className="text-slate-500">Academic Year</dt>
                <dd className="font-mono font-semibold text-slate-900 dark:text-white">2025 – 2026</dd>
              </div>
            </dl>
          </div>

          <div className="rounded-2xl border border-slate-200/80 bg-white/85 p-6 shadow-lg dark:border-cyan-500/20 dark:bg-slate-900/70">
            <h3 className="font-display text-lg font-bold text-slate-900 dark:text-white">Send Feedback</h3>
            {sent ? (
              <div className="mt-4 rounded-xl border border-emerald-500/40 bg-emerald-500/10 p-4 text-emerald-600 dark:text-emerald-300">
                <div className="flex items-center gap-2 font-semibold">
                  <CheckCircle2 className="h-5 w-5" />
                  Feedback Recorded!
                </div>
                <p className="mt-1 text-sm">Thank you, {name}. Your review note has been recorded.</p>
                <button
                  type="button"
                  onClick={() => {
                    setSent(false);
                    setName('');
                    setEmail('');
                    setMessage('');
                  }}
                  className="mt-3 rounded-lg border border-emerald-500/40 px-3 py-1.5 text-xs font-semibold"
                >
                  Send Another
                </button>
              </div>
            ) : (
              <form onSubmit={handleSubmit} className="mt-4 space-y-3">
                <input
                  type="text"
                  placeholder="Your Name"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  className="w-full rounded-xl border border-slate-300 bg-transparent px-3.5 py-2.5 text-sm outline-none focus:border-cyan-500 dark:border-slate-700"
                />
                <input
                  type="email"
                  placeholder="Email Address"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  className="w-full rounded-xl border border-slate-300 bg-transparent px-3.5 py-2.5 text-sm outline-none focus:border-cyan-500 dark:border-slate-700"
                />
                <textarea
                  rows="3"
                  placeholder="Questions or faculty review feedback..."
                  value={message}
                  onChange={(e) => setMessage(e.target.value)}
                  className="w-full rounded-xl border border-slate-300 bg-transparent px-3.5 py-2.5 text-sm outline-none focus:border-cyan-500 dark:border-slate-700"
                />
                {error && <p className="text-xs font-medium text-rose-500">{error}</p>}
                <button
                  type="submit"
                  className="inline-flex w-full items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-cyan-500 to-violet-600 px-4 py-2.5 text-sm font-semibold text-white"
                >
                  <Send className="h-4 w-4" /> Submit Feedback
                </button>
              </form>
            )}
          </div>
        </div>
      </section>

      <footer className="border-t border-cyan-500/20 bg-slate-950/70 py-8 text-center text-xs text-slate-400">
        <p className="font-display text-sm font-semibold text-white">
          Graph Coloring Visualizer — Project Topic: Design a Graph Color
        </p>
        <p className="mt-1">
          Student: [Student Name] • Roll No: [CS-2026-042] • Department of Computer Science & Engineering
        </p>
      </footer>
    </>
  );
}
