package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.algorithm.EducationalContent
import com.example.model.AlgorithmType
import com.example.model.Edge
import com.example.model.EditorTool
import com.example.model.GraphData
import com.example.ui.components.GlassCard
import com.example.ui.components.GraphCanvasView
import com.example.ui.components.MetricPill
import com.example.ui.components.StatusBanner
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GraphVertexPalette
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.VividViolet
import com.example.viewmodel.GraphVisualizerUiState

@Composable
fun VisualizerScreen(
  uiState: GraphVisualizerUiState,
  onSelectTool: (EditorTool) -> Unit,
  onSelectPaintColor: (Int) -> Unit,
  onAddVertex: (Float, Float) -> Unit,
  onVertexTap: (Int) -> Unit,
  onMoveVertex: (Int, Float, Float) -> Unit,
  onDeleteEdge: (Edge) -> Unit,
  onLoadPreset: (GraphData) -> Unit,
  onRandomGraph: () -> Unit,
  onClearGraph: () -> Unit,
  onClearColors: () -> Unit,
  onSelectAlgorithm: (AlgorithmType) -> Unit,
  onSetMaxColors: (Int) -> Unit,
  onPlayPause: () -> Unit,
  onNextStep: () -> Unit,
  onPrevStep: () -> Unit,
  onResetAlgo: () -> Unit,
  onJumpFinish: () -> Unit,
  onSetSpeed: (Long) -> Unit,
  onOpenTutorial: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWide = maxWidth >= 780.dp

    if (isWide) {
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Left Pane: Stats + Interactive Canvas + Tool Dock
        Column(
          modifier = Modifier
            .weight(1.25f)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          CanvasHeaderAndMetrics(uiState = uiState, onOpenTutorial = onOpenTutorial)
          GraphCanvasView(
            graph = uiState.graph,
            vertexColors = uiState.displayedColors,
            conflicts = uiState.conflicts,
            editorTool = uiState.editorTool,
            selectedConnectVertexId = uiState.selectedConnectVertexId,
            activeVertexId = uiState.activeStep?.activeVertexId,
            checkingVertexIds = uiState.activeStep?.checkingVertexIds ?: emptySet(),
            conflictVertexIds = uiState.activeStep?.conflictVertexIds ?: emptySet(),
            isBacktrackStep = uiState.activeStep?.isBacktrack == true,
            onAddVertex = onAddVertex,
            onVertexTap = onVertexTap,
            onMoveVertex = onMoveVertex,
            onDeleteEdge = onDeleteEdge,
            modifier = Modifier
              .fillMaxWidth()
              .height(420.dp),
          )
          EditorControlsCard(
            uiState = uiState,
            onSelectTool = onSelectTool,
            onSelectPaintColor = onSelectPaintColor,
            onLoadPreset = onLoadPreset,
            onRandomGraph = onRandomGraph,
            onClearGraph = onClearGraph,
            onClearColors = onClearColors,
          )
        }

        // Right Pane: Algorithm Controls, Step Explanation & Result Summary
        Column(
          modifier = Modifier
            .weight(0.95f)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          AlgorithmControlCard(
            uiState = uiState,
            onSelectAlgorithm = onSelectAlgorithm,
            onSetMaxColors = onSetMaxColors,
            onPlayPause = onPlayPause,
            onNextStep = onNextStep,
            onPrevStep = onPrevStep,
            onResetAlgo = onResetAlgo,
            onJumpFinish = onJumpFinish,
            onSetSpeed = onSetSpeed,
          )
          AlgorithmExplanationCard(uiState = uiState)
        }
      }
    } else {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        CanvasHeaderAndMetrics(uiState = uiState, onOpenTutorial = onOpenTutorial)

        GraphCanvasView(
          graph = uiState.graph,
          vertexColors = uiState.displayedColors,
          conflicts = uiState.conflicts,
          editorTool = uiState.editorTool,
          selectedConnectVertexId = uiState.selectedConnectVertexId,
          activeVertexId = uiState.activeStep?.activeVertexId,
          checkingVertexIds = uiState.activeStep?.checkingVertexIds ?: emptySet(),
          conflictVertexIds = uiState.activeStep?.conflictVertexIds ?: emptySet(),
          isBacktrackStep = uiState.activeStep?.isBacktrack == true,
          onAddVertex = onAddVertex,
          onVertexTap = onVertexTap,
          onMoveVertex = onMoveVertex,
          onDeleteEdge = onDeleteEdge,
          modifier = Modifier
            .fillMaxWidth()
            .height(310.dp),
        )

        EditorControlsCard(
          uiState = uiState,
          onSelectTool = onSelectTool,
          onSelectPaintColor = onSelectPaintColor,
          onLoadPreset = onLoadPreset,
          onRandomGraph = onRandomGraph,
          onClearGraph = onClearGraph,
          onClearColors = onClearColors,
        )

        AlgorithmControlCard(
          uiState = uiState,
          onSelectAlgorithm = onSelectAlgorithm,
          onSetMaxColors = onSetMaxColors,
          onPlayPause = onPlayPause,
          onNextStep = onNextStep,
          onPrevStep = onPrevStep,
          onResetAlgo = onResetAlgo,
          onJumpFinish = onJumpFinish,
          onSetSpeed = onSetSpeed,
        )

        AlgorithmExplanationCard(uiState = uiState)
        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun CanvasHeaderAndMetrics(
  uiState: GraphVisualizerUiState,
  onOpenTutorial: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = uiState.graph.name,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (uiState.graph.description.isNotBlank()) {
          Text(
            text = uiState.graph.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      IconButton(
        onClick = onOpenTutorial,
        modifier = Modifier.testTag("visualizer_tutorial_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.HelpOutline,
          contentDescription = "Open interactive tutorial",
          tint = MaterialTheme.colorScheme.primary,
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      MetricPill(
        label = "Vertices",
        value = "${uiState.graph.vertices.size}",
        accent = ElectricCyan,
        modifier = Modifier.weight(1f),
      )
      MetricPill(
        label = "Edges",
        value = "${uiState.graph.edges.size}",
        accent = VividViolet,
        modifier = Modifier.weight(1f),
      )
      MetricPill(
        label = "Colors",
        value = "${uiState.colorsUsedCount}",
        accent = MintEmerald,
        modifier = Modifier.weight(1f),
      )
      val conflictCount = uiState.conflicts.size
      MetricPill(
        label = if (conflictCount == 0) "Valid" else "Conflicts",
        value = "$conflictCount",
        accent = if (conflictCount == 0) MintEmerald else CoralAlert,
        modifier = Modifier.weight(1f),
      )
    }

    if (uiState.conflicts.isNotEmpty()) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = CoralAlert.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = CoralAlert,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "${uiState.conflicts.size} adjacent conflict(s) highlighted in red! Adjacent vertices must use different colors.",
            style = MaterialTheme.typography.bodyMedium,
            color = CoralAlert,
          )
        }
      }
    } else {
      StatusBanner(message = uiState.statusMessage)
    }
  }
}

@Composable
private fun EditorControlsCard(
  uiState: GraphVisualizerUiState,
  onSelectTool: (EditorTool) -> Unit,
  onSelectPaintColor: (Int) -> Unit,
  onLoadPreset: (GraphData) -> Unit,
  onRandomGraph: () -> Unit,
  onClearGraph: () -> Unit,
  onClearColors: () -> Unit,
) {
  GlassCard {
    Text(
      text = "GRAPH EDITOR TOOLS",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.primary,
    )
    Spacer(modifier = Modifier.height(8.dp))

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      EditorTool.entries.forEach { tool ->
        val selected = uiState.editorTool == tool
        FilterChip(
          selected = selected,
          onClick = { onSelectTool(tool) },
          label = { Text(tool.label) },
          leadingIcon = {
            Icon(
              imageVector = toolIcon(tool),
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
          ),
          modifier = Modifier.testTag("tool_chip_${tool.name.lowercase()}"),
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = if (uiState.editorTool == EditorTool.CONNECT && uiState.selectedConnectVertexId != null) {
        val label = uiState.graph.vertices.firstOrNull { it.id == uiState.selectedConnectVertexId }?.label ?: "vertex"
        "Selected $label — now tap a second vertex to connect or disconnect."
      } else {
        uiState.editorTool.hint
      },
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    // Color Palette Strip (always accessible to quick-paint!)
    Spacer(modifier = Modifier.height(10.dp))
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
    ) {
      Icon(
        imageVector = Icons.Default.Palette,
        contentDescription = "Color palette",
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(18.dp),
      )
      GraphVertexPalette.forEach { option ->
        val isSelected = uiState.selectedPaintColor == option.index && uiState.editorTool == EditorTool.PAINT
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(option.fill)
            .border(
              width = if (isSelected) 3.dp else 1.dp,
              color = if (isSelected) Color.White else Color.White.copy(alpha = 0.35f),
              shape = CircleShape,
            )
            .clickable { onSelectPaintColor(option.index) }
            .testTag("palette_color_${option.index}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = option.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            color = option.contentOnFill,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = "SAMPLE GRAPHS & ACTIONS",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.primary,
    )
    Spacer(modifier = Modifier.height(6.dp))

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      EducationalContent.presetGraphs.forEach { preset ->
        val isCurrent = uiState.graph.name == preset.name
        FilterChip(
          selected = isCurrent,
          onClick = { onLoadPreset(preset) },
          label = { Text(preset.name) },
          modifier = Modifier.testTag("preset_${preset.name.replace(" ", "_").lowercase()}"),
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedButton(
        onClick = onRandomGraph,
        modifier = Modifier
          .weight(1f)
          .testTag("btn_random_graph"),
      ) {
        Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Random", maxLines = 1)
      }
      OutlinedButton(
        onClick = onClearColors,
        modifier = Modifier
          .weight(1f)
          .testTag("btn_clear_colors"),
      ) {
        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Uncolor", maxLines = 1)
      }
      OutlinedButton(
        onClick = onClearGraph,
        modifier = Modifier
          .weight(1f)
          .testTag("btn_clear_graph"),
      ) {
        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Clear", maxLines = 1)
      }
    }
  }
}

@Composable
private fun AlgorithmControlCard(
  uiState: GraphVisualizerUiState,
  onSelectAlgorithm: (AlgorithmType) -> Unit,
  onSetMaxColors: (Int) -> Unit,
  onPlayPause: () -> Unit,
  onNextStep: () -> Unit,
  onPrevStep: () -> Unit,
  onResetAlgo: () -> Unit,
  onJumpFinish: () -> Unit,
  onSetSpeed: (Long) -> Unit,
) {
  val result = uiState.algorithmResult
  val totalSteps = result?.steps?.size ?: 0
  val stepHuman = if (totalSteps == 0) 0 else uiState.currentStepIndex + 1

  GlassCard(accentBorder = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)) {
    Text(
      text = "ALGORITHM VISUALIZER",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.secondary,
    )
    Spacer(modifier = Modifier.height(8.dp))

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      AlgorithmType.entries.forEach { algo ->
        FilterChip(
          selected = uiState.selectedAlgorithm == algo,
          onClick = { onSelectAlgorithm(algo) },
          label = { Text(algo.shortName) },
          modifier = Modifier.testTag("algo_chip_${algo.name.lowercase()}"),
        )
      }
    }

    if (uiState.selectedAlgorithm == AlgorithmType.BACKTRACKING) {
      Spacer(modifier = Modifier.height(10.dp))
      val previewResult = uiState.benchmarks[AlgorithmType.BACKTRACKING]
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Max Colors Allowed (m)",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = if (previewResult?.success == true) {
                "Valid ${uiState.maxBacktrackingColors}-coloring exists!"
              } else {
                "Not ${uiState.maxBacktrackingColors}-colorable"
              },
              style = MaterialTheme.typography.labelMedium,
              color = if (previewResult?.success == true) MintEmerald else CoralAlert,
            )
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(
              onClick = { onSetMaxColors(uiState.maxBacktrackingColors - 1) },
              enabled = uiState.maxBacktrackingColors > 1,
              modifier = Modifier.testTag("btn_max_colors_minus"),
            ) {
              Text("-", style = MaterialTheme.typography.titleLarge)
            }
            Text(
              text = "${uiState.maxBacktrackingColors}",
              style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
              modifier = Modifier.padding(horizontal = 10.dp),
            )
            FilledTonalIconButton(
              onClick = { onSetMaxColors(uiState.maxBacktrackingColors + 1) },
              enabled = uiState.maxBacktrackingColors < 8,
              modifier = Modifier.testTag("btn_max_colors_plus"),
            ) {
              Text("+", style = MaterialTheme.typography.titleLarge)
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Playback Controls Row
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      FilledTonalIconButton(
        onClick = onResetAlgo,
        modifier = Modifier.testTag("algo_reset_button"),
      ) {
        Icon(Icons.Default.Refresh, contentDescription = "Reset algorithm")
      }

      FilledTonalIconButton(
        onClick = onPrevStep,
        enabled = uiState.currentStepIndex > 0,
        modifier = Modifier.testTag("algo_prev_button"),
      ) {
        Icon(Icons.Default.SkipPrevious, contentDescription = "Previous step")
      }

      Button(
        onClick = onPlayPause,
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = Modifier
          .height(48.dp)
          .testTag("algo_play_pause_button"),
      ) {
        Icon(
          imageVector = if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
          contentDescription = if (uiState.isPlaying) "Pause" else "Play",
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(if (uiState.isPlaying) "Pause" else if (result == null) "Run" else "Play")
      }

      FilledTonalIconButton(
        onClick = onNextStep,
        modifier = Modifier.testTag("algo_next_button"),
      ) {
        Icon(Icons.Default.SkipNext, contentDescription = "Next step")
      }

      FilledTonalIconButton(
        onClick = onJumpFinish,
        modifier = Modifier.testTag("algo_finish_button"),
      ) {
        Icon(Icons.Default.FastForward, contentDescription = "Jump to final result")
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = if (totalSteps == 0) "Ready to run ${uiState.selectedAlgorithm.displayName}" else "Step $stepHuman / $totalSteps",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
      )

      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("Slow" to 1300L, "Normal" to 800L, "Fast" to 380L).forEach { (label, ms) ->
          val active = uiState.playbackSpeedMs == ms
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            modifier = Modifier.clickable { onSetSpeed(ms) },
          ) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelSmall,
              color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }
    }

    if (totalSteps > 0) {
      Spacer(modifier = Modifier.height(8.dp))
      LinearProgressIndicator(
        progress = { stepHuman.toFloat() / totalSteps },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(3.dp)),
      )
    }
  }
}

@Composable
private fun AlgorithmExplanationCard(uiState: GraphVisualizerUiState) {
  val activeStep = uiState.activeStep
  val result = uiState.algorithmResult
  val benchmark = uiState.benchmarks[uiState.selectedAlgorithm]

  GlassCard {
    Text(
      text = "STEP-BY-STEP TRACE & RESULT",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.primary,
    )
    Spacer(modifier = Modifier.height(8.dp))

    if (activeStep != null) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = (if (activeStep.isBacktrack) CoralAlert else MaterialTheme.colorScheme.primary).copy(alpha = 0.13f),
        border = BorderStroke(
          1.dp,
          (if (activeStep.isBacktrack) CoralAlert else MaterialTheme.colorScheme.primary).copy(alpha = 0.45f),
        ),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Text(
            text = activeStep.title,
            style = MaterialTheme.typography.titleMedium,
            color = if (activeStep.isBacktrack) CoralAlert else MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = activeStep.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      if (activeStep.sortedDegrees.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "Welsh-Powell Degree Order:",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          activeStep.sortedDegrees.forEach { (vId, deg) ->
            val vLabel = uiState.graph.vertices.firstOrNull { it.id == vId }?.label ?: "V$vId"
            val assignedColor = activeStep.colors[vId]
            val badgeBg = assignedColor?.let { GraphVertexPalette.getOrNull(it)?.fill }
              ?: MaterialTheme.colorScheme.surfaceVariant
            val badgeFg = assignedColor?.let { GraphVertexPalette.getOrNull(it)?.contentOnFill }
              ?: MaterialTheme.colorScheme.onSurfaceVariant
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = badgeBg,
            ) {
              Text(
                text = "$vLabel(d=$deg)",
                style = MaterialTheme.typography.labelSmall,
                color = badgeFg,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }
        }
      }
    } else {
      Text(
        text = "Press Run or Next Step above to watch ${uiState.selectedAlgorithm.displayName} execute vertex-by-vertex on \"${uiState.graph.name}\".",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    val shownResult = result ?: benchmark
    if (shownResult != null) {
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = if (result != null) "Execution Result Summary" else "Instant Preview on Current Graph",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = shownResult.summaryExplanation,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(8.dp))

      // Quick side-by-side color count pills for all 3 algorithms on current graph
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        AlgorithmType.entries.forEach { algo ->
          val res = uiState.benchmarks[algo]
          val valueStr = when {
            res == null -> "-"
            !res.success -> "No (m=${res.maxColorsRequested})"
            else -> "${res.colorsUsed} colors"
          }
          MetricPill(
            label = algo.shortName,
            value = valueStr,
            accent = if (res?.success == false) CoralAlert else MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

private fun toolIcon(tool: EditorTool): ImageVector = when (tool) {
  EditorTool.ADD_VERTEX -> Icons.Default.AddCircle
  EditorTool.CONNECT -> Icons.Default.AddLink
  EditorTool.MOVE -> Icons.Default.OpenWith
  EditorTool.PAINT -> Icons.Default.FormatColorFill
  EditorTool.DELETE -> Icons.Default.Delete
}
