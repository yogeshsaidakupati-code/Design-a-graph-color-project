package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.algorithm.EducationalContent
import com.example.algorithm.GraphColoringEngine
import com.example.model.AlgorithmRunResult
import com.example.model.AlgorithmStep
import com.example.model.AlgorithmType
import com.example.model.Edge
import com.example.model.EditorTool
import com.example.model.GraphData
import com.example.model.ProjectCreditInfo
import com.example.model.Vertex
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizUiState(
  val selectedAnswers: Map<Int, Int> = emptyMap(),
  val submittedQuestions: Set<Int> = emptySet(),
  val isQuizFinished: Boolean = false,
) {
  val correctCount: Int
    get() = EducationalContent.quizQuestions.count { q ->
      submittedQuestions.contains(q.id) && selectedAnswers[q.id] == q.correctIndex
    }
}

data class GraphVisualizerUiState(
  val isDarkTheme: Boolean = true,
  val graph: GraphData = EducationalContent.presetGraphs.first(),
  val editorTool: EditorTool = EditorTool.ADD_VERTEX,
  val selectedConnectVertexId: Int? = null,
  val selectedPaintColor: Int = 0,
  val manualColors: Map<Int, Int> = emptyMap(),
  val selectedAlgorithm: AlgorithmType = AlgorithmType.GREEDY,
  val maxBacktrackingColors: Int = 3,
  val algorithmResult: AlgorithmRunResult? = null,
  val currentStepIndex: Int = 0,
  val isPlaying: Boolean = false,
  val playbackSpeedMs: Long = 800L,
  val benchmarks: Map<AlgorithmType, AlgorithmRunResult> = emptyMap(),
  val showTutorial: Boolean = false,
  val tutorialStepIndex: Int = 0,
  val quizState: QuizUiState = QuizUiState(),
  val projectInfo: ProjectCreditInfo = ProjectCreditInfo(),
  val statusMessage: String? = null,
) {
  val activeStep: AlgorithmStep?
    get() = algorithmResult?.steps?.getOrNull(currentStepIndex)

  val displayedColors: Map<Int, Int>
    get() = activeStep?.colors ?: manualColors

  val conflicts: Set<Edge>
    get() = GraphColoringEngine.findConflicts(graph, displayedColors)

  val colorsUsedCount: Int
    get() = displayedColors.values.distinct().size
}

class GraphColoringViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(GraphVisualizerUiState())
  val uiState: StateFlow<GraphVisualizerUiState> = _uiState.asStateFlow()

  private var playbackJob: Job? = null
  private var nextVertexId: Int = 6

  init {
    recomputeBenchmarks(_uiState.value.graph, _uiState.value.maxBacktrackingColors)
  }

  fun toggleTheme() {
    _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
  }

  fun openTutorial() {
    _uiState.update { it.copy(showTutorial = true, tutorialStepIndex = 0) }
  }

  fun closeTutorial() {
    _uiState.update { it.copy(showTutorial = false) }
  }

  fun nextTutorialStep() {
    _uiState.update { state ->
      val max = EducationalContent.tutorialSteps.lastIndex
      if (state.tutorialStepIndex < max) {
        state.copy(tutorialStepIndex = state.tutorialStepIndex + 1)
      } else {
        state.copy(showTutorial = false)
      }
    }
  }

  fun prevTutorialStep() {
    _uiState.update { state ->
      state.copy(tutorialStepIndex = (state.tutorialStepIndex - 1).coerceAtLeast(0))
    }
  }

  fun selectEditorTool(tool: EditorTool) {
    _uiState.update {
      it.copy(
        editorTool = tool,
        selectedConnectVertexId = null,
        statusMessage = null,
      )
    }
  }

  fun selectPaintColor(colorIndex: Int) {
    _uiState.update {
      it.copy(
        selectedPaintColor = colorIndex.coerceIn(0, 7),
        editorTool = EditorTool.PAINT,
      )
    }
  }

  fun addVertexAt(nx: Float, ny: Float) {
    pausePlayback()
    _uiState.update { state ->
      val id = nextVertexId++
      val newVertex = Vertex(
        id = id,
        label = "V$id",
        nx = nx.coerceIn(0.08f, 0.92f),
        ny = ny.coerceIn(0.10f, 0.90f),
      )
      val updatedGraph = state.graph.copy(
        name = "Custom Graph",
        vertices = state.graph.vertices + newVertex,
      )
      state.copy(
        graph = updatedGraph,
        algorithmResult = null,
        currentStepIndex = 0,
        statusMessage = "Added ${newVertex.label}",
      )
    }
    recomputeBenchmarks(_uiState.value.graph, _uiState.value.maxBacktrackingColors)
  }

  fun onVertexTapped(vertexId: Int) {
    val state = _uiState.value
    when (state.editorTool) {
      EditorTool.CONNECT -> {
        val first = state.selectedConnectVertexId
        if (first == null) {
          _uiState.update { it.copy(selectedConnectVertexId = vertexId) }
        } else if (first == vertexId) {
          _uiState.update { it.copy(selectedConnectVertexId = null) }
        } else {
          pausePlayback()
          val candidate = Edge.normalized(first, vertexId)
          val exists = state.graph.edges.contains(candidate)
          val newEdges = if (exists) {
            state.graph.edges.filterNot { it == candidate }
          } else {
            state.graph.edges + candidate
          }
          val updatedGraph = state.graph.copy(name = "Custom Graph", edges = newEdges)
          _uiState.update {
            it.copy(
              graph = updatedGraph,
              selectedConnectVertexId = null,
              algorithmResult = null,
              currentStepIndex = 0,
              statusMessage = if (exists) "Removed edge" else "Connected vertices",
            )
          }
          recomputeBenchmarks(updatedGraph, _uiState.value.maxBacktrackingColors)
        }
      }

      EditorTool.PAINT -> {
        pausePlayback()
        _uiState.update { s ->
          val updatedColors = s.manualColors.toMutableMap()
          if (updatedColors[vertexId] == s.selectedPaintColor) {
            updatedColors.remove(vertexId)
          } else {
            updatedColors[vertexId] = s.selectedPaintColor
          }
          s.copy(
            manualColors = updatedColors,
            algorithmResult = null,
            currentStepIndex = 0,
          )
        }
      }

      EditorTool.DELETE -> {
        deleteVertex(vertexId)
      }

      EditorTool.ADD_VERTEX, EditorTool.MOVE -> {
        // No-op on single vertex tap in Add/Move mode
      }
    }
  }

  fun moveVertex(vertexId: Int, nx: Float, ny: Float) {
    _uiState.update { state ->
      val updatedVertices = state.graph.vertices.map { v ->
        if (v.id == vertexId) {
          v.copy(nx = nx.coerceIn(0.07f, 0.93f), ny = ny.coerceIn(0.09f, 0.91f))
        } else {
          v
        }
      }
      state.copy(graph = state.graph.copy(vertices = updatedVertices))
    }
  }

  fun deleteVertex(vertexId: Int) {
    pausePlayback()
    _uiState.update { state ->
      val updatedGraph = state.graph.copy(
        name = "Custom Graph",
        vertices = state.graph.vertices.filterNot { it.id == vertexId },
        edges = state.graph.edges.filterNot { it.u == vertexId || it.v == vertexId },
      )
      val updatedColors = state.manualColors - vertexId
      state.copy(
        graph = updatedGraph,
        manualColors = updatedColors,
        selectedConnectVertexId = null,
        algorithmResult = null,
        currentStepIndex = 0,
        statusMessage = "Deleted vertex",
      )
    }
    recomputeBenchmarks(_uiState.value.graph, _uiState.value.maxBacktrackingColors)
  }

  fun deleteEdge(edge: Edge) {
    pausePlayback()
    _uiState.update { state ->
      val updatedGraph = state.graph.copy(
        name = "Custom Graph",
        edges = state.graph.edges.filterNot { it == edge },
      )
      state.copy(
        graph = updatedGraph,
        algorithmResult = null,
        currentStepIndex = 0,
        statusMessage = "Deleted edge",
      )
    }
    recomputeBenchmarks(_uiState.value.graph, _uiState.value.maxBacktrackingColors)
  }

  fun loadGraph(graphData: GraphData) {
    pausePlayback()
    nextVertexId = (graphData.vertices.maxOfOrNull { it.id } ?: -1) + 1
    _uiState.update {
      it.copy(
        graph = graphData,
        manualColors = emptyMap(),
        selectedConnectVertexId = null,
        algorithmResult = null,
        currentStepIndex = 0,
        statusMessage = "Loaded ${graphData.name}",
      )
    }
    recomputeBenchmarks(graphData, _uiState.value.maxBacktrackingColors)
  }

  fun generateRandomGraph() {
    val randomGraph = GraphColoringEngine.generateRandomGraph(vertexCount = 7)
    loadGraph(randomGraph)
  }

  fun clearGraph() {
    pausePlayback()
    nextVertexId = 0
    val empty = GraphData(
      name = "Empty Canvas",
      description = "Tap anywhere in Add Node mode to place vertices.",
      vertices = emptyList(),
      edges = emptyList(),
    )
    _uiState.update {
      it.copy(
        graph = empty,
        manualColors = emptyMap(),
        selectedConnectVertexId = null,
        algorithmResult = null,
        currentStepIndex = 0,
        editorTool = EditorTool.ADD_VERTEX,
        statusMessage = "Cleared graph",
      )
    }
    recomputeBenchmarks(empty, _uiState.value.maxBacktrackingColors)
  }

  fun clearColorsOnly() {
    pausePlayback()
    _uiState.update {
      it.copy(
        manualColors = emptyMap(),
        algorithmResult = null,
        currentStepIndex = 0,
        statusMessage = "Reset vertex colors",
      )
    }
  }

  fun resetAll() {
    loadGraph(EducationalContent.presetGraphs.first())
    _uiState.update {
      it.copy(
        editorTool = EditorTool.ADD_VERTEX,
        selectedAlgorithm = AlgorithmType.GREEDY,
        maxBacktrackingColors = 3,
        statusMessage = "Reset workspace to default",
      )
    }
  }

  fun selectAlgorithm(algorithm: AlgorithmType) {
    pausePlayback()
    _uiState.update {
      it.copy(
        selectedAlgorithm = algorithm,
        algorithmResult = null,
        currentStepIndex = 0,
      )
    }
  }

  fun setMaxBacktrackingColors(m: Int) {
    val clamped = m.coerceIn(1, 8)
    pausePlayback()
    _uiState.update {
      it.copy(
        maxBacktrackingColors = clamped,
        algorithmResult = null,
        currentStepIndex = 0,
      )
    }
    recomputeBenchmarks(_uiState.value.graph, clamped)
  }

  fun prepareAlgorithmIfNeeded(): AlgorithmRunResult {
    val state = _uiState.value
    val existing = state.algorithmResult
    if (existing != null && existing.algorithm == state.selectedAlgorithm) {
      return existing
    }
    val result = GraphColoringEngine.runAlgorithm(
      graph = state.graph,
      algorithm = state.selectedAlgorithm,
      maxBacktrackingColors = state.maxBacktrackingColors,
    )
    _uiState.update {
      it.copy(
        algorithmResult = result,
        currentStepIndex = 0,
        selectedConnectVertexId = null,
      )
    }
    return result
  }

  fun runAndPlayAlgorithm() {
    val result = prepareAlgorithmIfNeeded()
    if (_uiState.value.isPlaying) {
      pausePlayback()
      return
    }
    if (_uiState.value.currentStepIndex >= result.steps.lastIndex) {
      _uiState.update { it.copy(currentStepIndex = 0) }
    }
    startPlaybackLoop()
  }

  fun pausePlayback() {
    playbackJob?.cancel()
    playbackJob = null
    _uiState.update { it.copy(isPlaying = false) }
  }

  fun nextStep() {
    pausePlayback()
    val result = prepareAlgorithmIfNeeded()
    _uiState.update { state ->
      val next = (state.currentStepIndex + 1).coerceAtMost(result.steps.lastIndex)
      state.copy(currentStepIndex = next)
    }
  }

  fun prevStep() {
    pausePlayback()
    prepareAlgorithmIfNeeded()
    _uiState.update { state ->
      val prev = (state.currentStepIndex - 1).coerceAtLeast(0)
      state.copy(currentStepIndex = prev)
    }
  }

  fun jumpToFinalStep() {
    pausePlayback()
    val result = prepareAlgorithmIfNeeded()
    _uiState.update { it.copy(currentStepIndex = result.steps.lastIndex) }
  }

  fun setPlaybackSpeed(ms: Long) {
    _uiState.update { it.copy(playbackSpeedMs = ms) }
  }

  private fun startPlaybackLoop() {
    playbackJob?.cancel()
    _uiState.update { it.copy(isPlaying = true) }
    playbackJob = viewModelScope.launch {
      while (true) {
        val state = _uiState.value
        val result = state.algorithmResult ?: break
        if (state.currentStepIndex >= result.steps.lastIndex) {
          _uiState.update { it.copy(isPlaying = false) }
          break
        }
        delay(state.playbackSpeedMs)
        _uiState.update { current ->
          val res = current.algorithmResult ?: return@update current.copy(isPlaying = false)
          val nextIdx = (current.currentStepIndex + 1).coerceAtMost(res.steps.lastIndex)
          val finished = nextIdx >= res.steps.lastIndex
          current.copy(currentStepIndex = nextIdx, isPlaying = !finished)
        }
      }
    }
  }

  private fun recomputeBenchmarks(graph: GraphData, maxColors: Int) {
    val greedy = GraphColoringEngine.runGreedyColoring(graph)
    val backtrack = GraphColoringEngine.runBacktrackingColoring(graph, maxColors)
    val welsh = GraphColoringEngine.runWelshPowellColoring(graph)
    _uiState.update {
      it.copy(
        benchmarks = mapOf(
          AlgorithmType.GREEDY to greedy,
          AlgorithmType.BACKTRACKING to backtrack,
          AlgorithmType.WELSH_POWELL to welsh,
        )
      )
    }
  }

  // Quiz actions
  fun selectQuizOption(questionId: Int, optionIndex: Int) {
    _uiState.update { state ->
      if (state.quizState.submittedQuestions.contains(questionId)) return@update state
      val updated = state.quizState.selectedAnswers + (questionId to optionIndex)
      state.copy(quizState = state.quizState.copy(selectedAnswers = updated))
    }
  }

  fun submitQuizQuestion(questionId: Int) {
    _uiState.update { state ->
      if (!state.quizState.selectedAnswers.containsKey(questionId)) return@update state
      val submitted = state.quizState.submittedQuestions + questionId
      val finished = submitted.size == EducationalContent.quizQuestions.size
      state.copy(
        quizState = state.quizState.copy(
          submittedQuestions = submitted,
          isQuizFinished = finished,
        )
      )
    }
  }

  fun resetQuiz() {
    _uiState.update { it.copy(quizState = QuizUiState()) }
  }

  fun updateProjectInfo(updated: ProjectCreditInfo) {
    _uiState.update { it.copy(projectInfo = updated) }
  }
}
