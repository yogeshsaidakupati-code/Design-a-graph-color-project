package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AlgorithmRunResult
import com.example.model.AlgorithmType
import com.example.model.GraphData
import com.example.ui.components.GlassCard
import com.example.ui.components.MetricPill
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.VividViolet

@Composable
fun AlgorithmsScreen(
  currentGraph: GraphData,
  benchmarks: Map<AlgorithmType, AlgorithmRunResult>,
  maxBacktrackingColors: Int,
  onRunInVisualizer: (AlgorithmType) -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 920.dp)
        .fillMaxWidth()
        .verticalScroll(scrollState)
        .padding(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      SectionHeader(
        eyebrow = "Algorithmic Deep Dive",
        title = "Graph Coloring Algorithms",
        subtitle = "Compare Greedy, Backtracking, and Welsh-Powell strategies, time complexities, and live results on \"${currentGraph.name}\".",
      )

      // Live Benchmark on Current Graph
      GlassCard(accentBorder = ElectricCyan.copy(alpha = 0.45f)) {
        Text(
          text = "LIVE RESULT EXPLANATION ON \"${currentGraph.name.uppercase()}\"",
          style = MaterialTheme.typography.labelSmall,
          color = ElectricCyan,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Graph size: ${currentGraph.vertices.size} vertices, ${currentGraph.edges.size} edges (Backtracking limit m = $maxBacktrackingColors).",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(10.dp))

        AlgorithmType.entries.forEach { algo ->
          val res = benchmarks[algo]
          if (res != null) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = algo.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = (if (res.success) MintEmerald else CoralAlert).copy(alpha = 0.16f),
                  ) {
                    Text(
                      text = if (res.success) "${res.colorsUsed} colors • ${res.operationCount} ops" else "Impossible (m=$maxBacktrackingColors)",
                      style = MaterialTheme.typography.labelSmall,
                      color = if (res.success) MintEmerald else CoralAlert,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                  }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = res.summaryExplanation,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      // Detailed Algorithm Cards
      AlgorithmDetailCard(
        icon = Icons.Default.Bolt,
        accent = ElectricCyan,
        algorithm = AlgorithmType.GREEDY,
        howItWorks = "Processes vertices one by one in sequential order. For each vertex, it checks all already-colored neighbors and assigns the smallest color index not used by any neighbor.",
        pseudocode = "for v in V:\n  used = { color[u] | u in adj(v) }\n  color[v] = min c >= 0 not in used",
        resultHint = "Fast heuristic, but color count depends heavily on vertex ordering. Never uses more than Δ(G) + 1 colors.",
        onVisualize = { onRunInVisualizer(AlgorithmType.GREEDY) },
      )

      AlgorithmDetailCard(
        icon = Icons.Default.AccountTree,
        accent = VividViolet,
        algorithm = AlgorithmType.BACKTRACKING,
        howItWorks = "Tries assigning colors 1..m recursively to each vertex. Whenever a vertex has no valid color without conflicting with a neighbor, it backtracks to the previous vertex and tries another color.",
        pseudocode = "solve(i):\n  if i == |V|: return true\n  for c in 1..m:\n    if safe(i, c): color[i]=c; if solve(i+1) return true\n  return false",
        resultHint = "Exact solver: determines with 100% certainty whether an m-coloring exists, finding optimal χ(G) when tested incrementally.",
        onVisualize = { onRunInVisualizer(AlgorithmType.BACKTRACKING) },
      )

      AlgorithmDetailCard(
        icon = Icons.Default.Sort,
        accent = MintEmerald,
        algorithm = AlgorithmType.WELSH_POWELL,
        howItWorks = "Sorts all vertices in descending order of degree (highest connectivity first). Picks the next color and assigns it to the highest-degree uncolored vertex, plus every uncolored vertex down the sorted list not adjacent to any vertex with that color.",
        pseudocode = "sort V by degree descending\nfor each uncolored v:\n  assign next color C\n  for w after v: if w not adj to any C-node, color[w]=C",
        resultHint = "Usually uses fewer colors than basic Greedy because heavily constrained hubs are colored first.",
        onVisualize = { onRunInVisualizer(AlgorithmType.WELSH_POWELL) },
      )

      // Comparison Table
      ComparisonTableCard()

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun AlgorithmDetailCard(
  icon: ImageVector,
  accent: Color,
  algorithm: AlgorithmType,
  howItWorks: String,
  pseudocode: String,
  resultHint: String,
  onVisualize: () -> Unit,
) {
  val isDark = LocalIsDarkTheme.current
  GlassCard(accentBorder = accent.copy(alpha = 0.4f)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = algorithm.displayName,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      MetricPill(label = "Time", value = algorithm.timeComplexity, accent = accent)
    }

    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text = howItWorks,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Spacer(modifier = Modifier.height(10.dp))
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = if (isDark) Color(0xFF090F22) else Color(0xFFF1F5FF),
      border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(
        text = pseudocode,
        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
        color = accent,
        modifier = Modifier.padding(12.dp),
      )
    }

    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text = resultHint,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Spacer(modifier = Modifier.height(12.dp))
    Button(
      onClick = onVisualize,
      modifier = Modifier.testTag("algo_visualize_${algorithm.name.lowercase()}"),
    ) {
      Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text("Visualize ${algorithm.shortName}")
    }
  }
}

@Composable
private fun ComparisonTableCard() {
  val rows = listOf(
    listOf("Feature", "Greedy", "Backtracking", "Welsh-Powell"),
    listOf("Working Principle", "Colors vertices sequentially with lowest unused neighbor color", "Depth-first recursive search with constraint pruning", "Sorts vertices by degree descending; colors independent sets"),
    listOf("Advantages", "Very fast, simple to implement, low memory", "Guaranteed exact m-coloring or proves impossibility", "Handles dense hubs early; often beats basic Greedy"),
    listOf("Disadvantages", "Not optimal; sensitive to vertex input order", "Exponential worst-case runtime on dense graphs", "Still heuristic; not guaranteed optimal on all graphs"),
    listOf("Time Complexity", "O(V² + E)", "O(m^V)", "O(V² + V log V)"),
    listOf("Colors Used", "≤ Δ(G) + 1 (Heuristic)", "Exact ≤ m (Optimal if minimal m)", "Often ≤ Greedy (Heuristic)"),
  )

  GlassCard(accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)) {
    Text(
      text = "ALGORITHM COMPARISON TABLE",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.primary,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = "Side-by-Side Theoretical & Practical Comparison",
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Spacer(modifier = Modifier.height(10.dp))

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
    ) {
      rows.forEachIndexed { rIdx, cols ->
        val isHeader = rIdx == 0
        Row(
          modifier = Modifier
            .background(
              if (isHeader) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
              else if (rIdx % 2 == 1) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
              else Color.Transparent
            )
            .padding(vertical = 10.dp, horizontal = 8.dp),
        ) {
          val widths = listOf(130.dp, 190.dp, 195.dp, 200.dp)
          cols.forEachIndexed { cIdx, cellText ->
            Text(
              text = cellText,
              style = if (isHeader || cIdx == 0) {
                MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
              } else {
                MaterialTheme.typography.bodyMedium
              },
              color = if (isHeader) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
              modifier = Modifier
                .width(widths[cIdx])
                .padding(end = 10.dp),
            )
          }
        }
        if (rIdx < rows.lastIndex) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
        }
      }
    }
  }
}
