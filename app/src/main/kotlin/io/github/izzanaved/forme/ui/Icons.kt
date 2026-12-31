package io.github.izzanaved.forme.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** The approved line icons, drawn for this app. */
object Icons {
    private fun icon(path: String, width: Float = 2f) = ImageVector.Builder(
        defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f,
    ).addPath(
        addPathNodes(path),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ).build()

    val Today = icon("M7 5h10a3 3 0 0 1 3 3v9a3 3 0 0 1-3 3H7a3 3 0 0 1-3-3V8a3 3 0 0 1 3-3zM4 10h16M9 3v4M15 3v4")
    val Plan = icon("M9 6h11M9 12h11M9 18h11M4 6h.01M4 12h.01M4 18h.01")
    val Settings = icon("M4 7h9M17 7h3M4 17h3M11 17h9M17 7a2 2 0 1 1-4 0a2 2 0 1 1 4 0M11 17a2 2 0 1 1-4 0a2 2 0 1 1 4 0")
    val Back = icon("M15 5l-7 7 7 7")
    val Next = icon("M9 5l7 7-7 7")
    val Close = icon("M6 6l12 12M18 6L6 18")
    val Check = icon("M5 12.5l4.5 4.5L19 7.5", 3f)
    val Pause = icon("M9 6v12M15 6v12", 2.5f)
    val Play = icon("M8 5.5v13l10.5-6.5z")
    val Replay = icon("M5 12a7 7 0 1 0 2.2-5.1M5 4v4h4")
}
