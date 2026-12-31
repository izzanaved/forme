package io.github.izzanaved.forme.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import io.github.izzanaved.forme.data.FormeDatabase
import io.github.izzanaved.forme.data.TrainingRepository
import io.github.izzanaved.forme.domain.ExerciseState
import io.github.izzanaved.forme.domain.Pause
import io.github.izzanaved.forme.domain.Programme
import io.github.izzanaved.forme.domain.Session
import io.github.izzanaved.forme.domain.SessionStatus
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Drives the whole app over a real database file. All dates are invented; today is a Wednesday. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w390dp-h844dp")
class FormeAppTest {
    @get:Rule
    val compose = createComposeRule()

    private var today = LocalDate.of(2023, 3, 15)
    private val db = FormeDatabase.open(RuntimeEnvironment.getApplication())
    private val repository = TrainingRepository(db) { today }
    private val writes = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val model by lazy { TrainingModel(repository, writes) { today } }

    /** Stops everything that uses the database before closing it. The screens' work ends on the main thread, so it can't be joined. */
    @After
    fun close() {
        val jobs = listOf(writes, model.viewModelScope).map { it.coroutineContext.job.apply { cancel() } }
        compose.waitUntil(5_000) {
            compose.waitForIdle()
            jobs.all { it.isCompleted }
        }
        db.close()
    }

    private fun given(change: suspend TrainingRepository.() -> Unit) = runBlocking { repository.change() }
    private fun programme(change: Programme.() -> Programme) = given {
        startProgramme(today.minusDays(40))
        assertNull(edit(programmes.first().last().change()))
    }

    private fun show(fontScale: Float = 1f) = compose.setContent {
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
            FormeApp(model, reducedMotion = true)
        }
    }

    private fun exists(matcher: SemanticsMatcher) = compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
    private fun wait(what: String, condition: () -> Boolean) = try {
        compose.waitUntil(5_000) { condition() }
    } catch (e: Throwable) {
        throw AssertionError("Not reached: $what", e)
    }

    private fun see(text: String, substring: Boolean = false) = wait(text) { exists(hasText(text, substring)) }
    private fun gone(text: String) = wait("no $text") { !exists(hasText(text)) }
    private fun tap(matcher: SemanticsMatcher) {
        wait(matcher.description) { exists(matcher and hasClickAction()) }
        val node = compose.onAllNodes(matcher and hasClickAction()).onFirst()
        runCatching { node.performScrollTo() }
        node.performClick()
    }

    private fun tap(text: String) = tap(hasText(text))
    private fun tapIcon(name: String) = tap(hasContentDescription(name))
    private fun tab(name: String) = tap(hasText(name) and SemanticsMatcher("tab") { it.config.getOrNull(SemanticsProperties.Role).toString() == "Tab" })
    private fun sessions(): List<Session> = runBlocking { repository.sessions.first() }
    private fun saved(what: String, condition: (List<Session>) -> Boolean) = wait(what) { condition(sessions()) }
    private fun trackWeight() = given { setTrackWeight(true) }

    @Test
    fun `a fresh install recommends day 1 and shows all three workouts in Plan`() {
        show()
        see("No start date yet")
        see("Set a start date")
        see("0 of 3 workouts")
        see("Start Day 1")
        tab("Plan")
        for (name in listOf("Chest, biceps and triceps", "Legs and glutes", "Back and shoulders")) see(name)
        tap(hasText("Legs and glutes"))
        see("Quads, glutes · 2 sets of 12")
        see("10–15 min")
        assertEquals("looking at a workout starts nothing", emptyList<Session>(), sessions())
    }

    @Test
    fun `the checklist and guided mode share one session`() {
        show()
        tap("Start Day 1")
        see("Day 1, 0 of 9 done")
        tapIcon("Easy cardio done")
        see("Day 1, 1 of 9 done")
        tap("Continue: Machine chest press")
        see("2 of 9")
        tap("Complete & Next")
        see("3 of 9")
        tap("Skip")
        see("4 of 9")
        tapIcon("Close and return to the checklist")
        see("Day 1, 2 of 9 done")
        compose.onNode(hasContentDescription("Machine chest press done")).assertIsOn()
        compose.onNode(hasContentDescription("Pec deck fly done")).assertIsOff()
        see("Chest · 2 sets of 12 · Skipped")
        tapIcon("Machine chest press done")
        see("Day 1, 1 of 9 done")
    }

    @Test
    fun `finishing early asks first and says it is partly done`() {
        show()
        tap("Start Day 1")
        tapIcon("Easy cardio done")
        see("Day 1, 1 of 9 done")
        tap("Finish workout")
        see("Finish with 1 of 9 done?")
        assertEquals(SessionStatus.InProgress, sessions().single().status)
        tap("Finish")
        see("Partly done")
        see("0 of 3 workouts")
        assertEquals(SessionStatus.Partial, sessions().single().status)
    }

    @Test
    fun `marking as done asks first, adds no exercise logs and can be undone`() {
        show()
        tap("Mark as done")
        see("Mark Day 1 as done?")
        tap("Cancel")
        gone("Mark Day 1 as done?")
        assertEquals(emptyList<Session>(), sessions())
        tap("Mark as done")
        tap("Yes, mark it done")
        see("Completed, marked by you")
        see("1 of 3 workouts")
        val session = sessions().single()
        assertTrue(session.selfReported && session.entries.all { it.state == ExerciseState.NotDone })
        tap("Edit this workout")
        tap("Undo completion")
        see("Start Day 1")
        assertEquals(emptyList<Session>(), sessions())
    }

    @Test
    fun `an earlier date can be logged and a later one cannot`() {
        show()
        tapIcon("Monday 13 March")
        see("Monday 13 March")
        tap("Mark as done")
        tap("Yes, mark it done")
        see("Completed, marked by you")
        assertEquals(today.minusDays(2), sessions().single().date)
        tap("Back to today")
        compose.onNode(hasContentDescription("Wednesday 15 March, today")).assertIsSelected()
        tapIcon("Friday 17 March")
        see("You can start or log this workout when the day comes.")
        assertTrue(!exists(hasText("Mark as done")) && !exists(hasText("Start Day 2")))
    }

    @Test
    fun `rest guidance shows whether weights are tracked or not`() {
        show()
        tap("Start Day 1")
        tap(hasText("Machine chest press"))
        see("Rest 60–90 sec between sets")
        assertTrue(!exists(hasSetTextAction()))
        trackWeight()
        wait("weight field") { exists(hasSetTextAction()) }
        see("Rest 60–90 sec between sets")
        compose.onNode(hasText("Rest 60–90 sec between sets")).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w360dp-h565dp") // A 640dp phone, less Android's own bars.
    fun `rest guidance needs no scrolling on a small phone, even with a weight field`() {
        trackWeight()
        given {
            val id = open(today.minusDays(7), "day-2")
            setWeight(id, "dumbbell-romanian-deadlift", 8.0)
            setState(id, "dumbbell-romanian-deadlift", ExerciseState.Done)
            open(today, "day-2")
        }
        show()
        tap("Continue Day 2")
        tap(hasText("Dumbbell Romanian deadlifts") and !hasText("Continue", substring = true))
        see("Last time: 8 kg", substring = true)
        val rest = compose.onNode(hasText("Rest 60–90 sec between sets, up to 2 min"))
        val button = compose.onNode(hasText("Complete & Next")).fetchSemanticsNode().boundsInRoot
        assertTrue(rest.fetchSemanticsNode().let { it.positionInRoot.y + it.size.height } <= button.top)
    }

    @Test
    fun `last time's weight is only shown, never saved for today`() {
        trackWeight()
        given {
            val id = open(today.minusDays(7), "day-2")
            setWeight(id, "leg-press", 40.0)
            setState(id, "leg-press", ExerciseState.Done)
            finish(id)
            open(today, "day-2")
        }
        show()
        tap("Continue Day 2")
        tap(hasText("Leg press"))
        see("Last time: 40 kg", substring = true)
        see("Rest 60–90 sec between sets, up to 2 min")
        tap("Complete & Next")
        saved("leg press done") { it.last().entries[1].state == ExerciseState.Done }
        assertNull(sessions().last().entries[1].weightKg)
        tapIcon("Previous exercise")
        see("Leg press")
        wait("weight field") { exists(hasSetTextAction()) }
        compose.onNode(hasSetTextAction()).performTextInput("42,5")
        saved("42.5 kg") { it.last().entries[1].weightKg == 42.5 }
    }

    @Test
    fun `an impossible weight is explained and not saved`() {
        trackWeight()
        given { open(today, "day-2") }
        show()
        tap("Continue Day 2")
        tap(hasText("Leg press"))
        wait("weight field") { exists(hasSetTextAction()) }
        compose.onNode(hasSetTextAction()).performTextInput("5000")
        see("Enter a weight up to 1000 kg")
        assertNull(sessions().single().entries[1].weightKg)
    }

    @Test
    fun `the pause is neutral, allows workouts and ends only when the user resumes`() {
        programme { copy(pause = Pause(today.minusDays(10), today.minusDays(1))) }
        show()
        see("Programme paused")
        see("You’re on a planned pause")
        see("0 workouts")
        assertTrue(!exists(hasText("of 3", substring = true)))
        tap(hasText("Back and shoulders"))
        tap("Mark as done")
        tap("Yes, mark it done")
        see("Completed, marked by you")
        tapIcon("Back")
        see("Programme paused")
        see("1 workout")
        tap("Resume programme")
        see("Strength building from")
        tap("Save")
        see("Strength building, week 1 of 4, lighter return")
        val programme = runBlocking { repository.programmes.first().single() }
        assertEquals(today, programme.pause!!.resumed)
        assertEquals(today, programme.phase2Start)
    }

    @Test
    fun `the phase 2 suggestion appears once and can be dismissed`() {
        programme { this }
        show()
        see("Ready for strength building?")
        tap("Not now")
        gone("Ready for strength building?")
        assertTrue(runBlocking { repository.programmes.first().single() }.suggestionDismissed)
        assertNull(runBlocking { repository.programmes.first().single() }.phase2Start)
    }

    @Test
    fun `a start date can be set, and a new programme keeps the old one`() {
        show()
        tap("Set a start date")
        tap("Save")
        see("Foundation, week 1")
        today = today.plusDays(7)
        compose.runOnIdle { model.refreshToday() }
        tab("Settings")
        tap("Start a new programme")
        tap("Save")
        wait("two programmes") { runBlocking { repository.programmes.first().size } == 2 }
    }

    @Test
    fun `Settings changes tracking and refuses impossible dates`() {
        programme { this }
        show()
        tab("Settings")
        tap(hasText("Completion and weight", substring = true))
        wait("tracking on") { runBlocking { repository.trackWeight.first() } }
        tap(hasText("Pause"))
        see("Choose both dates, or clear both for no pause.", substring = true)
        tap("Cancel")
        gone("Save")
        assertNull(runBlocking { repository.programmes.first().single() }.pause)
    }

    @Test
    fun `guided mode comes back on the same exercise after the app was closed by Android`() {
        val restoration = StateRestorationTester(compose)
        restoration.setContent { FormeApp(model, reducedMotion = true) }
        tap("Start Day 1")
        tap("Continue: Easy cardio")
        tap("Complete & Next")
        see("2 of 9")
        restoration.emulateSavedInstanceStateRestore()
        see("2 of 9")
        see("Machine chest press")
    }

    @Test
    fun `an exercise without an approved animation says so and still gives guidance`() {
        show()
        tap("Start Day 1")
        tap(hasText("Machine chest press"))
        see("No animation yet")
        see("Set the seat so the handles are level with the middle of your chest.", substring = true)
    }

    @Test
    fun `an approved animation shows a still when animations are turned off`() {
        given { open(today, "day-2") }
        show()
        tap("Continue Day 2")
        tap(hasText("Leg press"))
        wait("Play") { exists(hasContentDescription("Play")) }
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp")
    fun `a small phone with 200 percent text can still do everything`() {
        show(fontScale = 2f)
        tap("Start Day 1")
        tap("Continue: Easy cardio")
        see("1 of 9")
        compose.onNode(hasText("Complete & Next")).assertIsDisplayed()
        compose.onNode(hasText("Skip")).assertIsDisplayed()
        tap("Complete & Next")
        see("2 of 9")
        compose.onNode(hasText("Rest 60–90 sec between sets")).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `screens have headings and controls are large enough to tap`() {
        show()
        wait("heading") { exists(hasText("Today") and isHeading()) }
        compose.onNode(hasContentDescription("Monday 13 March")).fetchSemanticsNode().let {
            assertTrue(it.touchBoundsInRoot.height >= 48 && it.touchBoundsInRoot.width >= 48)
        }
        tap("Start Day 1")
        wait("heading") { exists(hasText("Chest, biceps and triceps") and isHeading()) }
        compose.onNode(hasContentDescription("Easy cardio done")).assertTouchHeightIsEqualTo(48.dp)
    }
}
