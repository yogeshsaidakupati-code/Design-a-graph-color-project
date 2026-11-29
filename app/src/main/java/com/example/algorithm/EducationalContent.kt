package com.example.algorithm

import com.example.model.ApplicationScenario
import com.example.model.Edge
import com.example.model.GraphData
import com.example.model.QuizQuestion
import com.example.model.TutorialStep
import com.example.model.Vertex
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object EducationalContent {

  private fun regularPolygonVertices(
    count: Int,
    radius: Float = 0.33f,
    centerY: Float = 0.50f,
    labelPrefix: String = "V",
  ): List<Vertex> = (0 until count).map { i ->
    val angle = (2.0 * PI * i / count) - PI / 2.0
    Vertex(
      id = i,
      label = "$labelPrefix$i",
      nx = (0.5f + radius * cos(angle).toFloat()).coerceIn(0.10f, 0.90f),
      ny = (centerY + radius * sin(angle).toFloat()).coerceIn(0.12f, 0.88f),
    )
  }

  val presetGraphs: List<GraphData> = listOf(
    // 1. Crown / Bipartite Trap: Greedy uses 3 colors, Welsh-Powell uses 2!
    GraphData(
      name = "Bipartite Trap (6V)",
      description = "Classic graph where Greedy (V0..V5) uses 3 colors, while Welsh-Powell finds the optimal 2-coloring!",
      vertices = listOf(
        Vertex(0, "V0", 0.20f, 0.22f),
        Vertex(1, "V1", 0.80f, 0.22f),
        Vertex(2, "V2", 0.34f, 0.50f),
        Vertex(3, "V3", 0.66f, 0.50f),
        Vertex(4, "V4", 0.20f, 0.78f),
        Vertex(5, "V5", 0.80f, 0.78f),
      ),
      edges = listOf(
        Edge(0, 3), Edge(0, 5),
        Edge(1, 2), Edge(1, 4),
        Edge(2, 3), Edge(2, 5),
        Edge(3, 4),
      ),
    ),
    // 2. Triangle K3
    GraphData(
      name = "Triangle (K3)",
      description = "Complete graph of 3 vertices. Chromatic number χ(K3) = 3.",
      vertices = regularPolygonVertices(3, radius = 0.30f, centerY = 0.54f),
      edges = listOf(Edge(0, 1), Edge(1, 2), Edge(0, 2)),
    ),
    // 3. Bipartite Square C4
    GraphData(
      name = "Cycle C4",
      description = "Even cycle of 4 vertices. Bipartite with χ(C4) = 2.",
      vertices = listOf(
        Vertex(0, "V0", 0.28f, 0.26f),
        Vertex(1, "V1", 0.72f, 0.26f),
        Vertex(2, "V2", 0.72f, 0.74f),
        Vertex(3, "V3", 0.28f, 0.74f),
      ),
      edges = listOf(Edge(0, 1), Edge(1, 2), Edge(2, 3), Edge(0, 3)),
    ),
    // 4. Wheel Graph W5
    GraphData(
      name = "Wheel (W5)",
      description = "Central hub connected to an outer 5-cycle. Odd outer cycle forces χ(W5) = 4.",
      vertices = listOf(Vertex(0, "Hub", 0.50f, 0.50f)) +
        (1..5).map { i ->
          val angle = (2.0 * PI * (i - 1) / 5) - PI / 2.0
          Vertex(
            id = i,
            label = "V$i",
            nx = (0.5f + 0.34f * cos(angle).toFloat()),
            ny = (0.5f + 0.34f * sin(angle).toFloat()),
          )
        },
      edges = listOf(
        Edge(0, 1), Edge(0, 2), Edge(0, 3), Edge(0, 4), Edge(0, 5),
        Edge(1, 2), Edge(2, 3), Edge(3, 4), Edge(4, 5), Edge(1, 5),
      ),
    ),
    // 5. Complete Graph K5
    GraphData(
      name = "Complete (K5)",
      description = "Every vertex connects to all others. Requires 5 distinct colors (χ = 5).",
      vertices = regularPolygonVertices(5, radius = 0.33f, centerY = 0.52f),
      edges = (0 until 5).flatMap { i ->
        (i + 1 until 5).map { j -> Edge(i, j) }
      },
    ),
    // 6. Petersen Graph (10 vertices, χ = 3)
    GraphData(
      name = "Petersen (10V)",
      description = "Famous 3-regular graph in Graph Theory with 10 vertices, 15 edges, and χ = 3.",
      vertices = (0 until 5).map { i ->
        val angle = (2.0 * PI * i / 5) - PI / 2.0
        Vertex(i, "O$i", 0.5f + 0.37f * cos(angle).toFloat(), 0.5f + 0.37f * sin(angle).toFloat())
      } + (0 until 5).map { i ->
        val angle = (2.0 * PI * i / 5) - PI / 2.0
        Vertex(i + 5, "I$i", 0.5f + 0.18f * cos(angle).toFloat(), 0.5f + 0.18f * sin(angle).toFloat())
      },
      edges = listOf(
        Edge(0, 1), Edge(1, 2), Edge(2, 3), Edge(3, 4), Edge(0, 4),
        Edge(0, 5), Edge(1, 6), Edge(2, 7), Edge(3, 8), Edge(4, 9),
        Edge(5, 7), Edge(7, 9), Edge(6, 9), Edge(6, 8), Edge(5, 8),
      ),
    ),
  )

  val applicationScenarios: List<ApplicationScenario> = listOf(
    ApplicationScenario(
      id = "timetable",
      title = "Timetable Scheduling",
      subtitle = "Conflict-free university course slots",
      verticesMeaning = "Courses / Classes (e.g., DSA, DBMS, AI, OS)",
      edgesMeaning = "Shared students or same instructor teaching both",
      colorsMeaning = "Distinct non-overlapping time slots (Mon 9AM, Mon 11AM...)",
      realWorldExample = "If DSA and DBMS share students, an edge connects them so the solver assigns different time slots (colors), guaranteeing zero student timetable clashes.",
      sampleGraph = GraphData(
        name = "Timetable (6 Courses)",
        description = "Vertices = Courses, Edges = Student/Faculty overlaps, Colors = Time Slots.",
        vertices = listOf(
          Vertex(0, "DSA", 0.22f, 0.25f),
          Vertex(1, "DBMS", 0.52f, 0.20f),
          Vertex(2, "OS", 0.80f, 0.28f),
          Vertex(3, "AI", 0.25f, 0.72f),
          Vertex(4, "CN", 0.54f, 0.76f),
          Vertex(5, "ML", 0.80f, 0.68f),
        ),
        edges = listOf(
          Edge(0, 1), Edge(0, 3), Edge(1, 2), Edge(1, 4), Edge(2, 5), Edge(3, 4), Edge(4, 5), Edge(1, 3),
        ),
      ),
    ),
    ApplicationScenario(
      id = "map",
      title = "Map Coloring",
      subtitle = "Four Color Theorem in cartography",
      verticesMeaning = "Countries, states, or geographic regions",
      edgesMeaning = "Shared land border between two regions",
      colorsMeaning = "Distinct map fill colors so bordering regions stand out",
      realWorldExample = "Any planar map can always be colored using at most 4 colors! Each region becomes a vertex and every shared border becomes an edge.",
      sampleGraph = GraphData(
        name = "Map (5 Regions)",
        description = "Vertices = Regions, Edges = Shared Borders, Colors = Map Fills.",
        vertices = listOf(
          Vertex(0, "North", 0.50f, 0.18f),
          Vertex(1, "West", 0.20f, 0.48f),
          Vertex(2, "Central", 0.50f, 0.50f),
          Vertex(3, "East", 0.80f, 0.48f),
          Vertex(4, "South", 0.50f, 0.82f),
        ),
        edges = listOf(
          Edge(0, 1), Edge(0, 2), Edge(0, 3),
          Edge(1, 2), Edge(2, 3),
          Edge(1, 4), Edge(2, 4), Edge(3, 4),
        ),
      ),
    ),
    ApplicationScenario(
      id = "register",
      title = "Register Allocation in Compilers",
      subtitle = "Chaitin's algorithm for CPU speed",
      verticesMeaning = "Program variables in a function",
      edgesMeaning = "Overlapping live ranges (both variables needed simultaneously)",
      colorsMeaning = "Hardware CPU registers (R1, R2, R3...)",
      realWorldExample = "Compilers build an interference graph of variables. Non-interfering variables share the same CPU register, minimizing slow memory spills.",
      sampleGraph = GraphData(
        name = "Registers (6 Vars)",
        description = "Vertices = Variables, Edges = Live-range interference, Colors = CPU Registers.",
        vertices = listOf(
          Vertex(0, "x", 0.25f, 0.26f),
          Vertex(1, "y", 0.52f, 0.22f),
          Vertex(2, "z", 0.78f, 0.34f),
          Vertex(3, "tmp", 0.26f, 0.72f),
          Vertex(4, "sum", 0.55f, 0.76f),
          Vertex(5, "idx", 0.78f, 0.68f),
        ),
        edges = listOf(
          Edge(0, 1), Edge(0, 3), Edge(1, 2), Edge(1, 3), Edge(1, 4), Edge(2, 4), Edge(2, 5), Edge(4, 5),
        ),
      ),
    ),
    ApplicationScenario(
      id = "exam",
      title = "Exam Scheduling",
      subtitle = "Minimum exam days with zero student clashes",
      verticesMeaning = "Final examination subjects",
      edgesMeaning = "At least one student enrolled in both subjects",
      colorsMeaning = "Exam days / sessions",
      realWorldExample = "Chromatic number χ(G) tells the university the exact minimum number of exam sessions needed so no student has two exams at the same time.",
      sampleGraph = GraphData(
        name = "Exams (6 Subjects)",
        description = "Vertices = Exams, Edges = Common students, Colors = Exam Days.",
        vertices = listOf(
          Vertex(0, "Math", 0.24f, 0.26f),
          Vertex(1, "Phys", 0.52f, 0.22f),
          Vertex(2, "Chem", 0.78f, 0.30f),
          Vertex(3, "Bio", 0.24f, 0.72f),
          Vertex(4, "CS", 0.54f, 0.76f),
          Vertex(5, "Stat", 0.78f, 0.70f),
        ),
        edges = listOf(
          Edge(0, 1), Edge(0, 4), Edge(0, 5), Edge(1, 2), Edge(1, 3), Edge(2, 3), Edge(3, 4), Edge(4, 5),
        ),
      ),
    ),
    ApplicationScenario(
      id = "frequency",
      title = "Frequency Assignment",
      subtitle = "Interference-free cellular & Wi-Fi channels",
      verticesMeaning = "Radio transmitters / cell towers",
      edgesMeaning = "Overlapping broadcast coverage zones",
      colorsMeaning = "Distinct radio frequency bands / Wi-Fi channels",
      realWorldExample = "Adjacent towers cannot broadcast on the same frequency without signal interference. Graph coloring minimizes spectrum bandwidth cost.",
      sampleGraph = GraphData(
        name = "Towers (6 Nodes)",
        description = "Vertices = Cell Towers, Edges = Signal overlap, Colors = Radio Frequencies.",
        vertices = listOf(
          Vertex(0, "T0", 0.22f, 0.32f),
          Vertex(1, "T1", 0.50f, 0.20f),
          Vertex(2, "T2", 0.78f, 0.34f),
          Vertex(3, "T3", 0.34f, 0.66f),
          Vertex(4, "T4", 0.64f, 0.66f),
          Vertex(5, "T5", 0.50f, 0.85f),
        ),
        edges = listOf(
          Edge(0, 1), Edge(0, 3), Edge(1, 2), Edge(1, 3), Edge(1, 4), Edge(2, 4), Edge(3, 4), Edge(3, 5), Edge(4, 5),
        ),
      ),
    ),
  )

  val quizQuestions: List<QuizQuestion> = listOf(
    QuizQuestion(
      id = 1,
      question = "What is the primary rule of proper Vertex Coloring in a graph?",
      options = listOf(
        "Every vertex must have a unique color",
        "No two adjacent vertices may share the same color",
        "Edges must be colored differently from vertices",
        "All vertices of even degree must have the same color",
      ),
      correctIndex = 1,
      explanation = "Proper vertex coloring requires only that any two vertices connected by an edge (adjacent vertices) receive different colors.",
    ),
    QuizQuestion(
      id = 2,
      question = "What is the Chromatic Number χ(G) of a complete graph K4 (4 vertices all connected to each other)?",
      options = listOf("2", "3", "4", "6"),
      correctIndex = 2,
      explanation = "In K4, every vertex is adjacent to the other 3 vertices, so all 4 vertices must have distinct colors. Hence χ(K4) = 4.",
    ),
    QuizQuestion(
      id = 3,
      question = "How does the Welsh-Powell algorithm order vertices before coloring?",
      options = listOf(
        "Alphabetically by vertex label",
        "Ascending order of vertex degree",
        "Descending order of vertex degree",
        "Randomly using a hash function",
      ),
      correctIndex = 2,
      explanation = "Welsh-Powell sorts vertices in descending order of degree so the most constrained (highest-degree) vertices are colored first.",
    ),
    QuizQuestion(
      id = 4,
      question = "Which algorithm guarantees finding a valid coloring using at most m colors if one exists?",
      options = listOf(
        "Greedy Coloring",
        "Welsh-Powell",
        "Backtracking (m-Coloring)",
        "Breadth-First Search only",
      ),
      correctIndex = 2,
      explanation = "Backtracking explores the search tree exhaustively (with pruning) and is guaranteed to find a valid m-coloring if one exists—though in worst-case exponential time O(m^V).",
    ),
    QuizQuestion(
      id = 5,
      question = "In Timetable Scheduling modeled as Graph Coloring, what do edges represent?",
      options = listOf(
        "Available classrooms",
        "Courses that share students or instructors and cannot run simultaneously",
        "The total number of time slots",
        "Grades earned by students",
      ),
      correctIndex = 1,
      explanation = "Edges represent conflicts (shared students/teachers) between two courses, forcing the coloring algorithm to assign them different time slots (colors).",
    ),
  )

  val tutorialSteps: List<TutorialStep> = listOf(
    TutorialStep(
      stepNumber = 1,
      title = "Build or Load a Graph",
      body = "Select 'Add Node' and tap anywhere on the canvas to create vertices, or pick a beginner preset like 'Bipartite Trap' or 'Petersen' from the sample chips.",
      tip = "Try 'Random' anytime to test algorithms on a fresh connected graph!",
    ),
    TutorialStep(
      stepNumber = 2,
      title = "Connect & Arrange Nodes",
      body = "Choose 'Connect' and tap any two vertices to toggle an edge between them. Switch to 'Drag' to reposition vertices smoothly.",
      tip = "Need to clean up? Use 'Delete' and tap any vertex or edge line to remove it.",
    ),
    TutorialStep(
      stepNumber = 3,
      title = "Try Manual Coloring",
      body = "Pick 'Color', choose a color swatch (C1–C8), and tap vertices yourself. Watch the live Conflicts counter alert you in red if two adjacent nodes share a color!",
      tip = "Can you manually find the minimum number of colors before running an algorithm?",
    ),
    TutorialStep(
      stepNumber = 4,
      title = "Select an Algorithm",
      body = "Choose Greedy, Backtracking (with adjustable Max Colors m), or Welsh-Powell. Each behaves differently on tricky graphs!",
      tip = "Load 'Bipartite Trap' and compare Greedy (3 colors) vs Welsh-Powell (2 colors)!",
    ),
    TutorialStep(
      stepNumber = 5,
      title = "Step Through Execution",
      body = "Press Play to watch the algorithm evaluate vertices one by one, or use Next / Previous Step to inspect every neighbor check and backtrack decision.",
      tip = "Check the 'Algorithms' tab to see a full side-by-side benchmark table on your graph.",
    ),
  )
}
