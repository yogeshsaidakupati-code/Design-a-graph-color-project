import React, { useState } from 'react';
import { CheckCircle2, HelpCircle, Lightbulb, RotateCcw, X, XCircle } from 'lucide-react';
import { QUIZ_QUESTIONS, TUTORIAL_STEPS } from '../algorithms/graphColoring';

export function QuizSection() {
  const [answers, setAnswers] = useState({});
  const [submitted, setSubmitted] = useState({});

  const submittedCount = Object.keys(submitted).length;
  const correctCount = QUIZ_QUESTIONS.filter(
    (q) => submitted[q.id] && answers[q.id] === q.correctIndex
  ).length;

  return (
    <section className="mx-auto max-w-5xl px-4 py-12 sm:px-6">
      <div className="mb-6 flex flex-wrap items-center justify-between gap-4">
        <div>
          <p className="font-mono text-xs font-bold uppercase tracking-widest text-cyan-600 dark:text-cyan-400">
            Interactive Assessment
          </p>
          <h2 className="mt-1 font-display text-3xl font-bold text-slate-900 dark:text-white">
            Graph Coloring Quiz (5 Questions)
          </h2>
        </div>

        <div className="flex items-center gap-3">
          <span className="rounded-xl border border-cyan-500/30 bg-cyan-500/10 px-4 py-2 font-mono text-sm font-bold text-cyan-700 dark:text-cyan-300">
            Score: {correctCount} / {QUIZ_QUESTIONS.length}
          </span>
          <button
            type="button"
            onClick={() => {
              setAnswers({});
              setSubmitted({});
            }}
            className="inline-flex items-center gap-1.5 rounded-xl border border-slate-300 px-3.5 py-2 text-xs font-semibold text-slate-700 dark:border-slate-700 dark:text-slate-200"
          >
            <RotateCcw className="h-3.5 w-3.5" /> Reset Quiz
          </button>
        </div>
      </div>

      <div className="space-y-4">
        {QUIZ_QUESTIONS.map((q) => {
          const chosen = answers[q.id];
          const isSub = Boolean(submitted[q.id]);
          const isRight = isSub && chosen === q.correctIndex;

          return (
            <div
              key={q.id}
              className="rounded-2xl border border-slate-200/80 bg-white/85 p-5 shadow-lg dark:border-cyan-500/20 dark:bg-slate-900/70"
            >
              <p className="font-mono text-xs font-bold text-cyan-600 dark:text-cyan-400">
                Question {q.id} of {QUIZ_QUESTIONS.length}
              </p>
              <h3 className="mt-1 font-display text-base font-semibold text-slate-900 dark:text-white">
                {q.question}
              </h3>

              <div className="mt-3 grid gap-2 sm:grid-cols-2">
                {q.options.map((opt, idx) => {
                  const selected = chosen === idx;
                  const correctOpt = idx === q.correctIndex;
                  let style =
                    'border-slate-200 dark:border-slate-700 text-slate-700 dark:text-slate-200';
                  if (!isSub && selected) {
                    style = 'border-cyan-500 bg-cyan-500/15 text-cyan-700 dark:text-cyan-300';
                  } else if (isSub && correctOpt) {
                    style = 'border-emerald-500 bg-emerald-500/15 text-emerald-600 dark:text-emerald-300';
                  } else if (isSub && selected && !correctOpt) {
                    style = 'border-rose-500 bg-rose-500/15 text-rose-600 dark:text-rose-300';
                  }

                  return (
                    <button
                      key={idx}
                      type="button"
                      disabled={isSub}
                      onClick={() => setAnswers((prev) => ({ ...prev, [q.id]: idx }))}
                      className={`flex items-center justify-between rounded-xl border px-3.5 py-2.5 text-left text-sm transition ${style}`}
                    >
                      <span>{opt}</span>
                      {isSub && correctOpt && <CheckCircle2 className="h-4 w-4 shrink-0 text-emerald-400" />}
                      {isSub && selected && !correctOpt && <XCircle className="h-4 w-4 shrink-0 text-rose-400" />}
                    </button>
                  );
                })}
              </div>

              <div className="mt-3">
                {!isSub ? (
                  <button
                    type="button"
                    disabled={chosen === undefined}
                    onClick={() => setSubmitted((prev) => ({ ...prev, [q.id]: true }))}
                    className="rounded-xl bg-gradient-to-r from-cyan-500 to-violet-600 px-4 py-2 text-xs font-semibold text-white disabled:opacity-40"
                  >
                    Check Answer
                  </button>
                ) : (
                  <div
                    className={`rounded-xl p-3 text-xs ${
                      isRight ? 'bg-emerald-500/10 text-emerald-600 dark:text-emerald-300' : 'bg-rose-500/10 text-rose-600 dark:text-rose-300'
                    }`}
                  >
                    <strong>{isRight ? 'Correct! ' : 'Not quite. '}</strong>
                    {q.explanation}
                  </div>
                )}
              </div>
            </div>
          );
        })}
      </div>

      {submittedCount === QUIZ_QUESTIONS.length && (
        <div className="mt-6 rounded-2xl border border-emerald-500/40 bg-emerald-500/10 p-5 text-center">
          <p className="font-display text-xl font-bold text-emerald-500">
            Quiz Completed: {correctCount} / {QUIZ_QUESTIONS.length}
          </p>
          <p className="mt-1 text-sm text-slate-600 dark:text-slate-300">
            {correctCount >= 4 ? 'Outstanding grasp of Graph Coloring theory!' : 'Review the explanations above and retry to boost your score.'}
          </p>
        </div>
      )}
    </section>
  );
}

export function TutorialModal({ open, onClose }) {
  const [stepIdx, setStepIdx] = useState(0);
  if (!open) return null;

  const step = TUTORIAL_STEPS[stepIdx];
  const isLast = stepIdx === TUTORIAL_STEPS.length - 1;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/75 p-4 backdrop-blur-sm">
      <div className="w-full max-w-lg rounded-3xl border border-cyan-500/40 bg-white p-6 shadow-2xl dark:bg-slate-900">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <span className="flex h-9 w-9 items-center justify-center rounded-full bg-gradient-to-r from-cyan-500 to-violet-600 font-mono text-sm font-bold text-white">
              {step.step}
            </span>
            <div>
              <p className="font-mono text-[11px] font-bold uppercase text-cyan-600 dark:text-cyan-400">
                Interactive Tutorial
              </p>
              <p className="text-xs text-slate-500">
                Step {step.step} of {TUTORIAL_STEPS.length}
              </p>
            </div>
          </div>
          <button type="button" onClick={onClose} className="rounded-lg p-1.5 text-slate-500 hover:bg-slate-100 dark:hover:bg-slate-800">
            <X className="h-5 w-5" />
          </button>
        </div>

        <h3 className="mt-5 font-display text-xl font-bold text-slate-900 dark:text-white">{step.title}</h3>
        <p className="mt-2 text-sm leading-relaxed text-slate-600 dark:text-slate-300">{step.body}</p>

        <div className="mt-4 flex items-start gap-2 rounded-xl border border-cyan-500/25 bg-cyan-500/10 p-3 text-xs text-cyan-800 dark:text-cyan-200">
          <Lightbulb className="mt-0.5 h-4 w-4 shrink-0 text-cyan-500" />
          <span>{step.tip}</span>
        </div>

        <div className="mt-6 flex justify-between">
          <button
            type="button"
            disabled={stepIdx === 0}
            onClick={() => setStepIdx((i) => Math.max(0, i - 1))}
            className="rounded-xl border border-slate-300 px-4 py-2 text-xs font-semibold disabled:opacity-40 dark:border-slate-700"
          >
            Back
          </button>
          <button
            type="button"
            onClick={() => {
              if (isLast) {
                setStepIdx(0);
                onClose();
              } else {
                setStepIdx((i) => i + 1);
              }
            }}
            className="inline-flex items-center gap-1.5 rounded-xl bg-gradient-to-r from-cyan-500 to-violet-600 px-5 py-2 text-xs font-semibold text-white"
          >
            <HelpCircle className="h-3.5 w-3.5" />
            {isLast ? 'Finish Tutorial' : 'Next Step'}
          </button>
        </div>
      </div>
    </div>
  );
}
