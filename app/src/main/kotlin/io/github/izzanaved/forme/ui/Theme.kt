package io.github.izzanaved.forme.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.izzanaved.forme.R

/** "Soft daylight", approved in docs/design/README.md. */
object Palette {
    val Ink = Color(0xFF2B2440)
    val Mute = Color(0xFF5F5675)
    val Deep = Color(0xFF40355F)
    val Background = Color(0xFFFCFAF8)
    val Lavender = Color(0xFFEAE4F5)
    val Peach = Color(0xFFFBE2D5)
    val Mint = Color(0xFFD9EFE5)
    val Line = Color(0xFFE6E0EC)
    val Outline = Color(0xFF7A7091)
}

@OptIn(ExperimentalTextApi::class)
private val figtree = FontFamily(
    listOf(400, 500, 600, 700, 800).map {
        Font(R.font.figtree, FontWeight(it), variationSettings = FontVariation.Settings(FontVariation.weight(it)))
    },
)

private fun style(size: Int, weight: Int, line: Double = 1.4, spacing: Double = 0.0) = TextStyle(
    fontFamily = figtree,
    fontSize = size.sp,
    fontWeight = FontWeight(weight),
    lineHeight = line.em,
    letterSpacing = spacing.em,
)

private val type = Typography(
    displayLarge = style(46, 800, 1.0),
    headlineLarge = style(32, 700, 1.15, -0.02),
    headlineMedium = style(28, 800, 1.15, -0.02),
    headlineSmall = style(24, 800, 1.2, -0.02),
    titleLarge = style(18, 700),
    titleMedium = style(16, 600, 1.25),
    titleSmall = style(14, 600),
    bodyLarge = style(17, 400),
    bodyMedium = style(16, 400),
    bodySmall = style(14, 400),
    labelLarge = style(16, 600, 1.25),
    labelMedium = style(13, 500, 1.25),
    labelSmall = style(13, 500, 1.25),
)

private val colours = lightColorScheme(
    primary = Palette.Deep,
    onPrimary = Color.White,
    primaryContainer = Palette.Lavender,
    onPrimaryContainer = Palette.Ink,
    secondaryContainer = Palette.Lavender,
    onSecondaryContainer = Palette.Ink,
    background = Palette.Background,
    onBackground = Palette.Ink,
    surface = Palette.Background,
    onSurface = Palette.Ink,
    onSurfaceVariant = Palette.Mute,
    surfaceContainer = Palette.Background,
    surfaceContainerHigh = Palette.Background,
    surfaceContainerHighest = Palette.Lavender,
    outline = Palette.Outline,
    outlineVariant = Palette.Line,
)

@Composable
fun FormeTheme(content: @Composable () -> Unit) = MaterialTheme(colours, typography = type, content = content)

/** For the few places that must fit one row, such as seven dates. Everything else follows the phone's text size. */
@Composable
fun LimitTextSize(max: Float, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, minOf(density.fontScale, max)), content = content)
}
