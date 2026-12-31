package io.github.izzanaved.forme.ui

import android.graphics.Bitmap
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import io.github.izzanaved.forme.data.FormeDatabase
import io.github.izzanaved.forme.data.TrainingRepository
import io.github.izzanaved.forme.domain.Catalogue
import io.github.izzanaved.forme.domain.Entry
import io.github.izzanaved.forme.domain.ExerciseState
import io.github.izzanaved.forme.domain.Pause
import io.github.izzanaved.forme.domain.Programme
import io.github.izzanaved.forme.domain.ProgrammeState
import io.github.izzanaved.forme.domain.Session
import io.github.izzanaved.forme.domain.SessionStatus
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Draws every screen into build/screens, so a person can look at them. All dates and weights are invented. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val today = LocalDate.of(2023, 3, 15)
    private val db = FormeDatabase.open(RuntimeEnvironment.getApplication())
    private val model = TrainingModel(TrainingRepository(db) { today }, CoroutineScope(Job())) { today }

    private fun session(id: Long, workout: String, date: LocalDate, status: SessionStatus, self: Boolean, done: Int, kg: Double? = null) = Session(
        id, date, workout, 1, ProgrammeState.StrengthBuilding, false, status, self,
        Catalogue.workout(workout).plan.mapIndexed { i, it ->
            Entry(it, if (i < done) ExerciseState.Done else ExerciseState.NotDone, kg.takeIf { _ -> i == 2 && i < done })
        },
    )

    private val programme = Programme(1, today.minusDays(65), today.minusDays(9), Pause(today.minusDays(38), today.minusDays(10), today.minusDays(9)))
    private val sessions = listOf(
        session(1, "day-2", today.minusDays(7), SessionStatus.Complete, false, 9, 8.0),
        session(2, "day-1", today.minusDays(2), SessionStatus.Complete, true, 0),
        session(3, "day-2", today, SessionStatus.InProgress, false, 2),
    )
    private val busy = Training(today, listOf(programme), sessions, trackWeight = true)
    private val fresh = Training(today, emptyList(), emptyList(), trackWeight = false)
    private val paused = busy.copy(programmes = listOf(Programme(1, today.minusDays(40), pause = Pause(today.minusDays(9), today.plusDays(5)))), sessions = emptyList())

    private val skipped = fresh.copy(
        sessions = listOf(session(4, "day-1", today, SessionStatus.InProgress, false, 0).let { it.copy(entries = it.entries.map { e -> e.copy(state = ExerciseState.Skipped) }) }),
    )

    private val screens: Map<String, @Composable () -> Unit> = mapOf(
        "today" to { TodayScreen(busy, today, model, {}, { _, _ -> }, {}) },
        "today-past" to { TodayScreen(busy, today.minusDays(2), model, {}, { _, _ -> }, {}) },
        "today-fresh" to { TodayScreen(fresh, today, model, {}, { _, _ -> }, {}) },
        "today-paused" to { TodayScreen(paused, today, model, {}, { _, _ -> }, {}) },
        "workout" to { WorkoutScreen(busy, "day-2", today, model, {}, {}) },
        "workout-plan" to { WorkoutScreen(busy, "day-3", today, model, {}, {}) },
        "workout-skipped" to { WorkoutScreen(skipped, "day-1", today, model, {}, {}) },
        "guided" to { GuidedScreen(busy, "day-2", today, 2, model, true, {}, {}) },
        "guided-no-animation" to { GuidedScreen(fresh, "day-1", today, 1, model, true, {}, {}) },
        "plan" to { PlanScreen(busy) {} },
        "settings" to { SettingsScreen(busy, model) },
    )

    private fun draw(size: String, fontScale: Float) {
        var shown by mutableStateOf(screens.keys.first())
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                FormeTheme {
                    CompositionLocalProvider(LocalTextStyle provides MaterialTheme.typography.bodyMedium) {
                        Surface { screens.getValue(shown)() }
                    }
                }
            }
        }
        val out = File("build/screens").apply { mkdirs() }
        val splitWords = mutableListOf<String>()
        for (name in screens.keys) {
            shown = name
            compose.waitForIdle()
            splitWords += splitWords().map { "$name: $it" }
            val image = compose.onRoot().captureToImage().asAndroidBitmap()
            val colours = (0 until image.width step 7).flatMap { x -> (0 until image.height step 7).map { image.getPixel(x, it) } }.toSet()
            assertTrue("$name is almost empty", colours.size > 10)
            File(out, "$name-$size.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        db.close()
        assertEquals("words split across lines", emptyList<String>(), splitWords)
    }

    private fun splitWords(): List<String> = compose.onAllNodes(hasText("", substring = true), useUnmergedTree = true).fetchSemanticsNodes().flatMap { node ->
        val layouts = mutableListOf<TextLayoutResult>()
        node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
        layouts.flatMap { layout ->
            val text = layout.layoutInput.text.text
            (0 until layout.lineCount - 1).map(layout::getLineEnd)
                .filter { it in 1 until text.length && text[it - 1].isLetterOrDigit() && text[it].isLetterOrDigit() }
                .map { text.take(it) + "|" + text.drop(it) }
        }
    }

    @Test
    @Config(qualifiers = "w390dp-h764dp-xhdpi")
    fun `date dialog`() {
        compose.setContent { FormeTheme { ResumeDialog(paused, {}, {}) } }
        val image = compose.onNode(isDialog()).captureToImage().asAndroidBitmap()
        File("build/screens").apply { mkdirs() }.resolve("dialog-normal.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
        db.close()
    }

    @Test
    @Config(qualifiers = "w390dp-h764dp-xhdpi")
    fun `normal phone`() = draw("normal", 1f)

    @Test
    @Config(qualifiers = "w360dp-h560dp-xhdpi")
    fun `small phone`() = draw("small", 1f)

    @Test
    @Config(qualifiers = "w360dp-h720dp-xhdpi")
    fun `200 percent text`() = draw("large", 2f)
}
