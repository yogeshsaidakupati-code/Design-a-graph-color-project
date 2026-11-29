package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ProjectCreditInfo
import com.example.ui.components.AcademicFooter
import com.example.ui.components.GlassCard
import com.example.ui.theme.BorderDarkGlow
import com.example.ui.theme.BorderLightGlow
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GraphVertexPalette
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.VividViolet
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
  projectInfo: ProjectCreditInfo,
  onStartVisualization: () -> Unit,
  onLearnMore: () -> Unit,
  onOpenTutorial: () -> Unit,
  onOpenAlgorithms: () -> Unit,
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
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Hero Section Card
      GlassCard(
        accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "DATA STRUCTURES & GRAPH THEORY",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = stringResource(R.string.hero_title),
          style = MaterialTheme.typography.displayLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = stringResource(R.string.hero_subtitle),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.primary,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = "Graph coloring assigns colors to vertices so no two connected vertices share the same color. Design custom graphs, experiment manually, and watch Greedy, Backtracking, and Welsh-Powell algorithms solve them step by step.",
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Animated Hero Graph Canvas
        AnimatedHeroSampleGraph(
          modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Primary & Secondary CTAs
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Button(
            onClick = onStartVisualization,
            modifier = Modifier
              .weight(1f)
              .height(50.dp)
              .testTag("home_start_visualization_button"),
            contentPadding = PaddingValues(horizontal = 16.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          ) {
            Icon(
              imageVector = Icons.Default.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.btn_start_visualization),
              maxLines = 1,
            )
          }

          OutlinedButton(
            onClick = onLearnMore,
            modifier = Modifier
              .weight(1f)
              .height(50.dp)
              .testTag("home_learn_more_button"),
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.MenuBook,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.btn_learn_more),
              maxLines = 1,
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
          onClick = onOpenTutorial,
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("home_tutorial_button"),
        ) {
          Icon(
            imageVector = Icons.Default.TouchApp,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Launch Interactive 5-Step Tutorial")
        }
      }

      // Key Capabilities Grid
      Text(
        text = "What You Can Explore",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )

      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FeatureHighlightCard(
          icon = Icons.Default.Hub,
          accent = ElectricCyan,
          title = "Interactive Graph Editor",
          description = "Tap to add nodes, connect edges, drag vertices freely, paint colors manually with live conflict detection, or generate random graphs.",
          actionLabel = "Open Visualizer",
          onClick = onStartVisualization,
        )
        FeatureHighlightCard(
          icon = Icons.Default.CompareArrows,
          accent = VividViolet,
          title = "3 Step-by-Step Coloring Algorithms",
          description = "Play, pause, and step backward or forward through Greedy Coloring, Backtracking (with m-color limit), and Welsh-Powell degree sorting.",
          actionLabel = "Compare Algorithms",
          onClick = onOpenAlgorithms,
        )
        FeatureHighlightCard(
          icon = Icons.Default.Quiz,
          accent = MintEmerald,
          title = "Visual Theory Diagrams & 5-Question Quiz",
          description = "Understand Chromatic Number χ(G), test your skills with instant feedback explanations, and load 5 real-world scenarios.",
          actionLabel = "Explore Concepts & Quiz",
          onClick = onLearnMore,
        )
      }

      AcademicFooter(projectInfo = projectInfo)
      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun AnimatedHeroSampleGraph(modifier: Modifier = Modifier) {
  val isDark = LocalIsDarkTheme.current
  val textMeasurer = rememberTextMeasurer()

  // Cycle through valid 3-colorings smoothly so the hero graph feels alive
  val palettesCycle = remember {
    listOf(
      listOf(0, 1, 2, 0, 1, 3),
      listOf(1, 3, 0, 1, 2, 4),
      listOf(3, 0, 1, 3, 4, 2),
      listOf(4, 2, 3, 4, 0, 1),
    )
  }
  var phase by remember { mutableIntStateOf(0) }
  LaunchedEffect(Unit) {
    while (true) {
      delay(1800L)
      phase = (phase + 1) % palettesCycle.size
    }
  }

  val infiniteTransition = rememberInfiniteTransition(label = "hero_graph_anim")
  val activePulse by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(2400, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "edge_pulse",
  )

  val currentMapping = palettesCycle[phase]
  val animatedColors = (0 until 6).map { idx ->
    val target = GraphVertexPalette[currentMapping[idx]].fill
    animateColorAsState(
      targetValue = target,
      animationSpec = tween(700),
      label = "node_color_$idx",
    ).value
  }

  val nodes = remember {
    listOf(
      Offset(0.50f, 0.18f), // 0 top
      Offset(0.22f, 0.42f), // 1 left-top
      Offset(0.78f, 0.42f), // 2 right-top
      Offset(0.50f, 0.52f), // 3 center
      Offset(0.28f, 0.82f), // 4 left-bottom
      Offset(0.72f, 0.82f), // 5 right-bottom
    )
  }
  val edges = remember {
    listOf(
      0 to 1, 0 to 2, 1 to 3, 2 to 3,
      1 to 4, 2 to 5, 3 to 4, 3 to 5, 4 to 5,
    )
  }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = if (isDark) Color(0xFF090F22) else Color(0xFFF1F5FF),
    border = BorderStroke(1.dp, if (isDark) BorderDarkGlow else BorderLightGlow),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        // Draw glowing edges
        edges.forEachIndexed { eIdx, (u, v) ->
          val p1 = Offset(nodes[u].x * size.width, nodes[u].y * size.height)
          val p2 = Offset(nodes[v].x * size.width, nodes[v].y * size.height)

          drawLine(
            color = if (isDark) Color(0xFF334155) else Color(0xFF94A3B8),
            start = p1,
            end = p2,
            strokeWidth = 2.4.dp.toPx(),
            cap = StrokeCap.Round,
          )

          // Traveling cyan/violet photon along every edge
          val t = (activePulse + eIdx * 0.14f) % 1f
          val px = p1.x + (p2.x - p1.x) * t
          val py = p1.y + (p2.y - p1.y) * t
          drawCircle(
            color = ElectricCyan.copy(alpha = 0.75f),
            radius = 3.2.dp.toPx(),
            center = Offset(px, py),
          )
        }

        // Draw colored nodes
        val nodeR = 19.dp.toPx()
        nodes.forEachIndexed { idx, norm ->
          val center = Offset(norm.x * size.width, norm.y * size.height)
          val fill = animatedColors[idx]

          drawCircle(
            color = fill.copy(alpha = 0.24f),
            radius = nodeR * 1.42f,
            center = center,
          )
          drawCircle(
            color = fill,
            radius = nodeR,
            center = center,
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.45f),
            radius = nodeR,
            center = center,
            style = Stroke(width = 1.5.dp.toPx()),
          )

          val label = "V$idx"
          val layout = textMeasurer.measure(
            text = label,
            style = TextStyle(
              fontFamily = MonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              color = GraphVertexPalette[currentMapping[idx]].contentOnFill,
            ),
          )
          drawText(
            textLayoutResult = layout,
            topLeft = Offset(
              center.x - layout.size.width / 2f,
              center.y - layout.size.height / 2f,
            ),
          )
        }
      }

      Surface(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(10.dp),
        shape = RoundedCornerShape(10.dp),
        color = if (isDark) Color(0xB30F172A) else Color(0xE6FFFFFF),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
      ) {
        Text(
          text = "Valid χ = 3 • Live Preview",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }
    }
  }
}

@Composable
private fun FeatureHighlightCard(
  icon: ImageVector,
  accent: Color,
  title: String,
  description: String,
  actionLabel: String,
  onClick: () -> Unit,
) {
  GlassCard(accentBorder = accent.copy(alpha = 0.35f)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top,
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(CircleShape)
          .background(
            Brush.linearGradient(listOf(accent.copy(alpha = 0.25f), DeepPurple.copy(alpha = 0.25f)))
          ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = accent,
          modifier = Modifier.size(22.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = description,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
          onClick = onClick,
          border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        ) {
          Text(actionLabel, color = accent)
        }
      }
    }
  }
}
