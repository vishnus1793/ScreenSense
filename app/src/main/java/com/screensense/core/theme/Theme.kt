package com.screensense.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object SsColors {
    val Background = Color(0xFF0B0F19); val Card = Color(0xFF151C2C)
    val Primary = Color(0xFF7C5CFC); val Secondary = Color(0xFF22C7A9)
    val Warning = Color(0xFFFFB547); val Danger = Color(0xFFFF647C)
    val TextSecondary = Color(0xFF9AA4B2)
    val Hairline = Color(0x1FFFFFFF)
}

private fun t(w: FontWeight, size: Int, line: Int, spacing: Double = 0.0) =
    TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = w, fontSize = size.sp, lineHeight = line.sp, letterSpacing = spacing.sp)

/** Light display numerals, medium-weight titles, small tracked-out labels: a quiet, editorial voice. */
val SsTypography = Typography(
    displayLarge = t(FontWeight.Light, 64, 68, -2.0), displayMedium = t(FontWeight.Light, 48, 52, -1.5), displaySmall = t(FontWeight.Light, 40, 44, -1.0),
    headlineMedium = t(FontWeight.Normal, 28, 34, -0.3), headlineSmall = t(FontWeight.Normal, 22, 28, -0.2),
    titleLarge = t(FontWeight.Medium, 20, 26, -0.1), titleMedium = t(FontWeight.Medium, 16, 22, 0.1), titleSmall = t(FontWeight.Medium, 14, 20, 0.1),
    bodyLarge = t(FontWeight.Normal, 16, 24), bodyMedium = t(FontWeight.Normal, 14, 21), bodySmall = t(FontWeight.Normal, 12, 17),
    labelLarge = t(FontWeight.Medium, 14, 20, 0.1), labelMedium = t(FontWeight.Medium, 12, 16, 0.6), labelSmall = t(FontWeight.Medium, 11, 16, 1.4),
)
private val SsShapes = Shapes(small = RoundedCornerShape(10.dp), medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(24.dp))

private val Dark = darkColorScheme(
    background = SsColors.Background, surface = SsColors.Card, surfaceVariant = SsColors.Card,
    primary = SsColors.Primary, secondary = SsColors.Secondary, error = SsColors.Danger,
    onBackground = Color.White, onSurface = Color.White, onSurfaceVariant = SsColors.TextSecondary,
    outline = SsColors.Hairline, outlineVariant = SsColors.Hairline,
)
private val Light = lightColorScheme(primary = SsColors.Primary, secondary = SsColors.Secondary, error = SsColors.Danger)

@Composable
fun ScreenSenseTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (dark) Dark else Light, typography = SsTypography, shapes = SsShapes, content = content)
