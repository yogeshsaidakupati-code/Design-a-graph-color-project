package com.example.algorithm

import com.example.model.AlgorithmRunResult
import com.example.model.AlgorithmStep
import com.example.model.AlgorithmType
import com.example.model.Edge
import com.example.model.GraphData
import com.example.model.Vertex
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

object GraphColoringEngine {

  fun findConflicts(graph: GraphData, colors: Map<Int, Int>): Set<Edge> {
    return graph.edges.filter { edge ->
      val cU = colors[edge.u]
      val cV = colors[edge.v]
      cU != null && cV != null && cU == cV
    }.toSet()
  }

  fun runAlgorithm(
    graph: GraphData,
    algorithm: AlgorithmType,
    maxBacktrackingColors: Int = 3,
  ): AlgorithmRunResult = when (algorithm) {
    AlgorithmType.GREEDY -> runGreedyColoring(graph)
    AlgorithmType.BACKTRACKING -> runBacktrackingColoring(graph, maxBacktrackingColors)
    AlgorithmType.WELSH_POWELL -> runWelshPowellColoring(graph)
  }

  fun runGreedyColoring(graph: GraphData): AlgorithmRunResult {
    if (graph.vertices.isEmpty()) {
      return AlgorithmRunResult(
        algorithm = AlgorithmType.GREEDY,
        steps = listOf(
          AlgorithmStep(
            stepIndex = 0,
            title = "Empty Graph",
            description = "Add vertices to the canvas or load a sample graph to run Greedy Coloring.",
          )
        ),
        finalColors = emptyMap(),
        colorsUsed = 0,
        success = true,
        summaryExplanation = "No vertices to color.",
        operationCount = 0,
      )
    }

    val orderedVertices = graph.vertices.sortedBy { it.id }
    val assigned = mutableMapOf<Int, Int>()
    val steps = mutableListOf<AlgorithmStep>()
    var ops = 0

    steps.add(
      AlgorithmStep(
        stepIndex = 0,
        title = "Initialize Greedy Coloring",
        description = "Vertices will be processed sequentially in order: ${orderedVertices.joinToString(", ") { it.label }}.",
        colors = emptyMap(),
      )
    )

    for (vertex in orderedVertices) {
      val neighbors = graph.neighborsOf(vertex.id)
      val coloredNeighbors = neighbors.filter { assigned.containsKey(it) }
      val usedNeighborColors = coloredNeighbors.mapNotNull { assigned[it] }.toSet()
      ops += neighbors.size + 1

      val neighborSummary = if (coloredNeighbors.isEmpty()) {
        "none of its neighbors are colored yet"
      } else {
        coloredNeighbors.joinToString(", ") { nId ->
          val label = graph.vertices.firstOrNull { it.id == nId }?.label ?: "V$nId"
          val cIdx = (assigned[nId] ?: 0) + 1
          "$label=C$cIdx"
        }
      }

      steps.add(
        AlgorithmStep(
          stepIndex = steps.size,
          title = "Inspect ${vertex.label}",
          description = "Checking neighbors of ${vertex.label}: $neighborSummary.",
          activeVertexId = vertex.id,
          checkingVertexIds = coloredNeighbors.toSet(),
          colors = assigned.toMap(),
        )
      )

      var chosenColor = 0
      while (usedNeighborColors.contains(chosenColor)) {
        chosenColor++
      }
      assigned[vertex.id] = chosenColor

      steps.add(
        AlgorithmStep(
          stepIndex = steps.size,
          title = "Assign C${chosenColor + 1} to ${vertex.label}",
          description = "Lowest available non-conflicting color for ${vertex.label} is C${chosenColor + 1}.",
          activeVertexId = vertex.id,
          checkingVertexIds = coloredNeighbors.toSet(),
          colors = assigned.toMap(),
        )
      )
    }

    val totalColors = assigned.values.distinct().size
    steps.add(
      AlgorithmStep(
        stepIndex = steps.size,
        title = "Greedy Coloring Complete",
        description = "Colored all ${orderedVertices.size} vertices with 0 conflicts using $totalColors color${if (totalColors == 1) "" else "s"}.",
        colors = assigned.toMap(),
      )
    )

    return AlgorithmRunResult(
      algorithm = AlgorithmType.GREEDY,
      steps = steps,
      finalColors = assigned.toMap(),
      colorsUsed = totalColors,
      success = true,
      summaryExplanation =
        "Greedy Coloring scanned vertices in fixed ID order and picked the smallest unused neighbor color at each step, finishing in $totalColors color${if (totalColors == 1) "" else "s"} across $ops neighbor checks.",
      operationCount = ops,
    )
  }

  fun runBacktrackingColoring(graph: GraphData, maxColors: Int): AlgorithmRunResult {
    val safeMax = maxColors.coerceIn(1, 8)
    if (graph.vertices.isEmpty()) {
      return AlgorithmRunResult(
        algorithm = AlgorithmType.BACKTRACKING,
        steps = listOf(
          AlgorithmStep(
            stepIndex = 0,
            title = "Empty Graph",
            description = "Add vertices to test $safeMax-Coloring with Backtracking.",
          )
        ),
        finalColors = emptyMap(),
        colorsUsed = 0,
        success = true,
        maxColorsRequested = safeMax,
        summaryExplanation = "No vertices to color.",
        operationCount = 0,
      )
    }

    val orderedVertices = graph.vertices.sortedBy { it.id }
    val assigned = mutableMapOf<Int, Int>()
    val steps = mutableListOf<AlgorithmStep>()
    val maxRecordedSteps = 220
    var ops = 0
    var abortedByLimit = false

    fun labelOf(id: Int): String = graph.vertices.firstOrNull { it.id == id }?.label ?: "V$id"

    steps.add(
      AlgorithmStep(
        stepIndex = 0,
        title = "Initialize $safeMax-Coloring Search",
        description = "Backtracking will search for a valid coloring using at most $safeMax color${if (safeMax == 1) "" else "s"} (C1..C$safeMax).",
        colors = emptyMap(),
      )
    )

    fun solve(idx: Int): Boolean {
      if (idx == orderedVertices.size) return true
      if (ops > 60_000) {
        abortedByLimit = true
        return false
      }

      val vertex = orderedVertices[idx]
      val neighbors = graph.neighborsOf(vertex.id)

      for (c in 0 until safeMax) {
        ops++
        val conflicting = neighbors.filter { assigned[it] == c }

        if (conflicting.isEmpty()) {
          assigned[vertex.id] = c
          if (steps.size < maxRecordedSteps) {
            steps.add(
              AlgorithmStep(
                stepIndex = steps.size,
                title = "Try C${c + 1} on ${vertex.label}",
                description = "Color C${c + 1} has no conflict with neighbors of ${vertex.label}. Advancing to next vertex.",
                activeVertexId = vertex.id,
                checkingVertexIds = neighbors.toSet(),
                colors = assigned.toMap(),
              )
            )
          }

          if (solve(idx + 1)) return true

          assigned.remove(vertex.id)
          if (steps.size < maxRecordedSteps) {
            steps.add(
              AlgorithmStep(
                stepIndex = steps.size,
                title = "Backtrack from ${vertex.label}",
                description = "Downstream branch failed with ${vertex.label}=C${c + 1}. Reverting ${vertex.label} to try next color.",
                activeVertexId = vertex.id,
                colors = assigned.toMap(),
                isBacktrack = true,
              )
            )
          }
        } else if (steps.size < maxRecordedSteps) {
          val conflictNames = conflicting.joinToString(", ") { labelOf(it) }
          steps.add(
            AlgorithmStep(
              stepIndex = steps.size,
              title = "Conflict at ${vertex.label} with C${c + 1}",
              description = "Cannot assign C${c + 1} to ${vertex.label} because neighbor(s) $conflictNames already use C${c + 1}.",
              activeVertexId = vertex.id,
              conflictVertexIds = conflicting.toSet(),
              colors = assigned.toMap(),
              isBacktrack = true,
            )
          )
        }
      }
      return false
    }

    val solved = solve(0)
    val usedCount = if (solved) assigned.values.distinct().size else 0

    if (solved) {
      steps.add(
        AlgorithmStep(
          stepIndex = steps.size,
          title = "Valid $safeMax-Coloring Found!",
          description = "Backtracking succeeded using $usedCount color${if (usedCount == 1) "" else "s"} (within limit m=$safeMax).",
          colors = assigned.toMap(),
        )
      )
    } else {
      steps.add(
        AlgorithmStep(
          stepIndex = steps.size,
          title = if (abortedByLimit) "Search Limit Reached" else "No Valid $safeMax-Coloring Possible",
          description = if (abortedByLimit) {
            "State space exceeded step limit for m=$safeMax. Try increasing Max Colors."
          } else {
            "Exhausted all combinations: this graph requires more than $safeMax color${if (safeMax == 1) "" else "s"}."
          },
          colors = emptyMap(),
          isBacktrack = true,
        )
      )
    }

    val summary = if (solved) {
      "Backtracking confirmed a valid coloring exists within m=$safeMax, using $usedCount distinct color${if (usedCount == 1) "" else "s"} in $ops state checks."
    } else {
      "Backtracking proved that m=$safeMax color${if (safeMax == 1) " is" else "s are"} insufficient for this graph (needs χ(G) > $safeMax). Increase Max Colors to find a valid coloring."
    }

    return AlgorithmRunResult(
      algorithm = AlgorithmType.BACKTRACKING,
      steps = steps,
      finalColors = if (solved) assigned.toMap() else emptyMap(),
      colorsUsed = usedCount,
      success = solved,
      maxColorsRequested = safeMax,
      summaryExplanation = summary,
      operationCount = ops,
    )
  }

  fun runWelshPowellColoring(graph: GraphData): AlgorithmRunResult {
    if (graph.vertices.isEmpty()) {
      return AlgorithmRunResult(
        algorithm = AlgorithmType.WELSH_POWELL,
        steps = listOf(
          AlgorithmStep(
            stepIndex = 0,
            title = "Empty Graph",
            description = "Add vertices or load a sample graph to run Welsh-Powell.",
          )
        ),
        finalColors = emptyMap(),
        colorsUsed = 0,
        success = true,
        summaryExplanation = "No vertices to color.",
        operationCount = 0,
      )
    }

    val sortedWithDeg = graph.vertices
      .map { v -> v to graph.degreeOf(v.id) }
      .sortedWith(compareByDescending<Pair<Vertex, Int>> { it.second }.thenBy { it.first.id })

    val sortedPairs = sortedWithDeg.map { it.first.id to it.second }
    val assigned = mutableMapOf<Int, Int>()
    val steps = mutableListOf<AlgorithmStep>()
    var ops = sortedWithDeg.size

    fun labelOf(id: Int): String = graph.vertices.firstOrNull { it.id == id }?.label ?: "V$id"

    steps.add(
      AlgorithmStep(
        stepIndex = 0,
        title = "Sort Vertices by Degree (Descending)",
        description = "Degree order: ${sortedWithDeg.joinToString(" > ") { "${it.first.label}(${it.second})" }}.",
        colors = emptyMap(),
        sortedDegrees = sortedPairs,
      )
    )

    var colorIdx = 0
    while (assigned.size < sortedWithDeg.size) {
      val firstUncolored = sortedWithDeg.first { !assigned.containsKey(it.first.id) }.first
      assigned[firstUncolored.id] = colorIdx
      val coloredInWave = mutableListOf(firstUncolored.id)
      ops++

      steps.add(
        AlgorithmStep(
          stepIndex = steps.size,
          title = "Start Wave C${colorIdx + 1} at ${firstUncolored.label}",
          description = "${firstUncolored.label} (deg ${graph.degreeOf(firstUncolored.id)}) is the highest-degree uncolored vertex. Assigned C${colorIdx + 1}.",
          activeVertexId = firstUncolored.id,
          colors = assigned.toMap(),
          sortedDegrees = sortedPairs,
        )
      )

      for ((candidate, deg) in sortedWithDeg) {
        if (assigned.containsKey(candidate.id)) continue
        ops++
        val neighbors = graph.neighborsOf(candidate.id)
        val conflicts = neighbors.filter { assigned[it] == colorIdx }

        if (conflicts.isEmpty()) {
          assigned[candidate.id] = colorIdx
          coloredInWave.add(candidate.id)
          steps.add(
            AlgorithmStep(
              stepIndex = steps.size,
              title = "Wave C${colorIdx + 1} → ${candidate.label}",
              description = "${candidate.label} (deg $deg) is not adjacent to any C${colorIdx + 1} vertex (${coloredInWave.dropLast(1).joinToString(",") { labelOf(it) }}). Assigned C${colorIdx + 1}.",
              activeVertexId = candidate.id,
              checkingVertexIds = coloredInWave.dropLast(1).toSet(),
              colors = assigned.toMap(),
              sortedDegrees = sortedPairs,
            )
          )
        } else {
          steps.add(
            AlgorithmStep(
              stepIndex = steps.size,
              title = "Skip ${candidate.label} for C${colorIdx + 1}",
              description = "${candidate.label} is adjacent to ${conflicts.joinToString(",") { labelOf(it) }} (already C${colorIdx + 1}). Skipping in this wave.",
              activeVertexId = candidate.id,
              conflictVertexIds = conflicts.toSet(),
              colors = assigned.toMap(),
              sortedDegrees = sortedPairs,
            )
          )
        }
      }

      colorIdx++
    }

    val totalColors = assigned.values.distinct().size
    steps.add(
      AlgorithmStep(
        stepIndex = steps.size,
        title = "Welsh-Powell Complete",
        description = "Colored all ${sortedWithDeg.size} vertices with 0 conflicts using $totalColors color${if (totalColors == 1) "" else "s"} via degree-ordered waves.",
        colors = assigned.toMap(),
        sortedDegrees = sortedPairs,
      )
    )

    return AlgorithmRunResult(
      algorithm = AlgorithmType.WELSH_POWELL,
      steps = steps,
      finalColors = assigned.toMap(),
      colorsUsed = totalColors,
      success = true,
      summaryExplanation =
        "Welsh-Powell sorted vertices by highest degree first and assigned each color across as many non-adjacent nodes as possible, using $totalColors color${if (totalColors == 1) "" else "s"}.",
      operationCount = ops,
    )
  }

  fun generateRandomGraph(vertexCount: Int = 7): GraphData {
    val n = vertexCount.coerceIn(4, 9)
    val vertices = (0 until n).map { i ->
      val angle = (2.0 * PI * i / n) - PI / 2.0
      val radialJitter = 0.27f + (Random.nextFloat() - 0.5f) * 0.08f
      val nx = (0.5f + radialJitter * cos(angle).toFloat()).coerceIn(0.14f, 0.86f)
      val ny = (0.5f + radialJitter * sin(angle).toFloat()).coerceIn(0.16f, 0.84f)
      Vertex(id = i, label = "V$i", nx = nx, ny = ny)
    }

    val edges = mutableSetOf<Edge>()
    // Build a spanning tree first so graph is connected and interesting
    for (i in 1 until n) {
      val parent = Random.nextInt(i)
      edges.add(Edge.normalized(parent, i))
    }
    // Add random extra edges (~35% density)
    for (i in 0 until n) {
      for (j in i + 1 until n) {
        if (Random.nextFloat() < 0.34f) {
          edges.add(Edge.normalized(i, j))
        }
      }
    }

    return GraphData(
      name = "Random Graph ($n Nodes)",
      description = "Procedurally generated connected graph with $n vertices and ${edges.size} edges.",
      vertices = vertices,
      edges = edges.toList(),
    )
  }
}
