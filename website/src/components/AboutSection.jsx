import React from 'react';

const CONCEPTS = [
  {
    title: '1. What is Graph Coloring?',
    body: 'Graph coloring is the problem of assigning colors to elements of a graph (most commonly vertices) subject to constraints. In standard vertex coloring, no two connected vertices may share the same color.',
    diagram: 'proper',
  },
  {
    title: '2. What is a Graph? G = (V, E)',
    body: 'A graph G = (V, E) consists of a finite set of Vertices V (entities/nodes) and a set of Edges E (connections representing relationships or conflicts between pairs of vertices).',
    diagram: 'set',
  },
  {
    title: '3. What are Vertices and Edges?',
    body: 'Vertices represent objects (cities, courses, variables). Edges connect adjacent vertices that interact or conflict. The degree deg(v) is the number of edges touching vertex v.',
    diagram: 'degree',
  },
  {
    title: '4. What is Vertex Coloring?',
    body: 'Every edge (u, v) must connect vertices of different colors: color(u) ≠ color(v). Any edge whose endpoints share the same color creates a coloring conflict.',
    diagram: 'valid_invalid',
  },
  {
    title: '5. What is Chromatic Number χ(G)?',
    body: 'The Chromatic Number χ(G) is the minimum number of colors required for a valid vertex coloring of graph G. For example, an even cycle C4 has χ = 2, while a triangle K3 has χ = 3.',
    diagram: 'chromatic',
  },
  {
    title: '6. Real-World Applications',
    body: 'Graph coloring powers university timetable scheduling, exam conflict resolution, map coloring (Four Color Theorem), compiler CPU register allocation, and wireless frequency assignment.',
    diagram: 'apps',
  },
];

function ConceptSvg({ type }) {
  if (type === 'proper') {
    return (
      <svg viewBox="0 0 260 110" className="h-28 w-full rounded-xl bg-slate-950/90 p-2">
        <line x1="45" y1="55" x2="110" y2="25" stroke="#64748B" strokeWidth="2.5" />
        <line x1="45" y1="55" x2="110" y2="85" stroke="#64748B" strokeWidth="2.5" />
        <line x1="110" y1="25" x2="110" y2="85" stroke="#64748B" strokeWidth="2.5" />
        <line x1="110" y1="25" x2="180" y2="55" stroke="#64748B" strokeWidth="2.5" />
        <line x1="110" y1="85" x2="180" y2="55" stroke="#64748B" strokeWidth="2.5" />
        <line x1="180" y1="55" x2="230" y2="55" stroke="#64748B" strokeWidth="2.5" />
        <circle cx="45" cy="55" r="14" fill="#06B6D4" />
        <circle cx="110" cy="25" r="14" fill="#8B5CF6" />
        <circle cx="110" cy="85" r="14" fill="#F43F5E" />
        <circle cx="180" cy="55" r="14" fill="#06B6D4" />
        <circle cx="230" cy="55" r="14" fill="#10B981" />
      </svg>
    );
  }
  if (type === 'degree') {
    return (
      <svg viewBox="0 0 260 110" className="h-28 w-full rounded-xl bg-slate-950/90 p-2">
        <line x1="90" y1="55" x2="35" y2="25" stroke="#22D3EE" strokeWidth="2.5" />
        <line x1="90" y1="55" x2="35" y2="85" stroke="#22D3EE" strokeWidth="2.5" />
        <line x1="90" y1="55" x2="145" y2="25" stroke="#22D3EE" strokeWidth="2.5" />
        <line x1="90" y1="55" x2="145" y2="85" stroke="#22D3EE" strokeWidth="2.5" />
        <circle cx="35" cy="25" r="11" fill="#8B5CF6" />
        <circle cx="35" cy="85" r="11" fill="#8B5CF6" />
        <circle cx="145" cy="25" r="11" fill="#8B5CF6" />
        <circle cx="145" cy="85" r="11" fill="#8B5CF6" />
        <circle cx="90" cy="55" r="15" fill="#06B6D4" />
        <text x="90" y="59" textAnchor="middle" fill="#042F2E" fontSize="11" fontWeight="bold">V</text>
        <text x="205" y="59" textAnchor="middle" fill="#22D3EE" fontSize="12" fontFamily="monospace">deg(V) = 4</text>
      </svg>
    );
  }
  if (type === 'valid_invalid') {
    return (
      <svg viewBox="0 0 260 110" className="h-28 w-full rounded-xl bg-slate-950/90 p-2">
        <line x1="40" y1="30" x2="90" y2="30" stroke="#64748B" strokeWidth="2.5" />
        <line x1="40" y1="30" x2="65" y2="75" stroke="#64748B" strokeWidth="2.5" />
        <line x1="90" y1="30" x2="65" y2="75" stroke="#64748B" strokeWidth="2.5" />
        <circle cx="40" cy="30" r="12" fill="#06B6D4" />
        <circle cx="90" cy="30" r="12" fill="#8B5CF6" />
        <circle cx="65" cy="75" r="12" fill="#10B981" />
        <text x="65" y="102" textAnchor="middle" fill="#34D399" fontSize="11" fontFamily="monospace">VALID ✓</text>

        <line x1="170" y1="30" x2="220" y2="30" stroke="#FB7185" strokeWidth="4" />
        <line x1="170" y1="30" x2="195" y2="75" stroke="#64748B" strokeWidth="2.5" />
        <line x1="220" y1="30" x2="195" y2="75" stroke="#64748B" strokeWidth="2.5" />
        <circle cx="170" cy="30" r="12" fill="#06B6D4" />
        <circle cx="220" cy="30" r="12" fill="#06B6D4" />
        <circle cx="195" cy="75" r="12" fill="#8B5CF6" />
        <text x="195" y="102" textAnchor="middle" fill="#FB7185" fontSize="11" fontFamily="monospace">CONFLICT ✗</text>
      </svg>
    );
  }
  if (type === 'chromatic') {
    return (
      <svg viewBox="0 0 260 110" className="h-28 w-full rounded-xl bg-slate-950/90 p-2">
        <rect x="35" y="20" width="50" height="50" fill="none" stroke="#64748B" strokeWidth="2.5" />
        <circle cx="35" cy="20" r="11" fill="#06B6D4" />
        <circle cx="85" cy="20" r="11" fill="#8B5CF6" />
        <circle cx="85" cy="70" r="11" fill="#06B6D4" />
        <circle cx="35" cy="70" r="11" fill="#8B5CF6" />
        <text x="60" y="98" textAnchor="middle" fill="#22D3EE" fontSize="11" fontFamily="monospace">C4: χ = 2</text>

        <line x1="195" y1="18" x2="165" y2="70" stroke="#64748B" strokeWidth="2.5" />
        <line x1="195" y1="18" x2="225" y2="70" stroke="#64748B" strokeWidth="2.5" />
        <line x1="165" y1="70" x2="225" y2="70" stroke="#64748B" strokeWidth="2.5" />
        <circle cx="195" cy="18" r="11" fill="#06B6D4" />
        <circle cx="165" cy="70" r="11" fill="#8B5CF6" />
        <circle cx="225" cy="70" r="11" fill="#F43F5E" />
        <text x="195" y="98" textAnchor="middle" fill="#FBBF24" fontSize="11" fontFamily="monospace">K3: χ = 3</text>
      </svg>
    );
  }
  return (
    <div className="rounded-xl border border-cyan-500/20 bg-slate-950/90 p-3 font-mono text-xs text-cyan-300">
      {type === 'set'
        ? 'V = {A, B, C, D}   |   E = {(A,B), (B,C), (C,D), (A,D)}'
        : 'Timetable • Maps • Registers • Exams • Wireless Channels'}
    </div>
  );
}

export default function AboutSection() {
  return (
    <section id="about" className="mx-auto max-w-7xl px-4 py-14 sm:px-6">
      <div className="mb-8">
        <p className="font-mono text-xs font-bold uppercase tracking-widest text-cyan-600 dark:text-cyan-400">
          Graph Theory Fundamentals
        </p>
        <h2 className="mt-1 font-display text-3xl font-bold text-slate-900 dark:text-white">
          About Graph Coloring
        </h2>
        <p className="mt-2 max-w-2xl text-slate-600 dark:text-slate-300">
          Core concepts explained in simple English with visual diagrams.
        </p>
      </div>

      <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
        {CONCEPTS.map((c) => (
          <div
            key={c.title}
            className="flex flex-col justify-between rounded-2xl border border-slate-200/80 bg-white/85 p-5 shadow-lg transition hover:-translate-y-1 hover:border-cyan-500/40 dark:border-cyan-500/20 dark:bg-slate-900/70"
          >
            <div>
              <h3 className="font-display text-lg font-semibold text-cyan-700 dark:text-cyan-300">
                {c.title}
              </h3>
              <p className="mt-2 text-sm leading-relaxed text-slate-600 dark:text-slate-300">
                {c.body}
              </p>
            </div>
            <div className="mt-4">
              <ConceptSvg type={c.diagram} />
            </div>
          </div>
        ))}
      </div>
    </section>
  );
}
