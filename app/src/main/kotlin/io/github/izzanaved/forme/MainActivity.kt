package io.github.izzanaved.forme

import android.app.Application
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.izzanaved.forme.data.FormeDatabase
import io.github.izzanaved.forme.data.TrainingRepository
import io.github.izzanaved.forme.ui.FormeApp
import io.github.izzanaved.forme.ui.TrainingModel
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Creates the few objects that live as long as the app. */
class FormeApplication : Application() {
    val writes = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val repository by lazy { TrainingRepository(FormeDatabase.open(this), LocalDate::now) }
}

class MainActivity : ComponentActivity() {
    private val model: TrainingModel by viewModels {
        viewModelFactory {
            initializer {
                val app = application as FormeApplication
                TrainingModel(app.repository, app.writes, LocalDate::now)
            }
        }
    }

    var reducedMotion = false
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The app is always light, so the status bar icons are always dark.
        enableEdgeToEdge(SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT), SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT))
        // "Remove animations" in Android's accessibility settings sets this scale to 0.
        reducedMotion = Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        setContent { FormeApp(model, reducedMotion) }
    }
}
