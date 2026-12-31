package io.github.izzanaved.forme.motion

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import io.github.izzanaved.forme.ui.Icons
import kotlin.math.min

/** The lowest point: the most useful single picture. */
private const val STILL_SECONDS = 2.4f

/** Five-second loop with pause and replay. With [reducedMotion] it stays still until the user presses Play. */
@Composable
fun MotionPlayer(motion: Motion, reducedMotion: Boolean, modifier: Modifier = Modifier) {
    var playing by rememberSaveable(reducedMotion) { mutableStateOf(!reducedMotion) }
    var seconds by remember(reducedMotion) { mutableFloatStateOf(if (reducedMotion) STILL_SECONDS else 0f) }
    LaunchedEffect(playing) {
        var last = -1L
        while (playing) {
            withFrameNanos { now ->
                if (last >= 0) seconds = (seconds + (now - last) / 1e9f).mod(LOOP_SECONDS)
                last = now
            }
        }
    }
    val moment = momentAt(seconds)
    Box(modifier) {
        Canvas(
            Modifier.fillMaxSize().padding(12.dp).semantics {
                contentDescription = motion.description
                stateDescription = motion.phases[moment.phase]
            },
        ) { drawMotion(motion, moment.progress) }
        Column(Modifier.align(Alignment.BottomEnd).padding(6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Control(Icons.Replay, "Replay") { seconds = 0f; playing = true }
            if (playing) Control(Icons.Pause, "Pause") { playing = false } else Control(Icons.Play, "Play") { playing = true }
        }
    }
}

@Composable
private fun Control(icon: ImageVector, name: String, onClick: () -> Unit) {
    Box(
        Modifier.size(48.dp).clip(CircleShape).background(Color.White).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, name) }
}

/** One frame, for decoration. */
@Composable
fun MotionStill(motion: Motion, progress: Float, modifier: Modifier = Modifier) = Canvas(modifier) { drawMotion(motion, progress) }

fun DrawScope.drawMotion(motion: Motion, progress: Float) {
    val frame = motion.frame
    val scale = min(size.width / frame.width, size.height / frame.height)
    withTransform({
        translate((size.width - frame.width * scale) / 2, (size.height - frame.height * scale) / 2)
        scale(scale, scale, Offset.Zero)
        translate(-frame.left, -frame.top)
    }) {
        parts(motion, progress).forEach { part ->
            part.fill?.let { drawPath(part.path, it) }
            drawPath(part.path, part.stroke, style = Stroke(part.width, join = StrokeJoin.Round))
        }
    }
}
