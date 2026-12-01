package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CourseHubLightColorScheme = lightColorScheme(
  primary = CourseBlue,
  onPrimary = PureWhite,
  primaryContainer = CourseBlueSoft,
  onPrimaryContainer = CourseBlueDark,
  secondary = CourseSky,
  onSecondary = PureWhite,
  secondaryContainer = Color(0xFFE0F2FE),
  onSecondaryContainer = Color(0xFF0369A1),
  tertiary = EmeraldSuccess,
  onTertiary = PureWhite,
  tertiaryContainer = EmeraldSoft,
  onTertiaryContainer = EmeraldSuccess,
  background = PureWhite,
  onBackground = SlateText,
  surface = PureWhite,
  onSurface = SlateText,
  surfaceVariant = SlateSurface,
  onSurfaceVariant = SlateMuted,
  outline = SlateBorder,
  outlineVariant = Color(0xFFCBD5E1),
  error = CrimsonError,
  onError = PureWhite,
  errorContainer = CrimsonSoft,
  onErrorContainer = CrimsonError,
)

private val CourseHubDarkColorScheme = darkColorScheme(
  primary = DarkPrimary,
  onPrimary = Color(0xFF0F172A),
  primaryContainer = DarkPrimaryContainer,
  onPrimaryContainer = Color(0xFFDBEAFE),
  secondary = Color(0xFF38BDF8),
  onSecondary = Color(0xFF0F172A),
  background = DarkBackground,
  onBackground = Color(0xFFF8FAFC),
  surface = DarkSurface,
  onSurface = Color(0xFFF8FAFC),
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = Color(0xFFCBD5E1),
  outline = Color(0xFF334155),
  error = Color(0xFFF87171),
  onError = Color(0xFF450A0A),
)

val CourseHubShapes = Shapes(
  small = RoundedCornerShape(8.dp),
  medium = RoundedCornerShape(12.dp),
  large = RoundedCornerShape(16.dp),
)

@Composable
fun CourseHubTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) CourseHubDarkColorScheme else CourseHubLightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = CourseHubTypography,
    shapes = CourseHubShapes,
    content = content,
  )
}
