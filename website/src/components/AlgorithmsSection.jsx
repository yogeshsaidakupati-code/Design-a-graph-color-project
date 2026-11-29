import React from 'react';
import { ArrowDownWideNarrow, GitBranch, Play, Zap } from 'lucide-react';

const ALGO_CARDS = [
  {
    id: 'greedy',
    name: 'Greedy Coloring',
    icon: Zap,
    complexity: 'O(V² + E)',
    description:
      'Assigns colors to vertices sequentially. For each vertex, it inspects already-colored neighbors and selects the lowest available non-conflicting color.',
    pros: 'Very fast linear-like heuristic with minimal memory overhead.',
    cons: 'Color count depends heavily on vertex ordering; not guaranteed optimal.',
  },
  {
    id: 'backtracking',
    name: 'Backtracking (m-Coloring)',
    icon: GitBranch,
    complexity: 'O(m^V)',
    description:
      'Recursively tries colors 1..m vertex by vertex. When a dead end occurs, it backtracks and tries an alternate color on previous vertices.',
    pros: 'Exact decision solver: guarantees finding a valid m-coloring if one exists.',
    cons: 'Exponential worst-case time complexity on large dense graphs.',
  },
  {
    id: 'welsh_powell',
    name: 'Welsh-Powell Algorithm',
    icon: ArrowDownWideNarrow,
    complexity: 'O(V² + V log V)',
    description:
      'Sorts vertices in descending order of degree so highly connected hubs are colored first, then assigns each color wave across non-adjacent nodes.',
    pros: 'Often achieves fewer colors than basic Greedy on graphs with degree skew.',
    cons: 'Still a heuristic; does not guarantee chromatic number χ(G) for all graphs.',
  },
];

const COMPARISON_ROWS = [
  {
    feature: 'Working Principle',
    greedy: 'Colors vertices one by one using smallest unused neighbor color',
    backtrack: 'Recursive DFS search with neighbor constraint pruning',
    welsh: 'Sorts vertices by descending degree; colors independent sets',
  },
  {
    feature: 'Advantages',
    greedy: 'Fast, simple, low memory',
    backtrack: 'Exact m-coloring check; finds optimal χ(G)',
    welsh: 'Handles high-degree vertices first; beats basic Greedy often',
  },
  {
    feature: 'Disadvantages',
    greedy: 'Sensitive to vertex order; suboptimal',
    backtrack: 'Exponential runtime O(m^V) in worst case',
    welsh: 'Heuristic; not always optimal',
  },
  {
    feature: 'Time Complexity',
    greedy: 'O(V² + E)',
    backtrack: 'O(m^V)',
    welsh: 'O(V² + V log V)',
  },
  {
    feature: 'Colors Used',
    greedy: '≤ Δ(G) + 1 (Heuristic)',
    backtrack: 'Exact ≤ m (Optimal if minimal m)',
    welsh: 'Often ≤ Greedy (Heuristic)',
  },
];

export default function AlgorithmsSection({ graph, benchmarks, maxColors, onVisualizeAlgorithm }) {
  return (
    <section id="algorithms" className="mx-auto max-w-7xl px-4 py-14 sm:px-6">
      <div className="mb-8">
        <p className="font-mono text-xs font-bold uppercase tracking-widest text-cyan-600 dark:text-cyan-400">
          Algorithmic Analysis & Comparison
        </p>
        <h2 className="mt-1 font-display text-3xl font-bold text-slate-900 dark:text-white">
          Graph Coloring Algorithms
        </h2>
        <p className="mt-2 max-w-2xl text-slate-600 dark:text-slate-300">
          Live results on <strong>{graph.name}</strong> and side-by-side comparison of working principles, complexity, and trade-offs.
        </p>
      </div>

      <div className="grid gap-6 lg:grid-cols-3">
        {ALGO_CARDS.map((card) => {
          const Icon = card.icon;
          const bench = benchmarks[card.id];
          return (
            <div
              key={card.id}
              className="flex flex-col justify-between rounded-2xl border border-slate-200/80 bg-white/85 p-6 shadow-lg dark:border-cyan-500/20 dark:bg-slate-900/70"
            >
              <div>
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-2.5">
                    <span className="flex h-10 w-10 items-center justify-center rounded-xl bg-cyan-500/15 text-cyan-500">
                      <Icon className="h-5 w-5" />
                    </span>
                    <h3 className="font-display text-lg font-bold text-slate-900 dark:text-white">{card.name}</h3>
                  </div>
                  <span className="rounded-lg bg-slate-100 px-2.5 py-1 font-mono text-xs font-semibold text-cyan-700 dark:bg-slate-800 dark:text-cyan-300">
                    {card.complexity}
                  </span>
                </div>

                <p className="mt-3 text-sm leading-relaxed text-slate-600 dark:text-slate-300">{card.description}</p>

                {bench && (
                  <div className="mt-4 rounded-xl border border-cyan-500/20 bg-slate-100/80 p-3 dark:bg-slate-950/70">
                    <p className="font-mono text-xs font-bold text-cyan-600 dark:text-cyan-400">
                      {bench.success
                        ? `Current Graph: ${bench.colorsUsed} colors (${bench.operationCount} ops)`
                        : `Current Graph: Impossible with m=${maxColors}`}
                    </p>
                    <p className="mt-1 text-xs text-slate-600 dark:text-slate-300">{bench.summaryExplanation}</p>
                  </div>
                )}
              </div>

              <button
                type="button"
                onClick={() => onVisualizeAlgorithm(card.id)}
                className="mt-5 inline-flex items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-cyan-500 to-violet-600 px-4 py-2.5 text-sm font-semibold text-white transition hover:opacity-95"
              >
                <Play className="h-4 w-4" />
                Visualize {card.name.split(' ')[0]}
              </button>
            </div>
          );
        })}
      </div>

      {/* Comparison Table */}
      <div className="mt-10 overflow-hidden rounded-2xl border border-cyan-500/25 bg-white/85 shadow-xl dark:bg-slate-900/75">
        <div className="border-b border-slate-200 px-6 py-4 dark:border-slate-800">
          <h3 className="font-display text-xl font-bold text-slate-900 dark:text-white">
            Algorithm Comparison Table
          </h3>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-cyan-500/10 font-mono text-xs uppercase text-cyan-700 dark:text-cyan-300">
              <tr>
                <th className="px-6 py-3.5">Criteria</th>
                <th className="px-6 py-3.5">Greedy</th>
                <th className="px-6 py-3.5">Backtracking</th>
                <th className="px-6 py-3.5">Welsh-Powell</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200 dark:divide-slate-800">
              {COMPARISON_ROWS.map((row) => (
                <tr key={row.feature} className="hover:bg-slate-50 dark:hover:bg-slate-800/40">
                  <td className="px-6 py-4 font-semibold text-slate-900 dark:text-white">{row.feature}</td>
                  <td className="px-6 py-4 text-slate-600 dark:text-slate-300">{row.greedy}</td>
                  <td className="px-6 py-4 text-slate-600 dark:text-slate-300">{row.backtrack}</td>
                  <td className="px-6 py-4 text-slate-600 dark:text-slate-300">{row.welsh}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </section>
  );
}
