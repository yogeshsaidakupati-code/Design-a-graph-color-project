package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalIsDarkTheme = staticCompositionLocalOf { true }

private val DarkColorScheme = darkColorScheme(
  primary = ElectricCyan,
  onPrimary = DeepNavy,
  primaryContainer = Color(0xFF0E3A54),
  onPrimaryContainer = Color(0xFFA5F3FC),
  secondary = VividViolet,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFF2E1E59),
  onSecondaryContainer = SoftLavender,
  tertiary = MintEmerald,
  onTertiary = Color(0xFF022C22),
  tertiaryContainer = Color(0xFF064E3B),
  onTertiaryContainer = Color(0xFFA7F3D0),
  background = DeepNavy,
  onBackground = Color(0xFFF1F5F9),
  surface = CosmicMidnight,
  onSurface = Color(0xFFF1F5F9),
  surfaceVariant = IndigoSurface,
  onSurfaceVariant = Color(0xFFCBD5E1),
  outline = Color(0xFF334155),
  error = CoralAlert,
  onError = Color(0xFF450A0A),
)

private val LightColorScheme = lightColorScheme(
  primary = RoyalIndigo,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFE0E7FF),
  onPrimaryContainer = Color(0xFF1E1B4B),
  secondary = TealCyanDark,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFCFFAFE),
  onSecondaryContainer = Color(0xFF083344),
  tertiary = Color(0xFF7C3AED),
  onTertiary = Color.White,
  tertiaryContainer = Color(0xFFEDE9FE),
  onTertiaryContainer = Color(0xFF2E1065),
  background = IceMist,
  onBackground = DeepSlateText,
  surface = SoftSkySurface,
  onSurface = DeepSlateText,
  surfaceVariant = LightIndigoTint,
  onSurfaceVariant = MutedSlateText,
  outline = Color(0xFFCBD5E1),
  error = Color(0xFFE11D48),
  onError = Color.White,
)

private val AppShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun GraphColoringTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}
