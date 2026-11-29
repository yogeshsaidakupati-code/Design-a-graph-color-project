package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.algorithm.EducationalContent
import com.example.algorithm.GraphColoringEngine
import com.example.model.ApplicationScenario
import com.example.model.GraphData
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GraphVertexPalette
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.VividViolet

@Composable
fun ApplicationsScreen(
  onLoadScenarioInVisualizer: (GraphData) -> Unit,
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
        eyebrow = "Real-World Impact",
        title = "Applications of Graph Coloring",
        subtitle = "Explore how scheduling, compilers, cartography, and wireless networks map directly to Graph Coloring — and load any model into the Visualizer.",
      )

      EducationalContent.applicationScenarios.forEachIndexed { idx, scenario ->
        val (icon, accent) = when (scenario.id) {
          "timetable" -> Icons.Default.CalendarMonth to ElectricCyan
          "map" -> Icons.Default.Map to MintEmerald
          "register" -> Icons.Default.Memory to VividViolet
          "exam" -> Icons.Default.EventNote to AmberGold
          else -> Icons.Default.CellTower to CoralAlert
        }

        ApplicationCard(
          index = idx + 1,
          scenario = scenario,
          icon = icon,
          accent = accent,
          onLoadInVisualizer = { onLoadScenarioInVisualizer(scenario.sampleGraph) },
        )
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun ApplicationCard(
  index: Int,
  scenario: ApplicationScenario,
  icon: ImageVector,
  accent: Color,
  onLoadInVisualizer: () -> Unit,
) {
  val solvedResult = remember(scenario.id) {
    GraphColoringEngine.runWelshPowellColoring(scenario.sampleGraph)
  }

  GlassCard(accentBorder = accent.copy(alpha = 0.42f)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier = Modifier
          .size(46.dp)
          .clip(CircleShape)
          .background(accent.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = scenario.title,
          tint = accent,
          modifier = Modifier.size(24.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "APPLICATION 0$index",
          style = MaterialTheme.typography.labelSmall,
          color = accent,
        )
        Text(
          text = scenario.title,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = scenario.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Mini solved graph illustration
    MiniSolvedScenarioDiagram(
      graph = scenario.sampleGraph,
      colors = solvedResult.finalColors,
      colorsUsed = solvedResult.colorsUsed,
      modifier = Modifier
        .fillMaxWidth()
        .height(145.dp),
    )

    Spacer(modifier = Modifier.height(12.dp))

    MappingBullet(label = "Vertices (V)", value = scenario.verticesMeaning, accent = accent)
    MappingBullet(label = "Edges (E)", value = scenario.edgesMeaning, accent = accent)
    MappingBullet(label = "Colors (C)", value = scenario.colorsMeaning, accent = accent)

    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = scenario.realWorldExample,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Spacer(modifier = Modifier.height(12.dp))
    Button(
      onClick = onLoadInVisualizer,
      modifier = Modifier.testTag("app_load_${scenario.id}"),
    ) {
      Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text("Load \"${scenario.sampleGraph.name}\" in Visualizer")
    }
  }
}

@Composable
private fun MappingBullet(label: String, value: String, accent: Color) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 2.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Text(
      text = "$label: ",
      style = MaterialTheme.typography.labelLarge,
      color = accent,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
  }
}

@Composable
private fun MiniSolvedScenarioDiagram(
  graph: GraphData,
  colors: Map<Int, Int>,
  colorsUsed: Int,
  modifier: Modifier = Modifier,
) {
  val isDark = LocalIsDarkTheme.current
  val textMeasurer = rememberTextMeasurer()
  val bg = if (isDark) Color(0xFF0A1124) else Color(0xFFF1F5FF)
  val edgeColor = if (isDark) Color(0xFF475569) else Color(0xFF94A3B8)

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = bg,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val vMap = graph.vertices.associateBy { it.id }
        graph.edges.forEach { edge ->
          val u = vMap[edge.u] ?: return@forEach
          val v = vMap[edge.v] ?: return@forEach
          drawLine(
            color = edgeColor,
            start = Offset(u.nx * size.width, u.ny * size.height),
            end = Offset(v.nx * size.width, v.ny * size.height),
            strokeWidth = 2.dp.toPx(),
          )
        }
        val radius = 16.dp.toPx()
        graph.vertices.forEach { vertex ->
          val c = Offset(vertex.nx * size.width, vertex.ny * size.height)
          val opt = GraphVertexPalette[(colors[vertex.id] ?: 0) % GraphVertexPalette.size]
          drawCircle(color = opt.fill, radius = radius, center = c)
          drawCircle(
            color = Color.White.copy(alpha = 0.45f),
            radius = radius,
            center = c,
            style = Stroke(width = 1.4.dp.toPx()),
          )
          val layout = textMeasurer.measure(
            text = vertex.label,
            style = TextStyle(
              fontFamily = MonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = if (vertex.label.length > 3) 8.sp else 10.sp,
              color = opt.contentOnFill,
            ),
          )
          drawText(
            textLayoutResult = layout,
            topLeft = Offset(c.x - layout.size.width / 2f, c.y - layout.size.height / 2f),
          )
        }
      }

      Surface(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(8.dp),
        shape = RoundedCornerShape(8.dp),
        color = if (isDark) Color(0xCC0F172A) else Color(0xE6FFFFFF),
      ) {
        Text(
          text = "Solved in $colorsUsed colors",
          style = MaterialTheme.typography.labelSmall,
          color = MintEmerald,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }
    }
  }
}
