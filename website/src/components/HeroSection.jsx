import React, { useEffect, useRef } from 'react';
import { BookOpen, Play, Sparkles } from 'lucide-react';
import { VERTEX_PALETTE } from '../algorithms/graphColoring';

export default function HeroSection({ isDark }) {
  const canvasRef = useRef(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    let animId;
    let t = 0;

    const nodes = [
      { nx: 0.50, ny: 0.18, label: 'V0' },
      { nx: 0.22, ny: 0.42, label: 'V1' },
      { nx: 0.78, ny: 0.42, label: 'V2' },
      { nx: 0.50, ny: 0.52, label: 'V3' },
      { nx: 0.28, ny: 0.82, label: 'V4' },
      { nx: 0.72, ny: 0.82, label: 'V5' },
    ];
    const edges = [
      [0, 1], [0, 2], [1, 3], [2, 3],
      [1, 4], [2, 5], [3, 4], [3, 5], [4, 5],
    ];
    const colorCycles = [
      [0, 1, 2, 0, 1, 3],
      [1, 3, 0, 1, 2, 4],
      [3, 0, 1, 3, 4, 2],
      [4, 2, 3, 4, 0, 1],
    ];

    const render = () => {
      const dpr = window.devicePixelRatio || 1;
      const rect = canvas.getBoundingClientRect();
      canvas.width = rect.width * dpr;
      canvas.height = rect.height * dpr;
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);

      const w = rect.width;
      const h = rect.height;
      ctx.clearRect(0, 0, w, h);

      const cycleIdx = Math.floor(t / 120) % colorCycles.length;
      const mapping = colorCycles[cycleIdx];
      const pulse = (t % 140) / 140;

      edges.forEach(([u, v], idx) => {
        const p1 = { x: nodes[u].nx * w, y: nodes[u].ny * h };
        const p2 = { x: nodes[v].nx * w, y: nodes[v].ny * h };
        ctx.beginPath();
        ctx.moveTo(p1.x, p1.y);
        ctx.lineTo(p2.x, p2.y);
        ctx.strokeStyle = isDark ? 'rgba(148, 163, 184, 0.45)' : 'rgba(100, 116, 139, 0.45)';
        ctx.lineWidth = 2.5;
        ctx.stroke();

        const prog = (pulse + idx * 0.14) % 1;
        const px = p1.x + (p2.x - p1.x) * prog;
        const py = p1.y + (p2.y - p1.y) * prog;
        ctx.beginPath();
        ctx.arc(px, py, 3.2, 0, Math.PI * 2);
        ctx.fillStyle = '#22D3EE';
        ctx.fill();
      });

      nodes.forEach((n, idx) => {
        const cx = n.nx * w;
        const cy = n.ny * h;
        const palette = VERTEX_PALETTE[mapping[idx]];

        ctx.beginPath();
        ctx.arc(cx, cy, 27, 0, Math.PI * 2);
        ctx.fillStyle = `${palette.fill}38`;
        ctx.fill();

        ctx.beginPath();
        ctx.arc(cx, cy, 20, 0, Math.PI * 2);
        ctx.fillStyle = palette.fill;
        ctx.fill();
        ctx.lineWidth = 2;
        ctx.strokeStyle = 'rgba(255,255,255,0.6)';
        ctx.stroke();

        ctx.fillStyle = palette.text;
        ctx.font = '700 12px "JetBrains Mono", monospace';
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.fillText(n.label, cx, cy);
      });

      t += 1;
      animId = requestAnimationFrame(render);
    };

    animId = requestAnimationFrame(render);
    return () => cancelAnimationFrame(animId);
  }, [isDark]);

  return (
    <section id="home" className="mx-auto max-w-7xl px-4 pb-16 pt-10 sm:px-6 lg:pt-16">
      <div className="grid items-center gap-10 rounded-3xl border border-cyan-500/25 bg-white/80 p-6 shadow-2xl backdrop-blur-xl sm:p-10 lg:grid-cols-2 dark:bg-slate-900/65">
        <div>
          <span className="inline-flex items-center gap-2 rounded-full border border-cyan-500/35 bg-cyan-500/10 px-3.5 py-1 font-mono text-xs font-semibold uppercase tracking-wider text-cyan-700 dark:text-cyan-300">
            <Sparkles className="h-3.5 w-3.5" />
            Data Structures & Graph Theory
          </span>
          <h1 className="mt-4 font-display text-4xl font-bold tracking-tight text-slate-900 sm:text-5xl dark:text-white">
            Graph Coloring Visualizer
          </h1>
          <p className="mt-3 text-lg font-semibold text-cyan-600 dark:text-cyan-400">
            Explore, Understand and Visualize Graph Coloring Algorithms.
          </p>
          <p className="mt-4 leading-relaxed text-slate-600 dark:text-slate-300">
            Graph coloring assigns labels (colors) to graph vertices so no two connected vertices share the same color. Design custom graphs, test manual colorings, and trace Greedy, Backtracking, and Welsh-Powell algorithms step by step.
          </p>

          <div className="mt-8 flex flex-wrap gap-4">
            <a
              href="#visualizer"
              className="inline-flex items-center gap-2 rounded-xl bg-gradient-to-r from-cyan-500 to-violet-600 px-6 py-3.5 text-sm font-semibold text-white shadow-lg shadow-cyan-500/25 transition hover:scale-[1.02]"
            >
              <Play className="h-4 w-4" />
              Start Visualization
            </a>
            <a
              href="#about"
              className="inline-flex items-center gap-2 rounded-xl border border-slate-300 px-6 py-3.5 text-sm font-semibold text-slate-800 transition hover:bg-slate-100 dark:border-slate-700 dark:text-slate-100 dark:hover:bg-slate-800"
            >
              <BookOpen className="h-4 w-4" />
              Learn More
            </a>
          </div>
        </div>

        <div className="relative overflow-hidden rounded-2xl border border-cyan-500/25 bg-slate-100/90 p-3 dark:bg-slate-950/90">
          <div className="absolute right-4 top-4 rounded-lg border border-cyan-500/30 bg-slate-900/80 px-2.5 py-1 font-mono text-xs text-cyan-300">
            Valid χ = 3 • Live Animation
          </div>
          <canvas ref={canvasRef} className="h-72 w-full sm:h-80" />
        </div>
      </div>
    </section>
  );
}
