import React from 'react';
import { CalendarDays, Cpu, FileCheck2, Map, Play, Radio } from 'lucide-react';
import { APPLICATIONS_DATA, VERTEX_PALETTE, runWelshPowellColoring } from '../algorithms/graphColoring';

const ICONS = {
  timetable: CalendarDays,
  map: Map,
  register: Cpu,
  exam: FileCheck2,
  frequency: Radio,
};

export default function ApplicationsSection({ onLoadScenario }) {
  return (
    <section id="applications" className="mx-auto max-w-7xl px-4 py-14 sm:px-6">
      <div className="mb-8">
        <p className="font-mono text-xs font-bold uppercase tracking-widest text-cyan-600 dark:text-cyan-400">
          Practical Computer Science
        </p>
        <h2 className="mt-1 font-display text-3xl font-bold text-slate-900 dark:text-white">
          Applications of Graph Coloring
        </h2>
        <p className="mt-2 max-w-2xl text-slate-600 dark:text-slate-300">
          See how real-world scheduling, compiler, cartography, and network engineering challenges map to Graph Coloring.
        </p>
      </div>

      <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
        {APPLICATIONS_DATA.map((app) => {
          const Icon = ICONS[app.id] || Map;
          const solved = runWelshPowellColoring(app.graph);
          const vMap = new Map(app.graph.vertices.map((v) => [v.id, v]));

          return (
            <div
              key={app.id}
              className="flex flex-col justify-between rounded-2xl border border-slate-200/80 bg-white/85 p-5 shadow-lg transition hover:-translate-y-1 hover:border-cyan-500/40 dark:border-cyan-500/20 dark:bg-slate-900/70"
            >
              <div>
                <div className="flex items-center gap-3">
                  <span className="flex h-11 w-11 items-center justify-center rounded-xl bg-gradient-to-br from-cyan-500/20 to-violet-500/20 text-cyan-500">
                    <Icon className="h-5 w-5" />
                  </span>
                  <div>
                    <h3 className="font-display text-lg font-bold text-slate-900 dark:text-white">{app.title}</h3>
                    <p className="text-xs text-slate-500 dark:text-slate-400">{app.subtitle}</p>
                  </div>
                </div>

                <svg viewBox="0 0 280 140" className="mt-4 h-36 w-full rounded-xl border border-slate-800 bg-slate-950">
                  {app.graph.edges.map((e, i) => {
                    const u = vMap.get(e.u);
                    const v = vMap.get(e.v);
                    if (!u || !v) return null;
                    return (
                      <line
                        key={i}
                        x1={u.nx * 280}
                        y1={u.ny * 140}
                        x2={v.nx * 280}
                        y2={v.ny * 140}
                        stroke="#475569"
                        strokeWidth="2"
                      />
                    );
                  })}
                  {app.graph.vertices.map((v) => {
                    const p = VERTEX_PALETTE[(solved.finalColors[v.id] ?? 0) % VERTEX_PALETTE.length];
                    return (
                      <g key={v.id}>
                        <circle cx={v.nx * 280} cy={v.ny * 140} r="14" fill={p.fill} stroke="rgba(255,255,255,0.45)" strokeWidth="1.5" />
                        <text
                          x={v.nx * 280}
                          y={v.ny * 140}
                          textAnchor="middle"
                          dominantBaseline="central"
                          fill={p.text}
                          fontSize="8"
                          fontWeight="700"
                          fontFamily="JetBrains Mono, monospace"
                        >
                          {v.label}
                        </text>
                      </g>
                    );
                  })}
                </svg>

                <ul className="mt-3 space-y-1 text-xs text-slate-600 dark:text-slate-300">
                  <li><strong className="text-cyan-600 dark:text-cyan-400">Vertices:</strong> {app.verticesMeaning}</li>
                  <li><strong className="text-violet-600 dark:text-violet-400">Edges:</strong> {app.edgesMeaning}</li>
                  <li><strong className="text-emerald-600 dark:text-emerald-400">Colors:</strong> {app.colorsMeaning}</li>
                </ul>
                <p className="mt-2.5 text-xs leading-relaxed text-slate-500 dark:text-slate-400">{app.description}</p>
              </div>

              <button
                type="button"
                onClick={() => onLoadScenario(app.graph)}
                className="mt-4 inline-flex items-center justify-center gap-2 rounded-xl border border-cyan-500/40 bg-cyan-500/10 px-4 py-2 text-xs font-semibold text-cyan-700 transition hover:bg-cyan-500/20 dark:text-cyan-300"
              >
                <Play className="h-3.5 w-3.5" />
                Load in Visualizer
              </button>
            </div>
          );
        })}
      </div>
    </section>
  );
}
