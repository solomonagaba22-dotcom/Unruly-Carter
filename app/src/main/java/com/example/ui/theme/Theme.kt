package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class PitchAnalyticsColors(
  val surfaceSubtle: Color = PitchSurface,
  val cardElevated: Color = PitchCardElevated,
  val border: Color = PitchBorder,
  val borderSubtle: Color = PitchBorderSubtle,
  val textMuted: Color = TextMuted,
  val textSecondary: Color = TextSecondary,
  val emerald: Color = EmeraldAccent,
  val emeraldBright: Color = EmeraldBright,
  val onEmerald: Color = EmeraldOnAccent,
  val emeraldSoft: Color = EmeraldSoft,
  val blue: Color = BlueAway,
  val blueLight: Color = BlueLight,
  val blueSoft: Color = BlueSoft,
  val amber: Color = AmberDraw,
  val amberLight: Color = AmberLight,
  val amberSoft: Color = AmberSoft,
  val rose: Color = RoseLoss,
  val roseLight: Color = RoseLight,
  val roseSoft: Color = RoseSoft,
)

val LocalPitchColors = staticCompositionLocalOf { PitchAnalyticsColors() }

private val PitchDarkColorScheme =
  darkColorScheme(
    primary = EmeraldAccent,
    onPrimary = EmeraldOnAccent,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldBright,
    secondary = BlueAway,
    onSecondary = TextPrimary,
    secondaryContainer = BlueSoft,
    onSecondaryContainer = BlueLight,
    tertiary = AmberDraw,
    onTertiary = EmeraldOnAccent,
    tertiaryContainer = AmberSoft,
    onTertiaryContainer = AmberLight,
    error = RoseLoss,
    onError = TextPrimary,
    errorContainer = RoseSoft,
    onErrorContainer = RoseLight,
    background = PitchBg,
    onBackground = TextPrimary,
    surface = PitchSurface,
    onSurface = TextPrimary,
    surfaceVariant = PitchCard,
    onSurfaceVariant = TextMuted,
    surfaceContainer = PitchCard,
    surfaceContainerHigh = PitchCardElevated,
    surfaceContainerLow = PitchSurface,
    outline = PitchBorder,
    outlineVariant = PitchBorderSubtle,
  )

private val PitchShapes =
  Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

@Composable
fun PitchIqTheme(content: @Composable () -> Unit) {
  CompositionLocalProvider(LocalPitchColors provides PitchAnalyticsColors()) {
    MaterialTheme(
      colorScheme = PitchDarkColorScheme,
      typography = PitchTypography,
      shapes = PitchShapes,
      content = content,
    )
  }
}

object PitchTheme {
  val colors: PitchAnalyticsColors
    @Composable get() = LocalPitchColors.current
}
