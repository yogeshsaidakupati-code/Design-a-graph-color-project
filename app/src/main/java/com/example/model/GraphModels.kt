package com.example.model

data class Vertex(
  val id: Int,
  val label: String,
  val nx: Float,
  val ny: Float,
)

data class Edge(
  val u: Int,
  val v: Int,
) {
  companion object {
    fun normalized(a: Int, b: Int): Edge = if (a <= b) Edge(a, b) else Edge(b, a)
  }
}

data class GraphData(
  val name: String,
  val description: String = "",
  val vertices: List<Vertex>,
  val edges: List<Edge>,
) {
  fun degreeOf(vertexId: Int): Int = edges.count { it.u == vertexId || it.v == vertexId }

  fun neighborsOf(vertexId: Int): List<Int> =
    edges.mapNotNull { edge ->
      when (vertexId) {
        edge.u -> edge.v
        edge.v -> edge.u
        else -> null
      }
    }.sorted()
}

enum class EditorTool(val label: String, val hint: String) {
  ADD_VERTEX("Add Node", "Tap anywhere on the canvas to place a new vertex."),
  CONNECT("Connect", "Tap two vertices to add or remove an edge between them."),
  MOVE("Drag", "Drag any vertex to rearrange your graph layout."),
  PAINT("Color", "Choose a swatch below and tap any vertex to color it."),
  DELETE("Delete", "Tap any vertex or edge to remove it from the graph."),
}

enum class AlgorithmType(
  val displayName: String,
  val shortName: String,
  val timeComplexity: String,
) {
  GREEDY("Greedy Coloring", "Greedy", "O(V² + E)"),
  BACKTRACKING("Backtracking (m-Coloring)", "Backtrack", "O(m^V)"),
  WELSH_POWELL("Welsh-Powell Algorithm", "Welsh-Powell", "O(V² + V log V)"),
}

data class AlgorithmStep(
  val stepIndex: Int,
  val title: String,
  val description: String,
  val activeVertexId: Int? = null,
  val checkingVertexIds: Set<Int> = emptySet(),
  val conflictVertexIds: Set<Int> = emptySet(),
  val colors: Map<Int, Int> = emptyMap(),
  val isBacktrack: Boolean = false,
  val sortedDegrees: List<Pair<Int, Int>> = emptyList(),
)

data class AlgorithmRunResult(
  val algorithm: AlgorithmType,
  val steps: List<AlgorithmStep>,
  val finalColors: Map<Int, Int>,
  val colorsUsed: Int,
  val success: Boolean,
  val maxColorsRequested: Int? = null,
  val summaryExplanation: String,
  val operationCount: Int,
)

data class QuizQuestion(
  val id: Int,
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String,
)

data class ApplicationScenario(
  val id: String,
  val title: String,
  val subtitle: String,
  val verticesMeaning: String,
  val edgesMeaning: String,
  val colorsMeaning: String,
  val realWorldExample: String,
  val sampleGraph: GraphData,
)

data class TutorialStep(
  val stepNumber: Int,
  val title: String,
  val body: String,
  val tip: String,
)

data class ProjectCreditInfo(
  val projectTitle: String = "Graph Coloring Visualizer",
  val topic: String = "Design a Graph Color",
  val course: String = "Data Structures & Graph Theory (Final Year Project)",
  val studentName: String = "Student Name (Click Edit to Customize)",
  val rollNumber: String = "CS-2026-042",
  val guideName: String = "Prof. Faculty Mentor",
  val institution: String = "Department of Computer Science & Engineering",
  val academicYear: String = "2025 – 2026",
)
