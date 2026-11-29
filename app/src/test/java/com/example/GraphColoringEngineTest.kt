package com.example

import com.example.algorithm.EducationalContent
import com.example.algorithm.GraphColoringEngine
import com.example.model.Edge
import com.example.model.GraphData
import com.example.model.Vertex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GraphColoringEngineTest {

  private fun assertProperColoring(graph: GraphData, colors: Map<Int, Int>) {
    assertEquals(graph.vertices.size, colors.size)
    val conflicts = GraphColoringEngine.findConflicts(graph, colors)
    assertTrue("Expected zero conflicts, got $conflicts", conflicts.isEmpty())
  }

  @Test
  fun `bipartite trap shows Welsh-Powell uses 2 colors while Greedy uses 3`() {
    val trap = EducationalContent.presetGraphs.first()
    val greedy = GraphColoringEngine.runGreedyColoring(trap)
    val welsh = GraphColoringEngine.runWelshPowellColoring(trap)
    val backtrack2 = GraphColoringEngine.runBacktrackingColoring(trap, maxColors = 2)

    assertProperColoring(trap, greedy.finalColors)
    assertProperColoring(trap, welsh.finalColors)
    assertProperColoring(trap, backtrack2.finalColors)

    assertEquals(3, greedy.colorsUsed)
    assertEquals(2, welsh.colorsUsed)
    assertTrue(backtrack2.success)
    assertEquals(2, backtrack2.colorsUsed)
  }

  @Test
  fun `backtracking detects impossible m-coloring on K4 with m=3`() {
    val k4 = GraphData(
      name = "K4",
      vertices = (0..3).map { Vertex(it, "V$it", 0.5f, 0.5f) },
      edges = listOf(
        Edge(0, 1), Edge(0, 2), Edge(0, 3),
        Edge(1, 2), Edge(1, 3), Edge(2, 3),
      ),
    )

    val failResult = GraphColoringEngine.runBacktrackingColoring(k4, maxColors = 3)
    assertFalse(failResult.success)

    val okResult = GraphColoringEngine.runBacktrackingColoring(k4, maxColors = 4)
    assertTrue(okResult.success)
    assertEquals(4, okResult.colorsUsed)
    assertProperColoring(k4, okResult.finalColors)
  }

  @Test
  fun `all preset graphs and application scenarios produce conflict-free colorings`() {
    val allGraphs = EducationalContent.presetGraphs +
      EducationalContent.applicationScenarios.map { it.sampleGraph }

    for (graph in allGraphs) {
      val greedy = GraphColoringEngine.runGreedyColoring(graph)
      val welsh = GraphColoringEngine.runWelshPowellColoring(graph)
      val backtrack = GraphColoringEngine.runBacktrackingColoring(graph, maxColors = 5)

      assertProperColoring(graph, greedy.finalColors)
      assertProperColoring(graph, welsh.finalColors)
      assertTrue("${graph.name} should be 5-colorable", backtrack.success)
      assertProperColoring(graph, backtrack.finalColors)
    }
  }

  @Test
  fun `random graph generator creates connected valid coloring`() {
    val random = GraphColoringEngine.generateRandomGraph(vertexCount = 7)
    assertEquals(7, random.vertices.size)
    assertTrue(random.edges.size >= 6)
    val welsh = GraphColoringEngine.runWelshPowellColoring(random)
    assertProperColoring(random, welsh.finalColors)
  }
}
