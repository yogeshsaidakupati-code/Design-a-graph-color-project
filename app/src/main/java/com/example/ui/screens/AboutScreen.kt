package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.algorithm.EducationalContent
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
import com.example.viewmodel.QuizUiState

@Composable
fun AboutScreen(
  quizState: QuizUiState,
  onSelectQuizOption: (Int, Int) -> Unit,
  onSubmitQuizQuestion: (Int) -> Unit,
  onResetQuiz: () -> Unit,
  onNavigateToApplications: () -> Unit,
  onNavigateToVisualizer: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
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
        eyebrow = "Foundations & Self-Check",
        title = "About Graph Coloring",
        subtitle = "Learn the core theory with visual diagrams, then test your understanding in the 5-question quiz.",
      )

      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          icon = { Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) },
          modifier = Modifier.testTag("about_tab_concepts"),
        ) {
          Text("Concepts & Diagrams")
        }
        SegmentedButton(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          icon = { Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp)) },
          modifier = Modifier.testTag("about_tab_quiz"),
        ) {
          Text("5-Question Quiz")
        }
      }

      if (selectedTab == 0) {
        ConceptsSection(
          onNavigateToApplications = onNavigateToApplications,
          onNavigateToVisualizer = onNavigateToVisualizer,
        )
      } else {
        QuizSection(
          quizState = quizState,
          onSelectOption = onSelectQuizOption,
          onSubmitQuestion = onSubmitQuizQuestion,
          onResetQuiz = onResetQuiz,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun ConceptsSection(
  onNavigateToApplications: () -> Unit,
  onNavigateToVisualizer: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    // 1. What is Graph Coloring?
    GlassCard {
      Text(
        text = "1. What is Graph Coloring?",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Graph coloring is the problem of assigning labels (called colors) to elements of a graph subject to certain constraints. In standard coloring, no two connected elements may share the same color.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(12.dp))
      ConceptMiniDiagram(mode = DiagramMode.PROPER_COLORING, modifier = Modifier.fillMaxWidth().height(130.dp))
    }

    // 2. What is a Graph?
    GlassCard {
      Text(
        text = "2. What is a Graph? G = (V, E)",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "A graph G = (V, E) is a non-linear data structure made of a finite set of Vertices V (nodes/entities) and a set of Edges E (lines connecting pairs of vertices to represent relationships or conflicts).",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
      ) {
        Text(
          text = "V = {A, B, C, D}   |   E = {(A,B), (B,C), (C,D), (A,D)}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(12.dp),
        )
      }
    }

    // 3. What are Vertices and Edges?
    GlassCard {
      Text(
        text = "3. What are Vertices and Edges?",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "• Vertex (Node): Represents an object such as a course, city, variable, or cell tower.\n" +
          "• Edge (Link): Connects two adjacent vertices to show they interact or conflict.\n" +
          "• Degree deg(v): The total number of edges connected to vertex v.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(12.dp))
      ConceptMiniDiagram(mode = DiagramMode.VERTEX_DEGREE, modifier = Modifier.fillMaxWidth().height(130.dp))
    }

    // 4. What is Vertex Coloring? (Valid vs Invalid)
    GlassCard {
      Text(
        text = "4. What is Vertex Coloring?",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Vertex coloring assigns one color to each vertex so that every edge (u, v) connects two differently colored endpoints: color(u) ≠ color(v). Below, compare a Valid coloring vs. an Invalid conflict.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(12.dp))
      ConceptMiniDiagram(mode = DiagramMode.VALID_VS_INVALID, modifier = Modifier.fillMaxWidth().height(145.dp))
    }

    // 5. What is Chromatic Number?
    GlassCard {
      Text(
        text = "5. What is Chromatic Number χ(G)?",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "The Chromatic Number χ(G) is the smallest number of colors needed for a valid vertex coloring of graph G. Finding χ(G) for arbitrary graphs is a famous NP-complete problem in Computer Science.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(12.dp))
      ConceptMiniDiagram(mode = DiagramMode.CHROMATIC_EXAMPLES, modifier = Modifier.fillMaxWidth().height(140.dp))
    }

    // 6. Real-World Applications summary
    GlassCard(accentBorder = MintEmerald.copy(alpha = 0.45f)) {
      Text(
        text = "6. Why Does Graph Coloring Matter?",
        style = MaterialTheme.typography.titleLarge,
        color = MintEmerald,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Whenever you must schedule events without clashes, assign CPU registers to variables, color maps with minimal inks, or prevent Wi-Fi/cellular interference, you are solving a graph coloring problem!",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(12.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = onNavigateToVisualizer) {
          Text("Try in Visualizer")
        }
        OutlinedButton(onClick = onNavigateToApplications) {
          Text("See 5 Applications")
        }
      }
    }
  }
}

private enum class DiagramMode {
  PROPER_COLORING,
  VERTEX_DEGREE,
  VALID_VS_INVALID,
  CHROMATIC_EXAMPLES,
}

@Composable
private fun ConceptMiniDiagram(
  mode: DiagramMode,
  modifier: Modifier = Modifier,
) {
  val isDark = LocalIsDarkTheme.current
  val textMeasurer = rememberTextMeasurer()
  val bg = if (isDark) Color(0xFF0A1124) else Color(0xFFF1F5FF)
  val edgeColor = if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8)
  val labelColor = if (isDark) Color(0xFFE2E8F0) else Color(0xFF0F172A)

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = bg,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val r = 16.dp.toPx()

      fun drawNode(x: Float, y: Float, fill: Color, text: String, textColor: Color = Color.White) {
        val c = Offset(x, y)
        drawCircle(color = fill, radius = r, center = c)
        drawCircle(
          color = Color.White.copy(alpha = 0.4f),
          radius = r,
          center = c,
          style = Stroke(width = 1.4.dp.toPx()),
        )
        val layout = textMeasurer.measure(
          text = text,
          style = TextStyle(
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = textColor,
          ),
        )
        drawText(
          textLayoutResult = layout,
          topLeft = Offset(c.x - layout.size.width / 2f, c.y - layout.size.height / 2f),
        )
      }

      fun drawCaption(text: String, x: Float, y: Float, color: Color = labelColor) {
        val layout = textMeasurer.measure(
          text = text,
          style = TextStyle(
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = color,
          ),
        )
        drawText(
          textLayoutResult = layout,
          topLeft = Offset(x - layout.size.width / 2f, y - layout.size.height / 2f),
        )
      }

      when (mode) {
        DiagramMode.PROPER_COLORING -> {
          val pts = listOf(
            Offset(size.width * 0.22f, size.height * 0.50f),
            Offset(size.width * 0.44f, size.height * 0.26f),
            Offset(size.width * 0.44f, size.height * 0.74f),
            Offset(size.width * 0.68f, size.height * 0.50f),
            Offset(size.width * 0.85f, size.height * 0.50f),
          )
          val cols = listOf(0, 1, 2, 0, 1)
          listOf(0 to 1, 0 to 2, 1 to 2, 1 to 3, 2 to 3, 3 to 4).forEach { (a, b) ->
            drawLine(edgeColor, pts[a], pts[b], strokeWidth = 2.4.dp.toPx())
          }
          pts.forEachIndexed { idx, offset ->
            val opt = GraphVertexPalette[cols[idx]]
            drawNode(offset.x, offset.y, opt.fill, "V$idx", opt.contentOnFill)
          }
        }

        DiagramMode.VERTEX_DEGREE -> {
          val center = Offset(size.width * 0.35f, size.height * 0.50f)
          val neighbors = listOf(
            Offset(size.width * 0.16f, size.height * 0.24f),
            Offset(size.width * 0.16f, size.height * 0.76f),
            Offset(size.width * 0.56f, size.height * 0.26f),
            Offset(size.width * 0.56f, size.height * 0.74f),
          )
          neighbors.forEach { n ->
            drawLine(ElectricCyan, center, n, strokeWidth = 2.6.dp.toPx())
            drawNode(n.x, n.y, VividViolet, "N")
          }
          drawNode(center.x, center.y, ElectricCyan, "V", Color(0xFF042F2E))
          drawCaption("deg(V) = 4 edges", size.width * 0.77f, size.height * 0.50f, ElectricCyan)
        }

        DiagramMode.VALID_VS_INVALID -> {
          // Left: Valid
          val l1 = Offset(size.width * 0.14f, size.height * 0.35f)
          val l2 = Offset(size.width * 0.36f, size.height * 0.35f)
          val l3 = Offset(size.width * 0.25f, size.height * 0.65f)
          drawLine(edgeColor, l1, l2, strokeWidth = 2.4.dp.toPx())
          drawLine(edgeColor, l2, l3, strokeWidth = 2.4.dp.toPx())
          drawLine(edgeColor, l1, l3, strokeWidth = 2.4.dp.toPx())
          drawNode(l1.x, l1.y, GraphVertexPalette[0].fill, "C1", GraphVertexPalette[0].contentOnFill)
          drawNode(l2.x, l2.y, GraphVertexPalette[1].fill, "C2", GraphVertexPalette[1].contentOnFill)
          drawNode(l3.x, l3.y, GraphVertexPalette[3].fill, "C4", GraphVertexPalette[3].contentOnFill)
          drawCaption("VALID ✓", size.width * 0.25f, size.height * 0.87f, MintEmerald)

          // Right: Invalid
          val r1 = Offset(size.width * 0.64f, size.height * 0.35f)
          val r2 = Offset(size.width * 0.86f, size.height * 0.35f)
          val r3 = Offset(size.width * 0.75f, size.height * 0.65f)
          drawLine(CoralAlert, r1, r2, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
          drawLine(edgeColor, r2, r3, strokeWidth = 2.4.dp.toPx())
          drawLine(edgeColor, r1, r3, strokeWidth = 2.4.dp.toPx())
          drawNode(r1.x, r1.y, GraphVertexPalette[0].fill, "C1", GraphVertexPalette[0].contentOnFill)
          drawNode(r2.x, r2.y, GraphVertexPalette[0].fill, "C1", GraphVertexPalette[0].contentOnFill)
          drawNode(r3.x, r3.y, GraphVertexPalette[1].fill, "C2", GraphVertexPalette[1].contentOnFill)
          drawCaption("CONFLICT ✗", size.width * 0.75f, size.height * 0.87f, CoralAlert)
        }

        DiagramMode.CHROMATIC_EXAMPLES -> {
          // C4 (x=2)
          val cPts = listOf(
            Offset(size.width * 0.14f, size.height * 0.24f),
            Offset(size.width * 0.30f, size.height * 0.24f),
            Offset(size.width * 0.30f, size.height * 0.60f),
            Offset(size.width * 0.14f, size.height * 0.60f),
          )
          listOf(0 to 1, 1 to 2, 2 to 3, 0 to 3).forEach { (a, b) ->
            drawLine(edgeColor, cPts[a], cPts[b], strokeWidth = 2.dp.toPx())
          }
          listOf(0, 1, 0, 1).forEachIndexed { i, col ->
            val opt = GraphVertexPalette[col]
            drawNode(cPts[i].x, cPts[i].y, opt.fill, "${col + 1}", opt.contentOnFill)
          }
          drawCaption("C4: χ = 2", size.width * 0.22f, size.height * 0.84f, ElectricCyan)

          // K3 (x=3)
          val kPts = listOf(
            Offset(size.width * 0.74f, size.height * 0.22f),
            Offset(size.width * 0.62f, size.height * 0.60f),
            Offset(size.width * 0.86f, size.height * 0.60f),
          )
          listOf(0 to 1, 1 to 2, 0 to 2).forEach { (a, b) ->
            drawLine(edgeColor, kPts[a], kPts[b], strokeWidth = 2.dp.toPx())
          }
          listOf(0, 1, 2).forEachIndexed { i, col ->
            val opt = GraphVertexPalette[col]
            drawNode(kPts[i].x, kPts[i].y, opt.fill, "${col + 1}", opt.contentOnFill)
          }
          drawCaption("K3: χ = 3", size.width * 0.74f, size.height * 0.84f, AmberGold)
        }
      }
    }
  }
}

@Composable
private fun QuizSection(
  quizState: QuizUiState,
  onSelectOption: (Int, Int) -> Unit,
  onSubmitQuestion: (Int) -> Unit,
  onResetQuiz: () -> Unit,
) {
  val questions = EducationalContent.quizQuestions

  GlassCard(accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column {
        Text(
          text = "Knowledge Check",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "Answered ${quizState.submittedQuestions.size} of ${questions.size} • Score: ${quizState.correctCount}/${questions.size}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      OutlinedButton(
        onClick = onResetQuiz,
        modifier = Modifier.testTag("quiz_reset_button"),
      ) {
        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Reset")
      }
    }
    Spacer(modifier = Modifier.height(10.dp))
    LinearProgressIndicator(
      progress = { quizState.submittedQuestions.size.toFloat() / questions.size },
      modifier = Modifier
        .fillMaxWidth()
        .height(6.dp)
        .clip(RoundedCornerShape(3.dp)),
    )
  }

  questions.forEach { q ->
    val selected = quizState.selectedAnswers[q.id]
    val isSubmitted = quizState.submittedQuestions.contains(q.id)
    val isCorrect = isSubmitted && selected == q.correctIndex

    GlassCard(
      accentBorder = when {
        !isSubmitted -> null
        isCorrect -> MintEmerald.copy(alpha = 0.65f)
        else -> CoralAlert.copy(alpha = 0.65f)
      },
    ) {
      Text(
        text = "Question ${q.id} of ${questions.size}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = q.question,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(10.dp))

      q.options.forEachIndexed { idx, optionText ->
        val isChosen = selected == idx
        val isOptionCorrect = idx == q.correctIndex
        val rowBg = when {
          !isSubmitted && isChosen -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
          isSubmitted && isOptionCorrect -> MintEmerald.copy(alpha = 0.18f)
          isSubmitted && isChosen && !isOptionCorrect -> CoralAlert.copy(alpha = 0.18f)
          else -> Color.Transparent
        }

        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = !isSubmitted) { onSelectOption(q.id, idx) }
            .testTag("quiz_q${q.id}_opt$idx"),
          shape = RoundedCornerShape(12.dp),
          color = rowBg,
          border = BorderStroke(
            width = 1.dp,
            color = if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
          ),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            RadioButton(
              selected = isChosen,
              onClick = if (isSubmitted) null else ({ onSelectOption(q.id, idx) }),
            )
            Text(
              text = optionText,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
            if (isSubmitted && isOptionCorrect) {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Correct option",
                tint = MintEmerald,
                modifier = Modifier.size(18.dp),
              )
            } else if (isSubmitted && isChosen) {
              Icon(
                imageVector = Icons.Default.Cancel,
                contentDescription = "Incorrect option",
                tint = CoralAlert,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      if (!isSubmitted) {
        Button(
          onClick = { onSubmitQuestion(q.id) },
          enabled = selected != null,
          modifier = Modifier.testTag("quiz_submit_${q.id}"),
        ) {
          Text("Check Answer")
        }
      } else {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = (if (isCorrect) MintEmerald else CoralAlert).copy(alpha = 0.14f),
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(
              text = if (isCorrect) "Correct!" else "Not quite — Answer: ${q.options[q.correctIndex]}",
              style = MaterialTheme.typography.labelLarge,
              color = if (isCorrect) MintEmerald else CoralAlert,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = q.explanation,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }

  if (quizState.isQuizFinished) {
    GlassCard(accentBorder = MintEmerald) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(MintEmerald.copy(alpha = 0.2f)),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "${quizState.correctCount}/5",
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
            color = MintEmerald,
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (quizState.correctCount >= 4) "Excellent Mastery!" else "Quiz Complete!",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "You scored ${quizState.correctCount} out of ${questions.size} on Graph Coloring fundamentals.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
