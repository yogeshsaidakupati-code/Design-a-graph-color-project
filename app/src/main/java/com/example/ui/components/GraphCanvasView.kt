package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Edge
import com.example.model.EditorTool
import com.example.model.GraphData
import com.example.model.Vertex
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderDarkGlow
import com.example.ui.theme.BorderLightGlow
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GraphVertexPalette
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.UncoloredVertexDark
import com.example.ui.theme.UncoloredVertexLight
import kotlin.math.hypot

@Composable
fun GraphCanvasView(
  graph: GraphData,
  vertexColors: Map<Int, Int>,
  conflicts: Set<Edge>,
  editorTool: EditorTool,
  selectedConnectVertexId: Int?,
  activeVertexId: Int?,
  checkingVertexIds: Set<Int>,
  conflictVertexIds: Set<Int>,
  isBacktrackStep: Boolean,
  interactive: Boolean = true,
  onAddVertex: (Float, Float) -> Unit = { _, _ -> },
  onVertexTap: (Int) -> Unit = {},
  onMoveVertex: (Int, Float, Float) -> Unit = { _, _, _ -> },
  onDeleteEdge: (Edge) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val isDark = LocalIsDarkTheme.current
  val density = LocalDensity.current
  val textMeasurer = rememberTextMeasurer()

  val vertexRadiusPx = with(density) { 21.dp.toPx() }
  val hitRadiusPx = with(density) { 30.dp.toPx() }
  val edgeHitPx = with(density) { 18.dp.toPx() }

  var canvasSize by remember { mutableStateOf(IntSize.Zero) }
  var draggingVertexId by remember { mutableStateOf<Int?>(null) }

  val latestGraph by rememberUpdatedState(graph)
  val latestTool by rememberUpdatedState(editorTool)
  val latestOnAddVertex by rememberUpdatedState(onAddVertex)
  val latestOnVertexTap by rememberUpdatedState(onVertexTap)
  val latestOnMoveVertex by rememberUpdatedState(onMoveVertex)
  val latestOnDeleteEdge by rememberUpdatedState(onDeleteEdge)

  val infiniteTransition = rememberInfiniteTransition(label = "graph_pulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 1.0f,
    targetValue = 1.28f,
    animationSpec = infiniteRepeatable(
      animation = tween(900),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulse_scale",
  )

  val canvasBg = if (isDark) Color(0xFF0A1124) else Color(0xFFF8FAFF)
  val gridColor = if (isDark) Color(0x1F38BDF8) else Color(0x1E4F46E5)
  val normalEdgeColor = if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8)
  val uncoloredFill = if (isDark) UncoloredVertexDark else UncoloredVertexLight
  val uncoloredText = if (isDark) Color(0xFFE2E8F0) else Color(0xFF0F172A)

  Surface(
    modifier = modifier.testTag("graph_canvas_surface"),
    shape = MaterialTheme.shapes.large,
    color = canvasBg,
    border = BorderStroke(1.2.dp, if (isDark) BorderDarkGlow else BorderLightGlow),
    tonalElevation = 4.dp,
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Canvas(
        modifier = Modifier
          .fillMaxSize()
          .onSizeChanged { canvasSize = it }
          .then(
            if (!interactive) {
              Modifier
            } else if (editorTool == EditorTool.MOVE) {
              Modifier.pointerInput(editorTool) {
                detectDragGestures(
                  onDragStart = { startOffset ->
                    if (canvasSize.width == 0 || canvasSize.height == 0) return@detectDragGestures
                    val hit = findVertexAt(
                      offset = startOffset,
                      vertices = latestGraph.vertices,
                      size = canvasSize,
                      hitRadius = hitRadiusPx,
                    )
                    draggingVertexId = hit?.id
                  },
                  onDragEnd = { draggingVertexId = null },
                  onDragCancel = { draggingVertexId = null },
                  onDrag = { change, _ ->
                    val vId = draggingVertexId ?: return@detectDragGestures
                    if (canvasSize.width == 0 || canvasSize.height == 0) return@detectDragGestures
                    change.consume()
                    val nx = (change.position.x / canvasSize.width).coerceIn(0.07f, 0.93f)
                    val ny = (change.position.y / canvasSize.height).coerceIn(0.09f, 0.91f)
                    latestOnMoveVertex(vId, nx, ny)
                  },
                )
              }
            } else {
              Modifier.pointerInput(editorTool) {
                detectTapGestures { tapOffset ->
                  if (canvasSize.width == 0 || canvasSize.height == 0) return@detectTapGestures
                  val hitVertex = findVertexAt(
                    offset = tapOffset,
                    vertices = latestGraph.vertices,
                    size = canvasSize,
                    hitRadius = hitRadiusPx,
                  )

                  when (latestTool) {
                    EditorTool.ADD_VERTEX -> {
                      if (hitVertex == null) {
                        val nx = tapOffset.x / canvasSize.width
                        val ny = tapOffset.y / canvasSize.height
                        latestOnAddVertex(nx, ny)
                      }
                    }

                    EditorTool.CONNECT, EditorTool.PAINT -> {
                      if (hitVertex != null) {
                        latestOnVertexTap(hitVertex.id)
                      }
                    }

                    EditorTool.DELETE -> {
                      if (hitVertex != null) {
                        latestOnVertexTap(hitVertex.id)
                      } else {
                        val hitEdge = findEdgeAt(
                          offset = tapOffset,
                          graph = latestGraph,
                          size = canvasSize,
                          threshold = edgeHitPx,
                        )
                        if (hitEdge != null) {
                          latestOnDeleteEdge(hitEdge)
                        }
                      }
                    }

                    EditorTool.MOVE -> Unit
                  }
                }
              }
            }
          ),
      ) {
        // Subtle dot matrix grid
        val gridSpacing = 28.dp.toPx()
        var gx = gridSpacing
        while (gx < size.width) {
          var gy = gridSpacing
          while (gy < size.height) {
            drawCircle(color = gridColor, radius = 1.4.dp.toPx(), center = Offset(gx, gy))
            gy += gridSpacing
          }
          gx += gridSpacing
        }

        val vertexMap = graph.vertices.associateBy { it.id }

        // Draw edges
        graph.edges.forEach { edge ->
          val u = vertexMap[edge.u] ?: return@forEach
          val v = vertexMap[edge.v] ?: return@forEach
          val p1 = Offset(u.nx * size.width, u.ny * size.height)
          val p2 = Offset(v.nx * size.width, v.ny * size.height)

          val isConflictEdge = conflicts.contains(edge)
          val isCheckingEdge =
            activeVertexId != null &&
              ((edge.u == activeVertexId && checkingVertexIds.contains(edge.v)) ||
                (edge.v == activeVertexId && checkingVertexIds.contains(edge.u)))

          val strokeColor = when {
            isConflictEdge -> CoralAlert
            isCheckingEdge -> ElectricCyan
            else -> normalEdgeColor
          }
          val strokeWidth = when {
            isConflictEdge -> 4.dp.toPx()
            isCheckingEdge -> 3.2.dp.toPx()
            else -> 2.2.dp.toPx()
          }

          drawLine(
            color = strokeColor,
            start = p1,
            end = p2,
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
            pathEffect = if (isCheckingEdge && !isConflictEdge) {
              PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
            } else {
              null
            },
          )
        }

        // Draw vertices
        graph.vertices.forEach { vertex ->
          val center = Offset(vertex.nx * size.width, vertex.ny * size.height)
          val colorIndex = vertexColors[vertex.id]
          val paletteOption = colorIndex?.let { GraphVertexPalette.getOrNull(it % GraphVertexPalette.size) }

          val fillColor = paletteOption?.fill ?: uncoloredFill
          val labelColor = paletteOption?.contentOnFill ?: uncoloredText

          val isActive = vertex.id == activeVertexId
          val isSelectedConnect = vertex.id == selectedConnectVertexId
          val isConflictNode = conflictVertexIds.contains(vertex.id) ||
            conflicts.any { it.u == vertex.id || it.v == vertex.id }
          val isChecking = checkingVertexIds.contains(vertex.id)

          // Halo ring for active / selected / conflict vertices
          if (isActive || isSelectedConnect || isConflictNode) {
            val haloColor = when {
              isConflictNode || (isActive && isBacktrackStep) -> CoralAlert
              isSelectedConnect -> ElectricCyan
              else -> AmberGold
            }
            drawCircle(
              color = haloColor.copy(alpha = 0.28f),
              radius = vertexRadiusPx * pulseScale * 1.18f,
              center = center,
            )
            drawCircle(
              color = haloColor,
              radius = vertexRadiusPx * 1.14f,
              center = center,
              style = Stroke(width = 2.6.dp.toPx()),
            )
          } else if (isChecking) {
            drawCircle(
              color = ElectricCyan.copy(alpha = 0.75f),
              radius = vertexRadiusPx * 1.08f,
              center = center,
              style = Stroke(width = 2.dp.toPx()),
            )
          }

          // Main vertex body
          drawCircle(
            color = fillColor,
            radius = vertexRadiusPx,
            center = center,
          )
          drawCircle(
            color = if (isDark) Color.White.copy(alpha = 0.40f) else Color.Black.copy(alpha = 0.16f),
            radius = vertexRadiusPx,
            center = center,
            style = Stroke(width = 1.6.dp.toPx()),
          )

          // Vertex label inside circle
          val labelLayout = textMeasurer.measure(
            text = vertex.label,
            style = TextStyle(
              fontFamily = MonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = if (vertex.label.length > 3) 10.sp else 12.sp,
              color = labelColor,
            ),
          )
          drawText(
            textLayoutResult = labelLayout,
            topLeft = Offset(
              center.x - labelLayout.size.width / 2f,
              center.y - labelLayout.size.height / 2f,
            ),
          )

          // Color index badge below node if colored
          if (paletteOption != null) {
            val badgeText = paletteOption.shortLabel
            val badgeLayout = textMeasurer.measure(
              text = badgeText,
              style = TextStyle(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = if (isDark) paletteOption.fill else Color(0xFF0F172A),
              ),
            )
            drawText(
              textLayoutResult = badgeLayout,
              topLeft = Offset(
                center.x - badgeLayout.size.width / 2f,
                center.y + vertexRadiusPx + 3.dp.toPx(),
              ),
            )
          }
        }
      }

      if (graph.vertices.isEmpty()) {
        Text(
          text = "Canvas is empty.\nTap anywhere to place your first vertex, or choose a sample graph.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier
            .align(Alignment.Center)
            .padding(24.dp),
        )
      }
    }
  }
}

private fun findVertexAt(
  offset: Offset,
  vertices: List<Vertex>,
  size: IntSize,
  hitRadius: Float,
): Vertex? {
  return vertices.lastOrNull { v ->
    val cx = v.nx * size.width
    val cy = v.ny * size.height
    hypot(offset.x - cx, offset.y - cy) <= hitRadius
  }
}

private fun findEdgeAt(
  offset: Offset,
  graph: GraphData,
  size: IntSize,
  threshold: Float,
): Edge? {
  val map = graph.vertices.associateBy { it.id }
  return graph.edges.firstOrNull { edge ->
    val u = map[edge.u] ?: return@firstOrNull false
    val v = map[edge.v] ?: return@firstOrNull false
    val p1 = Offset(u.nx * size.width, u.ny * size.height)
    val p2 = Offset(v.nx * size.width, v.ny * size.height)
    distancePointToSegment(offset, p1, p2) <= threshold
  }
}

private fun distancePointToSegment(p: Offset, a: Offset, b: Offset): Float {
  val dx = b.x - a.x
  val dy = b.y - a.y
  val lenSq = dx * dx + dy * dy
  if (lenSq == 0f) return hypot(p.x - a.x, p.y - a.y)
  val t = (((p.x - a.x) * dx + (p.y - a.y) * dy) / lenSq).coerceIn(0f, 1f)
  val projX = a.x + t * dx
  val projY = a.y + t * dy
  return hypot(p.x - projX, p.y - projY)
}
