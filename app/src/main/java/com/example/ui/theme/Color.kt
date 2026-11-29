package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Cosmic Dark Palette (Dark Blue + Deep Purple + Electric Cyan)
val DeepNavy = Color(0xFF070B18)
val CosmicMidnight = Color(0xFF0D1429)
val IndigoSurface = Color(0xFF131D3B)
val CardDarkSurface = Color(0xCC162040)
val BorderDarkGlow = Color(0x4D38BDF8)

val ElectricCyan = Color(0xFF22D3EE)
val CyanBright = Color(0xFF06B6D4)
val VividViolet = Color(0xFF8B5CF6)
val DeepPurple = Color(0xFF6D28D9)
val SoftLavender = Color(0xFFC4B5FD)
val MintEmerald = Color(0xFF34D399)
val CoralAlert = Color(0xFFFB7185)
val AmberGold = Color(0xFFFBBF24)

// Crisp Light Palette
val IceMist = Color(0xFFF3F7FD)
val SoftSkySurface = Color(0xFFFFFFFF)
val LightIndigoTint = Color(0xFFEAF0FB)
val BorderLightGlow = Color(0x404F46E5)
val DeepSlateText = Color(0xFF0F172A)
val MutedSlateText = Color(0xFF475569)
val RoyalIndigo = Color(0xFF4F46E5)
val TealCyanDark = Color(0xFF0891B2)

// 8 High-Contrast Graph Vertex Colors (distinct & vibrant in both dark and light modes)
data class VertexColorOption(
  val index: Int,
  val name: String,
  val shortLabel: String,
  val fill: Color,
  val contentOnFill: Color,
)

val GraphVertexPalette: List<VertexColorOption> = listOf(
  VertexColorOption(0, "Cyan", "C1", Color(0xFF06B6D4), Color(0xFF042F2E)),
  VertexColorOption(1, "Violet", "C2", Color(0xFF8B5CF6), Color(0xFFFFFFFF)),
  VertexColorOption(2, "Coral", "C3", Color(0xFFF43F5E), Color(0xFFFFFFFF)),
  VertexColorOption(3, "Emerald", "C4", Color(0xFF10B981), Color(0xFF022C22)),
  VertexColorOption(4, "Amber", "C5", Color(0xFFF59E0B), Color(0xFF271700)),
  VertexColorOption(5, "Magenta", "C6", Color(0xFFEC4899), Color(0xFFFFFFFF)),
  VertexColorOption(6, "Cobalt", "C7", Color(0xFF3B82F6), Color(0xFFFFFFFF)),
  VertexColorOption(7, "Lime", "C8", Color(0xFF84CC16), Color(0xFF1A2E05)),
)

val UncoloredVertexDark = Color(0xFF253256)
val UncoloredVertexLight = Color(0xFFCBD5E1)
