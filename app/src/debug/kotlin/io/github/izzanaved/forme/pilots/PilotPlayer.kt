package io.github.izzanaved.forme.pilots

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import kotlin.math.min

/** The lowest point: the most useful single picture. */
private const val STILL_SECONDS = 2.4f

/** Five-second loop with pause and replay. With [reducedMotion] it stays still until the user presses Play. */
@Composable
fun PilotPlayer(pilot: Pilot, reducedMotion: Boolean, modifier: Modifier = Modifier) {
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
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1.3f)
                .background(Color(0xFFEAE4F5), RoundedCornerShape(28.dp))
                .padding(12.dp)
                .semantics {
                    contentDescription = pilot.description
                    stateDescription = pilot.phases[moment.phase]
                },
        ) { drawPilot(pilot, moment.progress) }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { playing = !playing }, Modifier.heightIn(min = 48.dp)) { Text(if (playing) "Pause" else "Play") }
            OutlinedButton(onClick = { seconds = 0f; playing = true }, Modifier.heightIn(min = 48.dp)) { Text("Replay") }
        }
    }
}

fun DrawScope.drawPilot(pilot: Pilot, progress: Float) {
    val frame = pilot.frame
    val scale = min(size.width / frame.width, size.height / frame.height)
    withTransform({
        translate((size.width - frame.width * scale) / 2, (size.height - frame.height * scale) / 2)
        scale(scale, scale, Offset.Zero)
        translate(-frame.left, -frame.top)
    }) {
        parts(pilot, progress).forEach { part ->
            part.fill?.let { drawPath(part.path, it) }
            drawPath(part.path, part.stroke, style = Stroke(part.width, join = StrokeJoin.Round))
        }
    }
}
