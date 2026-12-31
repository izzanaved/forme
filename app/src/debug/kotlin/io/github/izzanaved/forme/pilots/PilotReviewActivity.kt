package io.github.izzanaved.forme.pilots

import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.izzanaved.forme.motion.Motion
import io.github.izzanaved.forme.motion.MotionPlayer

/** Lets the owner check the pilots on a real phone. Debug builds only; the release app never contains it. */
class PilotReviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // "Remove animations" in Android's accessibility settings sets this scale to 0.
        val reducedMotion = Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        setContent { MaterialTheme { PilotReview(reducedMotion) } }
    }
}

@Composable
private fun PilotReview(reducedMotion: Boolean) {
    Scaffold { insets ->
        Column(
            Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text("For review only. Not yet checked as exercise guidance.")
            Motion.entries.forEach { motion ->
                Text(motion.title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
                MotionPlayer(motion, reducedMotion, Modifier.fillMaxWidth().aspectRatio(1.3f))
            }
        }
    }
}
