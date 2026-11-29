export const VERTEX_PALETTE = [
  { index: 0, name: 'Cyan', shortLabel: 'C1', fill: '#06B6D4', text: '#042F2E' },
  { index: 1, name: 'Violet', shortLabel: 'C2', fill: '#8B5CF6', text: '#FFFFFF' },
  { index: 2, name: 'Coral', shortLabel: 'C3', fill: '#F43F5E', text: '#FFFFFF' },
  { index: 3, name: 'Emerald', shortLabel: 'C4', fill: '#10B981', text: '#022C22' },
  { index: 4, name: 'Amber', shortLabel: 'C5', fill: '#F59E0B', text: '#271700' },
  { index: 5, name: 'Magenta', shortLabel: 'C6', fill: '#EC4899', text: '#FFFFFF' },
  { index: 6, name: 'Cobalt', shortLabel: 'C7', fill: '#3B82F6', text: '#FFFFFF' },
  { index: 7, name: 'Lime', shortLabel: 'C8', fill: '#84CC16', text: '#1A2E05' },
];

export function normalizeEdge(a, b) {
  return a <= b ? { u: a, v: b } : { u: b, v: a };
}

export function edgeKey(edge) {
  return `${Math.min(edge.u, edge.v)}-${Math.max(edge.u, edge.v)}`;
}

export function neighborsOf(graph, vertexId) {
  const res = [];
  for (const edge of graph.edges) {
    if (edge.u === vertexId) res.push(edge.v);
    else if (edge.v === vertexId) res.push(edge.u);
  }
  return res.sort((a, b) => a - b);
}

export function degreeOf(graph, vertexId) {
  return graph.edges.reduce(
    (acc, e) => (e.u === vertexId || e.v === vertexId ? acc + 1 : acc),
    0
  );
}

export function findConflicts(graph, colors) {
  return graph.edges.filter((edge) => {
    const cu = colors[edge.u];
    const cv = colors[edge.v];
    return cu !== undefined && cv !== undefined && cu === cv;
  });
}

function labelOf(graph, id) {
  return graph.vertices.find((v) => v.id === id)?.label ?? `V${id}`;
}

export function runGreedyColoring(graph) {
  if (!graph.vertices.length) {
    return {
      algorithm: 'greedy',
      steps: [
        {
          stepIndex: 0,
          title: 'Empty Graph',
          description: 'Click on the canvas to add vertices or load a sample graph.',
          activeVertexId: null,
          checkingVertexIds: [],
          conflictVertexIds: [],
          colors: {},
          isBacktrack: false,
          sortedDegrees: [],
        },
      ],
      finalColors: {},
      colorsUsed: 0,
      success: true,
      summaryExplanation: 'No vertices to color.',
      operationCount: 0,
    };
  }

  const ordered = [...graph.vertices].sort((a, b) => a.id - b.id);
  const assigned = {};
  const steps = [
    {
      stepIndex: 0,
      title: 'Initialize Greedy Coloring',
      description: `Vertices will be processed in sequential order: ${ordered.map((v) => v.label).join(', ')}.`,
      activeVertexId: null,
      checkingVertexIds: [],
      conflictVertexIds: [],
      colors: {},
      isBacktrack: false,
      sortedDegrees: [],
    },
  ];
  let ops = 0;

  for (const vertex of ordered) {
    const neighbors = neighborsOf(graph, vertex.id);
    const coloredNeighbors = neighbors.filter((n) => assigned[n] !== undefined);
    const usedSet = new Set(coloredNeighbors.map((n) => assigned[n]));
    ops += neighbors.length + 1;

    const neighborSummary = coloredNeighbors.length
      ? coloredNeighbors.map((n) => `${labelOf(graph, n)}=C${assigned[n] + 1}`).join(', ')
      : 'no neighbors colored yet';

    steps.push({
      stepIndex: steps.length,
      title: `Inspect ${vertex.label}`,
      description: `Checking neighbors of ${vertex.label}: ${neighborSummary}.`,
      activeVertexId: vertex.id,
      checkingVertexIds: coloredNeighbors,
      conflictVertexIds: [],
      colors: { ...assigned },
      isBacktrack: false,
      sortedDegrees: [],
    });

    let color = 0;
    while (usedSet.has(color)) color++;
    assigned[vertex.id] = color;

    steps.push({
      stepIndex: steps.length,
      title: `Assign C${color + 1} to ${vertex.label}`,
      description: `Smallest non-conflicting color for ${vertex.label} is C${color + 1}.`,
      activeVertexId: vertex.id,
      checkingVertexIds: coloredNeighbors,
      conflictVertexIds: [],
      colors: { ...assigned },
      isBacktrack: false,
      sortedDegrees: [],
    });
  }

  const colorsUsed = new Set(Object.values(assigned)).size;
  steps.push({
    stepIndex: steps.length,
    title: 'Greedy Coloring Complete',
    description: `Colored all ${ordered.length} vertices with 0 conflicts using ${colorsUsed} color${colorsUsed === 1 ? '' : 's'}.`,
    activeVertexId: null,
    checkingVertexIds: [],
    conflictVertexIds: [],
    colors: { ...assigned },
    isBacktrack: false,
    sortedDegrees: [],
  });

  return {
    algorithm: 'greedy',
    steps,
    finalColors: { ...assigned },
    colorsUsed,
    success: true,
    summaryExplanation: `Greedy Coloring processed vertices in fixed ID order and assigned the lowest unused neighbor color at each step, finishing in ${colorsUsed} color${colorsUsed === 1 ? '' : 's'} (${ops} checks).`,
    operationCount: ops,
  };
}

export function runBacktrackingColoring(graph, maxColors = 3) {
  const safeMax = Math.max(1, Math.min(8, maxColors));
  if (!graph.vertices.length) {
    return {
      algorithm: 'backtracking',
      steps: [
        {
          stepIndex: 0,
          title: 'Empty Graph',
          description: `Add vertices to test ${safeMax}-Coloring with Backtracking.`,
          activeVertexId: null,
          checkingVertexIds: [],
          conflictVertexIds: [],
          colors: {},
          isBacktrack: false,
          sortedDegrees: [],
        },
      ],
      finalColors: {},
      colorsUsed: 0,
      success: true,
      maxColorsRequested: safeMax,
      summaryExplanation: 'No vertices to color.',
      operationCount: 0,
    };
  }

  const ordered = [...graph.vertices].sort((a, b) => a.id - b.id);
  const assigned = {};
  const steps = [
    {
      stepIndex: 0,
      title: `Initialize ${safeMax}-Coloring Search`,
      description: `Backtracking searches for a valid coloring using at most ${safeMax} color${safeMax === 1 ? '' : 's'} (C1..C${safeMax}).`,
      activeVertexId: null,
      checkingVertexIds: [],
      conflictVertexIds: [],
      colors: {},
      isBacktrack: false,
      sortedDegrees: [],
    },
  ];
  const MAX_STEPS = 220;
  let ops = 0;
  let aborted = false;

  function solve(idx) {
    if (idx === ordered.length) return true;
    if (ops > 60000) {
      aborted = true;
      return false;
    }

    const vertex = ordered[idx];
    const neighbors = neighborsOf(graph, vertex.id);

    for (let c = 0; c < safeMax; c++) {
      ops++;
      const conflicts = neighbors.filter((n) => assigned[n] === c);

      if (conflicts.length === 0) {
        assigned[vertex.id] = c;
        if (steps.length < MAX_STEPS) {
          steps.push({
            stepIndex: steps.length,
            title: `Try C${c + 1} on ${vertex.label}`,
            description: `Color C${c + 1} is valid for ${vertex.label}. Recursing to next vertex.`,
            activeVertexId: vertex.id,
            checkingVertexIds: neighbors,
            conflictVertexIds: [],
            colors: { ...assigned },
            isBacktrack: false,
            sortedDegrees: [],
          });
        }

        if (solve(idx + 1)) return true;

        delete assigned[vertex.id];
        if (steps.length < MAX_STEPS) {
          steps.push({
            stepIndex: steps.length,
            title: `Backtrack from ${vertex.label}`,
            description: `Downstream branch failed with ${vertex.label}=C${c + 1}. Reverting ${vertex.label}.`,
            activeVertexId: vertex.id,
            checkingVertexIds: [],
            conflictVertexIds: [],
            colors: { ...assigned },
            isBacktrack: true,
            sortedDegrees: [],
          });
        }
      } else if (steps.length < MAX_STEPS) {
        steps.push({
          stepIndex: steps.length,
          title: `Conflict at ${vertex.label} with C${c + 1}`,
          description: `Neighbor(s) ${conflicts.map((n) => labelOf(graph, n)).join(', ')} already use C${c + 1}.`,
          activeVertexId: vertex.id,
          checkingVertexIds: [],
          conflictVertexIds: conflicts,
          colors: { ...assigned },
          isBacktrack: true,
          sortedDegrees: [],
        });
      }
    }
    return false;
  }

  const solved = solve(0);
  const colorsUsed = solved ? new Set(Object.values(assigned)).size : 0;

  steps.push({
    stepIndex: steps.length,
    title: solved
      ? `Valid ${safeMax}-Coloring Found!`
      : aborted
        ? 'Search Limit Reached'
        : `No Valid ${safeMax}-Coloring Possible`,
    description: solved
      ? `Backtracking succeeded using ${colorsUsed} color${colorsUsed === 1 ? '' : 's'} (limit m=${safeMax}).`
      : `Exhausted possibilities: this graph requires more than ${safeMax} color${safeMax === 1 ? '' : 's'}.`,
    activeVertexId: null,
    checkingVertexIds: [],
    conflictVertexIds: [],
    colors: solved ? { ...assigned } : {},
    isBacktrack: !solved,
    sortedDegrees: [],
  });

  return {
    algorithm: 'backtracking',
    steps,
    finalColors: solved ? { ...assigned } : {},
    colorsUsed,
    success: solved,
    maxColorsRequested: safeMax,
    summaryExplanation: solved
      ? `Backtracking confirmed a valid coloring within m=${safeMax}, using ${colorsUsed} color${colorsUsed === 1 ? '' : 's'} (${ops} checks).`
      : `Backtracking proved m=${safeMax} color${safeMax === 1 ? ' is' : 's are'} insufficient (χ(G) > ${safeMax}). Increase Max Colors to solve.`,
    operationCount: ops,
  };
}

export function runWelshPowellColoring(graph) {
  if (!graph.vertices.length) {
    return {
      algorithm: 'welsh_powell',
      steps: [
        {
          stepIndex: 0,
          title: 'Empty Graph',
          description: 'Add vertices or load a preset to run Welsh-Powell.',
          activeVertexId: null,
          checkingVertexIds: [],
          conflictVertexIds: [],
          colors: {},
          isBacktrack: false,
          sortedDegrees: [],
        },
      ],
      finalColors: {},
      colorsUsed: 0,
      success: true,
      summaryExplanation: 'No vertices to color.',
      operationCount: 0,
    };
  }

  const sorted = graph.vertices
    .map((v) => ({ vertex: v, deg: degreeOf(graph, v.id) }))
    .sort((a, b) => b.deg - a.deg || a.vertex.id - b.vertex.id);

  const sortedDegrees = sorted.map((item) => ({
    id: item.vertex.id,
    label: item.vertex.label,
    deg: item.deg,
  }));

  const assigned = {};
  const steps = [
    {
      stepIndex: 0,
      title: 'Sort Vertices by Degree (Descending)',
      description: `Degree order: ${sorted.map((s) => `${s.vertex.label}(${s.deg})`).join(' > ')}.`,
      activeVertexId: null,
      checkingVertexIds: [],
      conflictVertexIds: [],
      colors: {},
      isBacktrack: false,
      sortedDegrees,
    },
  ];
  let ops = sorted.length;
  let colorIdx = 0;

  while (Object.keys(assigned).length < sorted.length) {
    const first = sorted.find((s) => assigned[s.vertex.id] === undefined).vertex;
    assigned[first.id] = colorIdx;
    const wave = [first.id];
    ops++;

    steps.push({
      stepIndex: steps.length,
      title: `Start Wave C${colorIdx + 1} at ${first.label}`,
      description: `${first.label} (deg ${degreeOf(graph, first.id)}) is the highest-degree uncolored vertex. Assigned C${colorIdx + 1}.`,
      activeVertexId: first.id,
      checkingVertexIds: [],
      conflictVertexIds: [],
      colors: { ...assigned },
      isBacktrack: false,
      sortedDegrees,
    });

    for (const item of sorted) {
      const candidate = item.vertex;
      if (assigned[candidate.id] !== undefined) continue;
      ops++;
      const neighbors = neighborsOf(graph, candidate.id);
      const conflicts = neighbors.filter((n) => assigned[n] === colorIdx);

      if (conflicts.length === 0) {
        assigned[candidate.id] = colorIdx;
        wave.push(candidate.id);
        steps.push({
          stepIndex: steps.length,
          title: `Wave C${colorIdx + 1} → ${candidate.label}`,
          description: `${candidate.label} (deg ${item.deg}) is not adjacent to any C${colorIdx + 1} node. Assigned C${colorIdx + 1}.`,
          activeVertexId: candidate.id,
          checkingVertexIds: wave.slice(0, -1),
          conflictVertexIds: [],
          colors: { ...assigned },
          isBacktrack: false,
          sortedDegrees,
        });
      } else {
        steps.push({
          stepIndex: steps.length,
          title: `Skip ${candidate.label} for C${colorIdx + 1}`,
          description: `${candidate.label} connects to ${conflicts.map((n) => labelOf(graph, n)).join(', ')} (already C${colorIdx + 1}).`,
          activeVertexId: candidate.id,
          checkingVertexIds: [],
          conflictVertexIds: conflicts,
          colors: { ...assigned },
          isBacktrack: false,
          sortedDegrees,
        });
      }
    }
    colorIdx++;
  }

  const colorsUsed = new Set(Object.values(assigned)).size;
  steps.push({
    stepIndex: steps.length,
    title: 'Welsh-Powell Complete',
    description: `Colored all ${sorted.length} vertices with 0 conflicts using ${colorsUsed} color${colorsUsed === 1 ? '' : 's'}.`,
    activeVertexId: null,
    checkingVertexIds: [],
    conflictVertexIds: [],
    colors: { ...assigned },
    isBacktrack: false,
    sortedDegrees,
  });

  return {
    algorithm: 'welsh_powell',
    steps,
    finalColors: { ...assigned },
    colorsUsed,
    success: true,
    summaryExplanation: `Welsh-Powell sorted vertices by highest degree first and colored independent sets in waves, finishing in ${colorsUsed} color${colorsUsed === 1 ? '' : 's'}.`,
    operationCount: ops,
  };
}

export function generateRandomGraph(count = 7) {
  const n = Math.max(4, Math.min(9, count));
  const vertices = Array.from({ length: n }, (_, i) => {
    const angle = (2 * Math.PI * i) / n - Math.PI / 2;
    const radius = 0.28 + (Math.random() - 0.5) * 0.08;
    return {
      id: i,
      label: `V${i}`,
      nx: Math.max(0.14, Math.min(0.86, 0.5 + radius * Math.cos(angle))),
      ny: Math.max(0.16, Math.min(0.84, 0.5 + radius * Math.sin(angle))),
    };
  });

  const edgeMap = new Map();
  for (let i = 1; i < n; i++) {
    const p = Math.floor(Math.random() * i);
    const e = normalizeEdge(p, i);
    edgeMap.set(edgeKey(e), e);
  }
  for (let i = 0; i < n; i++) {
    for (let j = i + 1; j < n; j++) {
      if (Math.random() < 0.34) {
        const e = normalizeEdge(i, j);
        edgeMap.set(edgeKey(e), e);
      }
    }
  }

  return {
    name: `Random Graph (${n} Nodes)`,
    description: `Connected random graph with ${n} vertices and ${edgeMap.size} edges.`,
    vertices,
    edges: Array.from(edgeMap.values()),
  };
}

export const PRESET_GRAPHS = [
  {
    name: 'Bipartite Trap (6V)',
    description: 'Greedy (V0..V5) uses 3 colors, while Welsh-Powell finds the optimal 2-coloring!',
    vertices: [
      { id: 0, label: 'V0', nx: 0.20, ny: 0.22 },
      { id: 1, label: 'V1', nx: 0.80, ny: 0.22 },
      { id: 2, label: 'V2', nx: 0.34, ny: 0.50 },
      { id: 3, label: 'V3', nx: 0.66, ny: 0.50 },
      { id: 4, label: 'V4', nx: 0.20, ny: 0.78 },
      { id: 5, label: 'V5', nx: 0.80, ny: 0.78 },
    ],
    edges: [
      { u: 0, v: 3 }, { u: 0, v: 5 },
      { u: 1, v: 2 }, { u: 1, v: 4 },
      { u: 2, v: 3 }, { u: 2, v: 5 },
      { u: 3, v: 4 },
    ],
  },
  {
    name: 'Triangle (K3)',
    description: 'Complete graph of 3 vertices. Chromatic number χ(K3) = 3.',
    vertices: [
      { id: 0, label: 'V0', nx: 0.50, ny: 0.22 },
      { id: 1, label: 'V1', nx: 0.25, ny: 0.75 },
      { id: 2, label: 'V2', nx: 0.75, ny: 0.75 },
    ],
    edges: [{ u: 0, v: 1 }, { u: 1, v: 2 }, { u: 0, v: 2 }],
  },
  {
    name: 'Cycle C4',
    description: 'Even cycle of 4 vertices. Bipartite with χ(C4) = 2.',
    vertices: [
      { id: 0, label: 'V0', nx: 0.28, ny: 0.26 },
      { id: 1, label: 'V1', nx: 0.72, ny: 0.26 },
      { id: 2, label: 'V2', nx: 0.72, ny: 0.74 },
      { id: 3, label: 'V3', nx: 0.28, ny: 0.74 },
    ],
    edges: [{ u: 0, v: 1 }, { u: 1, v: 2 }, { u: 2, v: 3 }, { u: 0, v: 3 }],
  },
  {
    name: 'Wheel (W5)',
    description: 'Central hub connected to an outer 5-cycle. Odd outer cycle forces χ(W5) = 4.',
    vertices: [
      { id: 0, label: 'Hub', nx: 0.50, ny: 0.50 },
      ...[1, 2, 3, 4, 5].map((i) => {
        const a = (2 * Math.PI * (i - 1)) / 5 - Math.PI / 2;
        return { id: i, label: `V${i}`, nx: 0.5 + 0.34 * Math.cos(a), ny: 0.5 + 0.34 * Math.sin(a) };
      }),
    ],
    edges: [
      { u: 0, v: 1 }, { u: 0, v: 2 }, { u: 0, v: 3 }, { u: 0, v: 4 }, { u: 0, v: 5 },
      { u: 1, v: 2 }, { u: 2, v: 3 }, { u: 3, v: 4 }, { u: 4, v: 5 }, { u: 1, v: 5 },
    ],
  },
  {
    name: 'Complete (K5)',
    description: 'Every vertex connects to every other vertex (χ = 5).',
    vertices: [0, 1, 2, 3, 4].map((i) => {
      const a = (2 * Math.PI * i) / 5 - Math.PI / 2;
      return { id: i, label: `V${i}`, nx: 0.5 + 0.33 * Math.cos(a), ny: 0.52 + 0.33 * Math.sin(a) };
    }),
    edges: [
      { u: 0, v: 1 }, { u: 0, v: 2 }, { u: 0, v: 3 }, { u: 0, v: 4 },
      { u: 1, v: 2 }, { u: 1, v: 3 }, { u: 1, v: 4 },
      { u: 2, v: 3 }, { u: 2, v: 4 }, { u: 3, v: 4 },
    ],
  },
  {
    name: 'Petersen (10V)',
    description: 'Famous 3-regular graph with 10 vertices, 15 edges, and χ = 3.',
    vertices: [
      ...[0, 1, 2, 3, 4].map((i) => {
        const a = (2 * Math.PI * i) / 5 - Math.PI / 2;
        return { id: i, label: `O${i}`, nx: 0.5 + 0.38 * Math.cos(a), ny: 0.5 + 0.38 * Math.sin(a) };
      }),
      ...[0, 1, 2, 3, 4].map((i) => {
        const a = (2 * Math.PI * i) / 5 - Math.PI / 2;
        return { id: i + 5, label: `I${i}`, nx: 0.5 + 0.18 * Math.cos(a), ny: 0.5 + 0.18 * Math.sin(a) };
      }),
    ],
    edges: [
      { u: 0, v: 1 }, { u: 1, v: 2 }, { u: 2, v: 3 }, { u: 3, v: 4 }, { u: 0, v: 4 },
      { u: 0, v: 5 }, { u: 1, v: 6 }, { u: 2, v: 7 }, { u: 3, v: 8 }, { u: 4, v: 9 },
      { u: 5, v: 7 }, { u: 7, v: 9 }, { u: 6, v: 9 }, { u: 6, v: 8 }, { u: 5, v: 8 },
    ],
  },
];

export const APPLICATIONS_DATA = [
  {
    id: 'timetable',
    title: 'Timetable Scheduling',
    subtitle: 'Conflict-free university course slots',
    verticesMeaning: 'Courses / Classes (DSA, DBMS, AI, OS)',
    edgesMeaning: 'Shared students or shared faculty member',
    colorsMeaning: 'Distinct non-overlapping time slots',
    description:
      'If two courses share students or an instructor, an edge links them so the coloring algorithm places them in different time slots with zero timetable clashes.',
    graph: {
      name: 'Timetable (6 Courses)',
      description: 'Courses = Vertices, Student/Faculty overlaps = Edges, Time Slots = Colors.',
      vertices: [
        { id: 0, label: 'DSA', nx: 0.22, ny: 0.25 },
        { id: 1, label: 'DBMS', nx: 0.52, ny: 0.20 },
        { id: 2, label: 'OS', nx: 0.80, ny: 0.28 },
        { id: 3, label: 'AI', nx: 0.25, ny: 0.72 },
        { id: 4, label: 'CN', nx: 0.54, ny: 0.76 },
        { id: 5, label: 'ML', nx: 0.80, ny: 0.68 },
      ],
      edges: [
        { u: 0, v: 1 }, { u: 0, v: 3 }, { u: 1, v: 2 }, { u: 1, v: 4 },
        { u: 2, v: 5 }, { u: 3, v: 4 }, { u: 4, v: 5 }, { u: 1, v: 3 },
      ],
    },
  },
  {
    id: 'map',
    title: 'Map Coloring',
    subtitle: 'Four Color Theorem in cartography',
    verticesMeaning: 'Countries, states, or geographic regions',
    edgesMeaning: 'Shared border between two regions',
    colorsMeaning: 'Distinct fill colors so bordering regions stand out',
    description:
      'Any planar geographic map can be colored using at most 4 colors! Each region is modeled as a vertex and every shared border becomes an edge.',
    graph: {
      name: 'Map (5 Regions)',
      description: 'Regions = Vertices, Borders = Edges, Map Fills = Colors.',
      vertices: [
        { id: 0, label: 'North', nx: 0.50, ny: 0.18 },
        { id: 1, label: 'West', nx: 0.20, ny: 0.48 },
        { id: 2, label: 'Center', nx: 0.50, ny: 0.50 },
        { id: 3, label: 'East', nx: 0.80, ny: 0.48 },
        { id: 4, label: 'South', nx: 0.50, ny: 0.82 },
      ],
      edges: [
        { u: 0, v: 1 }, { u: 0, v: 2 }, { u: 0, v: 3 },
        { u: 1, v: 2 }, { u: 2, v: 3 },
        { u: 1, v: 4 }, { u: 2, v: 4 }, { u: 3, v: 4 },
      ],
    },
  },
  {
    id: 'register',
    title: 'Register Allocation in Compilers',
    subtitle: "Chaitin's algorithm for fast CPU code",
    verticesMeaning: 'Program variables inside a function',
    edgesMeaning: 'Overlapping live ranges (needed simultaneously)',
    colorsMeaning: 'Hardware CPU registers (R1, R2, R3...)',
    description:
      'Compilers construct an interference graph of live variables. Non-interfering variables reuse the same fast CPU register instead of spilling to RAM.',
    graph: {
      name: 'Registers (6 Vars)',
      description: 'Variables = Vertices, Live overlap = Edges, Registers = Colors.',
      vertices: [
        { id: 0, label: 'x', nx: 0.25, ny: 0.26 },
        { id: 1, label: 'y', nx: 0.52, ny: 0.22 },
        { id: 2, label: 'z', nx: 0.78, ny: 0.34 },
        { id: 3, label: 'tmp', nx: 0.26, ny: 0.72 },
        { id: 4, label: 'sum', nx: 0.55, ny: 0.76 },
        { id: 5, label: 'idx', nx: 0.78, ny: 0.68 },
      ],
      edges: [
        { u: 0, v: 1 }, { u: 0, v: 3 }, { u: 1, v: 2 }, { u: 1, v: 3 },
        { u: 1, v: 4 }, { u: 2, v: 4 }, { u: 2, v: 5 }, { u: 4, v: 5 },
      ],
    },
  },
  {
    id: 'exam',
    title: 'Exam Scheduling',
    subtitle: 'Minimum exam sessions with zero clashes',
    verticesMeaning: 'Final examination subjects',
    edgesMeaning: 'At least one student enrolled in both exams',
    colorsMeaning: 'Exam days or sessions',
    description:
      'The chromatic number χ(G) gives the exact minimum number of exam sessions required so no student ever has two exams scheduled at the same hour.',
    graph: {
      name: 'Exams (6 Subjects)',
      description: 'Subjects = Vertices, Shared students = Edges, Exam Days = Colors.',
      vertices: [
        { id: 0, label: 'Math', nx: 0.24, ny: 0.26 },
        { id: 1, label: 'Phys', nx: 0.52, ny: 0.22 },
        { id: 2, label: 'Chem', nx: 0.78, ny: 0.30 },
        { id: 3, label: 'Bio', nx: 0.24, ny: 0.72 },
        { id: 4, label: 'CS', nx: 0.54, ny: 0.76 },
        { id: 5, label: 'Stat', nx: 0.78, ny: 0.70 },
      ],
      edges: [
        { u: 0, v: 1 }, { u: 0, v: 4 }, { u: 0, v: 5 }, { u: 1, v: 2 },
        { u: 1, v: 3 }, { u: 2, v: 3 }, { u: 3, v: 4 }, { u: 4, v: 5 },
      ],
    },
  },
  {
    id: 'frequency',
    title: 'Frequency Assignment in Networks',
    subtitle: 'Interference-free cellular & Wi-Fi bands',
    verticesMeaning: 'Radio transmitters or cellular towers',
    edgesMeaning: 'Overlapping signal coverage zones',
    colorsMeaning: 'Distinct radio frequencies / channels',
    description:
      'Adjacent cell towers cannot broadcast on the same frequency without signal interference. Graph coloring minimizes spectrum bandwidth cost.',
    graph: {
      name: 'Towers (6 Nodes)',
      description: 'Towers = Vertices, Signal overlap = Edges, Frequencies = Colors.',
      vertices: [
        { id: 0, label: 'T0', nx: 0.22, ny: 0.32 },
        { id: 1, label: 'T1', nx: 0.50, ny: 0.20 },
        { id: 2, label: 'T2', nx: 0.78, ny: 0.34 },
        { id: 3, label: 'T3', nx: 0.34, ny: 0.66 },
        { id: 4, label: 'T4', nx: 0.64, ny: 0.66 },
        { id: 5, label: 'T5', nx: 0.50, ny: 0.85 },
      ],
      edges: [
        { u: 0, v: 1 }, { u: 0, v: 3 }, { u: 1, v: 2 }, { u: 1, v: 3 },
        { u: 1, v: 4 }, { u: 2, v: 4 }, { u: 3, v: 4 }, { u: 3, v: 5 }, { u: 4, v: 5 },
      ],
    },
  },
];

export const QUIZ_QUESTIONS = [
  {
    id: 1,
    question: 'What is the primary rule of proper Vertex Coloring in a graph?',
    options: [
      'Every vertex must have a unique color',
      'No two adjacent vertices may share the same color',
      'Edges must be colored differently from vertices',
      'All vertices of even degree must have the same color',
    ],
    correctIndex: 1,
    explanation:
      'Proper vertex coloring requires only that any two vertices connected by an edge (adjacent vertices) receive different colors.',
  },
  {
    id: 2,
    question: 'What is the Chromatic Number χ(G) of a complete graph K4?',
    options: ['2', '3', '4', '6'],
    correctIndex: 2,
    explanation:
      'In K4, every vertex is adjacent to the other 3 vertices, so all 4 require distinct colors: χ(K4) = 4.',
  },
  {
    id: 3,
    question: 'How does the Welsh-Powell algorithm order vertices before coloring?',
    options: [
      'Alphabetically by vertex label',
      'Ascending order of vertex degree',
      'Descending order of vertex degree',
      'Randomly using a hash function',
    ],
    correctIndex: 2,
    explanation:
      'Welsh-Powell sorts vertices in descending order of degree so highly constrained hubs are colored first.',
  },
  {
    id: 4,
    question: 'Which algorithm guarantees finding a valid m-coloring if one exists?',
    options: [
      'Greedy Coloring',
      'Welsh-Powell',
      'Backtracking (m-Coloring)',
      'Breadth-First Search only',
    ],
    correctIndex: 2,
    explanation:
      'Backtracking searches all valid candidate branches and is guaranteed to find an m-coloring if one exists.',
  },
  {
    id: 5,
    question: 'In Timetable Scheduling modeled as Graph Coloring, what do edges represent?',
    options: [
      'Available classrooms',
      'Courses sharing students or instructors that cannot overlap',
      'The total number of time slots',
      'Student grades',
    ],
    correctIndex: 1,
    explanation:
      'Edges represent scheduling conflicts between courses so the solver assigns them different time slots (colors).',
  },
];

export const TUTORIAL_STEPS = [
  {
    step: 1,
    title: 'Build or Load a Graph',
    body: 'Choose "Add Node" and click anywhere on the canvas to place vertices, or pick a preset like "Bipartite Trap (6V)" or "Petersen (10V)".',
    tip: 'Click "Random" anytime to test algorithms on a freshly generated graph!',
  },
  {
    step: 2,
    title: 'Connect & Drag Vertices',
    body: 'Use "Connect" and click two vertices to add or remove an edge. Switch to "Drag" to freely move nodes around.',
    tip: 'Use "Delete" to remove any clicked vertex or edge segment.',
  },
  {
    step: 3,
    title: 'Manual Coloring & Conflict Detection',
    body: 'Select a color swatch (C1–C8) and click vertices to paint them manually. Adjacent conflicts glow red immediately.',
    tip: 'Try finding the minimum coloring by hand before running an algorithm!',
  },
  {
    step: 4,
    title: 'Choose an Algorithm',
    body: 'Pick Greedy, Backtracking (with adjustable Max Colors m), or Welsh-Powell.',
    tip: 'Compare Greedy (3 colors) vs Welsh-Powell (2 colors) on "Bipartite Trap (6V)"!',
  },
  {
    step: 5,
    title: 'Step Through Execution',
    body: 'Use Play, Pause, Next Step, Previous Step, and Reset to watch each vertex decision and result explanation.',
    tip: 'Scroll to the Comparison Table to inspect time complexities side by side.',
  },
];
