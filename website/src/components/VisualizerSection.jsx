import React, { useEffect, useRef, useState } from 'react';
import {
  FastForward,
  Link2,
  Move,
  Paintbrush,
  Pause,
  Play,
  PlusCircle,
  RotateCcw,
  Shuffle,
  SkipBack,
  SkipForward,
  Trash2,
  AlertTriangle,
} from 'lucide-react';
import {
  PRESET_GRAPHS,
  VERTEX_PALETTE,
  edgeKey,
  findConflicts,
  normalizeEdge,
} from '../algorithms/graphColoring';

const TOOLS = [
  { id: 'add', label: 'Add Vertex', icon: PlusCircle, hint: 'Click anywhere on the canvas to place a new vertex.' },
  { id: 'connect', label: 'Connect', icon: Link2, hint: 'Click two vertices to add or remove an edge between them.' },
  { id: 'move', label: 'Drag', icon: Move, hint: 'Drag any vertex smoothly to reposition it.' },
  { id: 'paint', label: 'Paint', icon: Paintbrush, hint: 'Pick a color below and click vertices to color them manually.' },
  { id: 'delete', label: 'Delete', icon: Trash2, hint: 'Click any vertex or edge line to delete it.' },
];

export default function VisualizerSection({
  graph,
  setGraph,
  manualColors,
  setManualColors,
  algorithm,
  setAlgorithm,
  maxColors,
  setMaxColors,
  algoResult,
  setAlgoResult,
  stepIndex,
  setStepIndex,
  isPlaying,
  setIsPlaying,
  benchmarks,
  onRandomGraph,
  onClearGraph,
  onClearColors,
  onRunAlgorithm,
}) {
  const svgRef = useRef(null);
  const [tool, setTool] = useState('add');
  const [selectedConnectId, setSelectedConnectId] = useState(null);
  const [selectedColor, setSelectedColor] = useState(0);
  const [draggingId, setDraggingId] = useState(null);
  const [nextId, setNextId] = useState(10);

  useEffect(() => {
    const maxExisting = graph.vertices.reduce((m, v) => Math.max(m, v.id), -1);
    setNextId((prev) => Math.max(prev, maxExisting + 1));
  }, [graph.vertices]);

  const activeStep = algoResult ? algoResult.steps[stepIndex] : null;
  const displayedColors = activeStep ? activeStep.colors : manualColors;
  const conflicts = findConflicts(graph, displayedColors);
  const conflictKeys = new Set(conflicts.map(edgeKey));
  const colorsUsedCount = new Set(Object.values(displayedColors)).size;

  const getNormalizedCoords = (clientX, clientY) => {
    const rect = svgRef.current.getBoundingClientRect();
    return {
      nx: Math.max(0.06, Math.min(0.94, (clientX - rect.left) / rect.width)),
      ny: Math.max(0.08, Math.min(0.92, (clientY - rect.top) / rect.height)),
    };
  };

  const handleSvgClick = (e) => {
    if (tool !== 'add') return;
    const { nx, ny } = getNormalizedCoords(e.clientX, e.clientY);
    setIsPlaying(false);
    setAlgoResult(null);
    setStepIndex(0);
    const id = nextId;
    setNextId(id + 1);
    setGraph((prev) => ({
      ...prev,
      name: 'Custom Graph',
      vertices: [...prev.vertices, { id, label: `V${id}`, nx, ny }],
    }));
  };

  const handleVertexClick = (e, vertexId) => {
    e.stopPropagation();
    if (tool === 'connect') {
      if (selectedConnectId === null) {
        setSelectedConnectId(vertexId);
      } else if (selectedConnectId === vertexId) {
        setSelectedConnectId(null);
      } else {
        setIsPlaying(false);
        setAlgoResult(null);
        setStepIndex(0);
        const candidate = normalizeEdge(selectedConnectId, vertexId);
        const cKey = edgeKey(candidate);
        setGraph((prev) => {
          const exists = prev.edges.some((edge) => edgeKey(edge) === cKey);
          return {
            ...prev,
            name: 'Custom Graph',
            edges: exists
              ? prev.edges.filter((edge) => edgeKey(edge) !== cKey)
              : [...prev.edges, candidate],
          };
        });
        setSelectedConnectId(null);
      }
    } else if (tool === 'paint') {
      setIsPlaying(false);
      setAlgoResult(null);
      setStepIndex(0);
      setManualColors((prev) => {
        const next = { ...prev };
        if (next[vertexId] === selectedColor) delete next[vertexId];
        else next[vertexId] = selectedColor;
        return next;
      });
    } else if (tool === 'delete') {
      setIsPlaying(false);
      setAlgoResult(null);
      setStepIndex(0);
      setGraph((prev) => ({
        ...prev,
        name: 'Custom Graph',
        vertices: prev.vertices.filter((v) => v.id !== vertexId),
        edges: prev.edges.filter((edge) => edge.u !== vertexId && edge.v !== vertexId),
      }));
      setManualColors((prev) => {
        const next = { ...prev };
        delete next[vertexId];
        return next;
      });
    }
  };

  const handleEdgeClick = (e, edge) => {
    if (tool !== 'delete') return;
    e.stopPropagation();
    setIsPlaying(false);
    setAlgoResult(null);
    setStepIndex(0);
    const key = edgeKey(edge);
    setGraph((prev) => ({
      ...prev,
      name: 'Custom Graph',
      edges: prev.edges.filter((item) => edgeKey(item) !== key),
    }));
  };

  const handlePointerMove = (e) => {
    if (tool !== 'move' || draggingId === null) return;
    const { nx, ny } = getNormalizedCoords(e.clientX, e.clientY);
    setGraph((prev) => ({
      ...prev,
      vertices: prev.vertices.map((v) => (v.id === draggingId ? { ...v, nx, ny } : v)),
    }));
  };

  const handlePointerUp = () => setDraggingId(null);

  const vertexMap = new Map(graph.vertices.map((v) => [v.id, v]));
  const activeResult = algoResult || benchmarks[algorithm];

  return (
    <section id="visualizer" className="mx-auto max-w-7xl px-4 py-14 sm:px-6">
      <div className="mb-6 flex flex-wrap items-end justify-between gap-4">
        <div>
          <p className="font-mono text-xs font-bold uppercase tracking-widest text-cyan-600 dark:text-cyan-400">
            Interactive Workspace
          </p>
          <h2 className="mt-1 font-display text-3xl font-bold text-slate-900 dark:text-white">
            Graph Coloring Visualizer
          </h2>
          <p className="mt-1 text-sm text-slate-600 dark:text-slate-300">
            Active Graph: <span className="font-semibold text-cyan-600 dark:text-cyan-300">{graph.name}</span>
          </p>
        </div>

        <div className="flex flex-wrap gap-3">
          <StatBadge label="Vertices" value={graph.vertices.length} color="text-cyan-400" />
          <StatBadge label="Edges" value={graph.edges.length} color="text-violet-400" />
          <StatBadge label="Colors Used" value={colorsUsedCount} color="text-emerald-400" />
          <StatBadge
            label={conflicts.length === 0 ? 'Valid' : 'Conflicts'}
            value={conflicts.length}
            color={conflicts.length === 0 ? 'text-emerald-400' : 'text-rose-400'}
          />
        </div>
      </div>

      {conflicts.length > 0 && (
        <div className="mb-4 flex items-center gap-2 rounded-xl border border-rose-500/40 bg-rose-500/15 px-4 py-2.5 text-sm text-rose-500 dark:text-rose-300">
          <AlertTriangle className="h-4 w-4 shrink-0" />
          <span>{conflicts.length} adjacent conflict(s) detected in red! Connected vertices must have distinct colors.</span>
        </div>
      )}

      <div className="grid gap-6 lg:grid-cols-12">
        {/* Left: Interactive SVG Canvas + Tools */}
        <div className="space-y-4 lg:col-span-7">
          <div className="overflow-hidden rounded-2xl border border-cyan-500/30 bg-slate-950 shadow-2xl">
            <svg
              ref={svgRef}
              viewBox="0 0 800 500"
              onClick={handleSvgClick}
              onPointerMove={handlePointerMove}
              onPointerUp={handlePointerUp}
              onPointerLeave={handlePointerUp}
              className="h-[360px] w-full select-none sm:h-[430px]"
            >
              <defs>
                <pattern id="dotGrid" width="28" height="28" patternUnits="userSpaceOnUse">
                  <circle cx="14" cy="14" r="1.2" fill="rgba(56,189,248,0.16)" />
                </pattern>
              </defs>
              <rect width="800" height="500" fill="url(#dotGrid)" />

              {graph.edges.map((edge) => {
                const u = vertexMap.get(edge.u);
                const v = vertexMap.get(edge.v);
                if (!u || !v) return null;
                const key = edgeKey(edge);
                const isConflict = conflictKeys.has(key);
                const isChecking =
                  activeStep &&
                  activeStep.activeVertexId !== null &&
                  ((edge.u === activeStep.activeVertexId && activeStep.checkingVertexIds.includes(edge.v)) ||
                    (edge.v === activeStep.activeVertexId && activeStep.checkingVertexIds.includes(edge.u)));

                return (
                  <g key={key} onClick={(e) => handleEdgeClick(e, edge)} className={tool === 'delete' ? 'cursor-pointer' : ''}>
                    <line
                      x1={u.nx * 800}
                      y1={u.ny * 500}
                      x2={v.nx * 800}
                      y2={v.ny * 500}
                      stroke="transparent"
                      strokeWidth="16"
                    />
                    <line
                      x1={u.nx * 800}
                      y1={u.ny * 500}
                      x2={v.nx * 800}
                      y2={v.ny * 500}
                      stroke={isConflict ? '#FB7185' : isChecking ? '#22D3EE' : '#64748B'}
                      strokeWidth={isConflict ? 4.5 : isChecking ? 3.5 : 2.5}
                      strokeDasharray={isChecking && !isConflict ? '8 6' : undefined}
                      strokeLinecap="round"
                    />
                  </g>
                );
              })}

              {graph.vertices.map((v) => {
                const cx = v.nx * 800;
                const cy = v.ny * 500;
                const cIdx = displayedColors[v.id];
                const palette = cIdx !== undefined ? VERTEX_PALETTE[cIdx % VERTEX_PALETTE.length] : null;
                const isActive = activeStep?.activeVertexId === v.id;
                const isSelectedConnect = selectedConnectId === v.id;
                const isConflictNode =
                  activeStep?.conflictVertexIds?.includes(v.id) ||
                  conflicts.some((c) => c.u === v.id || c.v === v.id);

                return (
                  <g
                    key={v.id}
                    onClick={(e) => handleVertexClick(e, v.id)}
                    onPointerDown={(e) => {
                      if (tool === 'move') {
                        e.stopPropagation();
                        setDraggingId(v.id);
                      }
                    }}
                    className="cursor-pointer"
                  >
                    {(isActive || isSelectedConnect || isConflictNode) && (
                      <circle
                        cx={cx}
                        cy={cy}
                        r="30"
                        fill="none"
                        stroke={isConflictNode || (isActive && activeStep?.isBacktrack) ? '#FB7185' : isSelectedConnect ? '#22D3EE' : '#FBBF24'}
                        strokeWidth="3"
                      />
                    )}
                    <circle
                      cx={cx}
                      cy={cy}
                      r="22"
                      fill={palette ? palette.fill : '#253256'}
                      stroke="rgba(255,255,255,0.45)"
                      strokeWidth="2"
                    />
                    <text
                      x={cx}
                      y={cy}
                      textAnchor="middle"
                      dominantBaseline="central"
                      fill={palette ? palette.text : '#E2E8F0'}
                      fontSize="12"
                      fontWeight="700"
                      fontFamily="JetBrains Mono, monospace"
                    >
                      {v.label}
                    </text>
                    {palette && (
                      <text
                        x={cx}
                        y={cy + 34}
                        textAnchor="middle"
                        fill={palette.fill}
                        fontSize="11"
                        fontWeight="700"
                        fontFamily="JetBrains Mono, monospace"
                      >
                        {palette.shortLabel}
                      </text>
                    )}
                  </g>
                );
              })}
            </svg>
          </div>

          {/* Editor Tool Dock */}
          <div className="rounded-2xl border border-slate-200/80 bg-white/85 p-4 shadow-lg dark:border-cyan-500/20 dark:bg-slate-900/70">
            <div className="flex flex-wrap gap-2">
              {TOOLS.map((t) => {
                const Icon = t.icon;
                const active = tool === t.id;
                return (
                  <button
                    key={t.id}
                    type="button"
                    onClick={() => {
                      setTool(t.id);
                      setSelectedConnectId(null);
                    }}
                    className={`inline-flex items-center gap-1.5 rounded-xl px-3.5 py-2 text-xs font-semibold transition ${
                      active
                        ? 'bg-gradient-to-r from-cyan-500 to-violet-600 text-white shadow-md'
                        : 'border border-slate-300 text-slate-700 hover:bg-slate-100 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800'
                    }`}
                  >
                    <Icon className="h-4 w-4" />
                    {t.label}
                  </button>
                );
              })}
            </div>
            <p className="mt-2.5 text-xs text-slate-600 dark:text-slate-300">
              {tool === 'connect' && selectedConnectId !== null
                ? `Selected vertex ${vertexMap.get(selectedConnectId)?.label}. Click a second vertex to toggle an edge.`
                : TOOLS.find((t) => t.id === tool)?.hint}
            </p>

            {/* Manual Color Swatches */}
            <div className="mt-3 flex flex-wrap items-center gap-2">
              <span className="text-xs font-semibold text-slate-500 dark:text-slate-400">Colors:</span>
              {VERTEX_PALETTE.map((opt) => (
                <button
                  key={opt.index}
                  type="button"
                  onClick={() => {
                    setSelectedColor(opt.index);
                    setTool('paint');
                  }}
                  style={{ backgroundColor: opt.fill, color: opt.text }}
                  className={`h-8 w-8 rounded-full font-mono text-[11px] font-bold transition hover:scale-110 ${
                    tool === 'paint' && selectedColor === opt.index ? 'ring-2 ring-white ring-offset-2 ring-offset-slate-900' : ''
                  }`}
                >
                  {opt.shortLabel}
                </button>
              ))}
            </div>

            {/* Presets & Actions */}
            <div className="mt-4 flex flex-wrap gap-2 border-t border-slate-200 pt-3 dark:border-slate-800">
              {PRESET_GRAPHS.map((preset) => (
                <button
                  key={preset.name}
                  type="button"
                  onClick={() => {
                    setIsPlaying(false);
                    setAlgoResult(null);
                    setStepIndex(0);
                    setManualColors({});
                    setGraph(preset);
                  }}
                  className={`rounded-lg px-2.5 py-1.5 text-xs font-medium transition ${
                    graph.name === preset.name
                      ? 'bg-cyan-500/20 text-cyan-700 ring-1 ring-cyan-500 dark:text-cyan-300'
                      : 'bg-slate-100 text-slate-700 hover:bg-slate-200 dark:bg-slate-800 dark:text-slate-300'
                  }`}
                >
                  {preset.name}
                </button>
              ))}
            </div>

            <div className="mt-3 flex flex-wrap gap-2">
              <button
                type="button"
                onClick={onRandomGraph}
                className="inline-flex items-center gap-1.5 rounded-xl border border-cyan-500/35 bg-cyan-500/10 px-3.5 py-2 text-xs font-semibold text-cyan-700 dark:text-cyan-300"
              >
                <Shuffle className="h-3.5 w-3.5" /> Random Graph
              </button>
              <button
                type="button"
                onClick={onClearColors}
                className="inline-flex items-center gap-1.5 rounded-xl border border-slate-300 px-3.5 py-2 text-xs font-semibold text-slate-700 dark:border-slate-700 dark:text-slate-200"
              >
                <RotateCcw className="h-3.5 w-3.5" /> Clear Colors
              </button>
              <button
                type="button"
                onClick={onClearGraph}
                className="inline-flex items-center gap-1.5 rounded-xl border border-rose-500/35 bg-rose-500/10 px-3.5 py-2 text-xs font-semibold text-rose-600 dark:text-rose-300"
              >
                <Trash2 className="h-3.5 w-3.5" /> Clear Graph
              </button>
            </div>
          </div>
        </div>

        {/* Right: Algorithm Controls & Live Step Trace */}
        <div className="space-y-4 lg:col-span-5">
          <div className="rounded-2xl border border-violet-500/30 bg-white/85 p-5 shadow-lg dark:bg-slate-900/70">
            <p className="font-mono text-xs font-bold uppercase tracking-wider text-violet-600 dark:text-violet-400">
              Algorithm Controls
            </p>

            <div className="mt-3 grid grid-cols-3 gap-2">
              {[
                { id: 'greedy', label: 'Greedy' },
                { id: 'backtracking', label: 'Backtrack' },
                { id: 'welsh_powell', label: 'Welsh-Powell' },
              ].map((a) => (
                <button
                  key={a.id}
                  type="button"
                  onClick={() => {
                    setIsPlaying(false);
                    setAlgorithm(a.id);
                    setAlgoResult(null);
                    setStepIndex(0);
                  }}
                  className={`rounded-xl px-3 py-2 text-xs font-semibold transition ${
                    algorithm === a.id
                      ? 'bg-gradient-to-r from-violet-600 to-cyan-500 text-white shadow'
                      : 'border border-slate-300 text-slate-700 dark:border-slate-700 dark:text-slate-200'
                  }`}
                >
                  {a.label}
                </button>
              ))}
            </div>

            {algorithm === 'backtracking' && (
              <div className="mt-4 flex items-center justify-between rounded-xl border border-slate-200 bg-slate-100/80 px-3.5 py-2.5 dark:border-slate-800 dark:bg-slate-950/70">
                <div>
                  <p className="text-xs font-semibold text-slate-800 dark:text-white">Max Colors (m)</p>
                  <p className={`text-xs ${benchmarks.backtracking?.success ? 'text-emerald-500' : 'text-rose-400'}`}>
                    {benchmarks.backtracking?.success ? `Valid ${maxColors}-coloring possible ✓` : `Impossible with ${maxColors} colors ✗`}
                  </p>
                </div>
                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    onClick={() => {
                      setIsPlaying(false);
                      setAlgoResult(null);
                      setStepIndex(0);
                      setMaxColors((m) => Math.max(1, m - 1));
                    }}
                    className="h-8 w-8 rounded-lg bg-slate-200 font-bold dark:bg-slate-800"
                  >
                    -
                  </button>
                  <span className="w-6 text-center font-mono font-bold">{maxColors}</span>
                  <button
                    type="button"
                    onClick={() => {
                      setIsPlaying(false);
                      setAlgoResult(null);
                      setStepIndex(0);
                      setMaxColors((m) => Math.min(8, m + 1));
                    }}
                    className="h-8 w-8 rounded-lg bg-slate-200 font-bold dark:bg-slate-800"
                  >
                    +
                  </button>
                </div>
              </div>
            )}

            <div className="mt-4 flex items-center justify-between gap-2">
              <button
                type="button"
                onClick={onClearColors}
                title="Reset"
                className="rounded-xl border border-slate-300 p-2.5 text-slate-700 dark:border-slate-700 dark:text-slate-200"
              >
                <RotateCcw className="h-4 w-4" />
              </button>
              <button
                type="button"
                onClick={() => {
                  setIsPlaying(false);
                  if (!algoResult) onRunAlgorithm(false);
                  setStepIndex((i) => Math.max(0, i - 1));
                }}
                disabled={stepIndex <= 0}
                title="Previous Step"
                className="rounded-xl border border-slate-300 p-2.5 text-slate-700 disabled:opacity-40 dark:border-slate-700 dark:text-slate-200"
              >
                <SkipBack className="h-4 w-4" />
              </button>
              <button
                type="button"
                onClick={() => {
                  if (isPlaying) {
                    setIsPlaying(false);
                  } else {
                    onRunAlgorithm(true);
                  }
                }}
                className="inline-flex flex-1 items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-cyan-500 to-violet-600 px-4 py-2.5 text-sm font-semibold text-white shadow-lg"
              >
                {isPlaying ? <Pause className="h-4 w-4" /> : <Play className="h-4 w-4" />}
                {isPlaying ? 'Pause' : algoResult ? 'Play' : 'Run'}
              </button>
              <button
                type="button"
                onClick={() => {
                  setIsPlaying(false);
                  const res = algoResult || onRunAlgorithm(false);
                  if (res) setStepIndex((i) => Math.min(res.steps.length - 1, i + 1));
                }}
                title="Next Step"
                className="rounded-xl border border-slate-300 p-2.5 text-slate-700 dark:border-slate-700 dark:text-slate-200"
              >
                <SkipForward className="h-4 w-4" />
              </button>
              <button
                type="button"
                onClick={() => {
                  setIsPlaying(false);
                  const res = algoResult || onRunAlgorithm(false);
                  if (res) setStepIndex(res.steps.length - 1);
                }}
                title="Jump to End"
                className="rounded-xl border border-slate-300 p-2.5 text-slate-700 dark:border-slate-700 dark:text-slate-200"
              >
                <FastForward className="h-4 w-4" />
              </button>
            </div>

            {algoResult && (
              <div className="mt-3">
                <div className="flex justify-between font-mono text-xs text-cyan-600 dark:text-cyan-400">
                  <span>Step {stepIndex + 1} / {algoResult.steps.length}</span>
                  <span>{Math.round(((stepIndex + 1) / algoResult.steps.length) * 100)}%</span>
                </div>
                <div className="mt-1.5 h-2 overflow-hidden rounded-full bg-slate-200 dark:bg-slate-800">
                  <div
                    className="h-full bg-gradient-to-r from-cyan-400 to-violet-500 transition-all"
                    style={{ width: `${((stepIndex + 1) / algoResult.steps.length) * 100}%` }}
                  />
                </div>
              </div>
            )}
          </div>

          {/* Step Explanation & Result Summary */}
          <div className="rounded-2xl border border-slate-200/80 bg-white/85 p-5 shadow-lg dark:border-cyan-500/20 dark:bg-slate-900/70">
            <p className="font-mono text-xs font-bold uppercase tracking-wider text-cyan-600 dark:text-cyan-400">
              Step Trace & Result Explanation
            </p>

            {activeStep ? (
              <div className={`mt-3 rounded-xl border p-3.5 ${activeStep.isBacktrack ? 'border-rose-500/40 bg-rose-500/10' : 'border-cyan-500/40 bg-cyan-500/10'}`}>
                <p className={`text-sm font-bold ${activeStep.isBacktrack ? 'text-rose-400' : 'text-cyan-600 dark:text-cyan-300'}`}>
                  {activeStep.title}
                </p>
                <p className="mt-1 text-sm text-slate-700 dark:text-slate-200">{activeStep.description}</p>
              </div>
            ) : (
              <p className="mt-3 text-sm text-slate-600 dark:text-slate-300">
                Press <strong>Run</strong> or <strong>Next Step</strong> to step through vertex coloring decisions.
              </p>
            )}

            {activeStep?.sortedDegrees?.length > 0 && (
              <div className="mt-3">
                <p className="text-xs font-semibold text-slate-500 dark:text-slate-400">Welsh-Powell Degree Order:</p>
                <div className="mt-1.5 flex flex-wrap gap-1.5">
                  {activeStep.sortedDegrees.map((d) => {
                    const col = activeStep.colors[d.id];
                    const pal = col !== undefined ? VERTEX_PALETTE[col] : null;
                    return (
                      <span
                        key={d.id}
                        style={pal ? { backgroundColor: pal.fill, color: pal.text } : undefined}
                        className={`rounded-md px-2 py-0.5 font-mono text-xs font-semibold ${
                          pal ? '' : 'bg-slate-200 text-slate-800 dark:bg-slate-800 dark:text-slate-200'
                        }`}
                      >
                        {d.label}(d={d.deg})
                      </span>
                    );
                  })}
                </div>
              </div>
            )}

            {activeResult && (
              <div className="mt-4 border-t border-slate-200 pt-3 dark:border-slate-800">
                <p className="text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-slate-400">
                  Algorithm Result
                </p>
                <p className="mt-1 text-sm text-slate-700 dark:text-slate-300">
                  {activeResult.summaryExplanation}
                </p>
                <div className="mt-3 grid grid-cols-3 gap-2">
                  {['greedy', 'backtracking', 'welsh_powell'].map((key) => {
                    const b = benchmarks[key];
                    return (
                      <div key={key} className="rounded-xl border border-slate-200 bg-slate-50 p-2 text-center dark:border-slate-800 dark:bg-slate-950/70">
                        <p className="font-mono text-[11px] font-bold text-cyan-600 dark:text-cyan-400">
                          {b?.success ? `${b.colorsUsed} colors` : `No (m=${maxColors})`}
                        </p>
                        <p className="text-[11px] text-slate-500 capitalize">{key.replace('_', '-')}</p>
                      </div>
                    );
                  })}
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </section>
  );
}

function StatBadge({ label, value, color }) {
  return (
    <div className="rounded-xl border border-slate-200/80 bg-white/80 px-3.5 py-2 text-center shadow dark:border-cyan-500/20 dark:bg-slate-900/70">
      <div className={`font-mono text-lg font-bold ${color}`}>{value}</div>
      <div className="font-mono text-[11px] text-slate-500 dark:text-slate-400">{label}</div>
    </div>
  );
}
