package io.github.izzanaved.forme.data

import io.github.izzanaved.forme.domain.Catalogue
import io.github.izzanaved.forme.domain.DateProblem
import io.github.izzanaved.forme.domain.ExerciseState.Done
import io.github.izzanaved.forme.domain.ExerciseState.NotDone
import io.github.izzanaved.forme.domain.ExerciseState.Skipped
import io.github.izzanaved.forme.domain.LoggedWeight
import io.github.izzanaved.forme.domain.Pause
import io.github.izzanaved.forme.domain.Programme
import io.github.izzanaved.forme.domain.ProgrammeState
import io.github.izzanaved.forme.domain.Session
import io.github.izzanaved.forme.domain.SessionStatus.Complete
import io.github.izzanaved.forme.domain.SessionStatus.InProgress
import io.github.izzanaved.forme.domain.SessionStatus.Partial
import io.github.izzanaved.forme.domain.positionOn
import io.github.izzanaved.forme.domain.prescribe
import io.github.izzanaved.forme.domain.weightHistory
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** Uses a real database file. All dates are invented. */
@RunWith(RobolectricTestRunner::class)
class TrainingRepositoryTest {
    private var today = LocalDate.of(2023, 3, 15)
    private var db = FormeDatabase.open(RuntimeEnvironment.getApplication())
    private var repository = TrainingRepository(db) { today }

    /** What a killed process does: everything not in the file is gone. */
    private fun restart() {
        db.close()
        db = FormeDatabase.open(RuntimeEnvironment.getApplication())
        repository = TrainingRepository(db) { today }
    }

    @After
    fun close() = db.close()

    private suspend fun sessions() = repository.sessions.first()
    private suspend fun only(): Session = sessions().single()
    private suspend fun programme(): Programme = repository.programmes.first().last()
    private fun Session.states() = entries.associate { it.planned.exerciseId to it.state }.filterValues { it != NotDone }
    private suspend fun finishAll(id: Long) = only().entries.forEach { repository.setState(id, it.planned.exerciseId, Done) }

    @Test
    fun `a new install has no programme, no sessions and tracks completion only`() = runBlocking {
        assertEquals(emptyList<Programme>(), repository.programmes.first())
        assertEquals(emptyList<Session>(), sessions())
        assertFalse(repository.trackWeight.first())
    }

    @Test
    fun `an opened workout keeps the plan for its own date`() = runBlocking {
        repository.startProgramme(today.minusDays(40))
        repository.edit(programme().copy(phase2Start = today.minusDays(5)))
        repository.open(today, "day-2")
        repository.open(today.minusDays(10), "day-2")
        val (backdated, current) = sessions()
        assertEquals(ProgrammeState.Foundation, backdated.state)
        assertEquals(2, backdated.entries[1].planned.sets)
        assertEquals(ProgrammeState.StrengthBuilding, current.state)
        assertEquals(Catalogue.workout("day-2").plan, current.entries.map { it.planned })
        assertEquals(programme().id, current.programmeId)
        assertEquals(InProgress, current.status)
    }

    @Test
    fun `opening the same workout again returns the same session`() = runBlocking {
        val id = repository.open(today, "day-1")
        repository.setState(id, "warm-up", Done)
        assertEquals(id, repository.open(today, "day-1"))
        assertEquals(mapOf("warm-up" to Done), only().states())
    }

    @Test
    fun `future dates cannot be opened or completed`() {
        assertThrows(IllegalArgumentException::class.java) { runBlocking { repository.open(today.plusDays(1), "day-1") } }
        assertThrows(IllegalArgumentException::class.java) { runBlocking { repository.markComplete(today.plusDays(1), "day-1") } }
        assertEquals(emptyList<Session>(), runBlocking { sessions() })
    }

    @Test
    fun `a partly done workout survives the process being killed`() = runBlocking {
        val id = repository.open(today, "day-2")
        repository.setState(id, "warm-up", Done)
        repository.setState(id, "leg-press", Skipped)
        repository.setWeight(id, "dumbbell-romanian-deadlift", 8.5)
        val before = only()
        restart()
        assertEquals(before, only())
    }

    @Test
    fun `an open workout stays on its date when midnight passes`() = runBlocking {
        val date = today
        val id = repository.open(date, "day-1")
        today = today.plusDays(1)
        repository.setState(id, "warm-up", Done)
        repository.finish(id)
        assertEquals(date, only().date)
        assertEquals(Partial, only().status)
    }

    @Test
    fun `finishing depends on what was done, and does nothing when nothing was`() = runBlocking {
        val id = repository.open(today, "day-1")
        repository.setState(id, "warm-up", Skipped)
        repository.finish(id)
        assertEquals(InProgress, only().status)
        finishAll(id)
        assertEquals("only finishing completes it", InProgress, only().status)
        repository.finish(id)
        repository.finish(id)
        assertEquals(Complete, only().status)
        assertFalse(only().selfReported)
    }

    @Test
    fun `correcting a finished workout updates its status`() = runBlocking {
        val id = repository.open(today, "day-1")
        finishAll(id)
        repository.finish(id)
        repository.setState(id, "dead-bug", NotDone)
        assertEquals(Partial, only().status)
        repository.setState(id, "dead-bug", Done)
        assertEquals(Complete, only().status)
    }

    @Test
    fun `marking complete makes no exercise logs`() = runBlocking {
        repository.markComplete(today, "day-3")
        assertEquals(Complete, only().status)
        assertTrue(only().selfReported)
        assertEquals(emptyMap<String, Any>(), only().states())
        assertEquals(9, only().entries.size)
    }

    @Test
    fun `marking complete keeps real logs and invents none`() = runBlocking {
        val id = repository.open(today, "day-2")
        repository.setState(id, "leg-press", Done)
        repository.setWeight(id, "leg-press", 40.0)
        repository.setState(id, "plank", Skipped)
        repository.markComplete(today, "day-2")
        assertTrue(only().selfReported)
        assertEquals(mapOf("leg-press" to Done, "plank" to Skipped), only().states())
        assertEquals(listOf(LoggedWeight(today, 40.0)), weightHistory("leg-press", sessions()))
    }

    @Test
    fun `completing twice, even at the same moment, leaves one session`() = runBlocking {
        List(8) { async(Dispatchers.IO) { repository.markComplete(today, "day-1") } }.awaitAll()
        assertEquals(Complete, only().status)
        val id = repository.open(today, "day-2")
        val entries = sessions().last().entries
        entries.forEach { repository.setState(id, it.planned.exerciseId, Done) }
        repository.finish(id)
        repository.markComplete(today, "day-2")
        assertFalse("a really finished workout is not turned into a self-reported one", sessions().last().selfReported)
    }

    @Test
    fun `undoing removes an empty self-reported workout but never real logs`() = runBlocking {
        repository.undoFinish(repository.markComplete(today, "day-1"))
        assertEquals(emptyList<Session>(), sessions())
        val id = repository.open(today, "day-1")
        repository.setState(id, "warm-up", Done)
        repository.markComplete(today, "day-1")
        repository.undoFinish(id)
        assertEquals(InProgress, only().status)
        assertFalse(only().selfReported)
        assertEquals(mapOf("warm-up" to Done), only().states())
    }

    @Test
    fun `undoing never removes a weight that was only typed in`() = runBlocking {
        val id = repository.open(today, "day-2")
        repository.setWeight(id, "leg-press", 40.0)
        repository.markComplete(today, "day-2")
        repository.undoFinish(id)
        assertEquals(40.0, only().entries[1].weightKg)
    }

    @Test
    fun `a self-reported workout stays complete while details are added`() = runBlocking {
        val id = repository.markComplete(today, "day-1")
        repository.setState(id, "warm-up", Done)
        assertEquals(Complete, only().status)
        assertTrue(only().selfReported)
        finishAll(id)
        assertFalse("every exercise is now really logged", only().selfReported)
    }

    @Test
    fun `changing any programme date leaves logged workouts as they were`() = runBlocking {
        repository.startProgramme(today.minusDays(40))
        repository.edit(programme().copy(phase2Start = today.minusDays(5)))
        val id = repository.open(today, "day-2")
        repository.setState(id, "leg-press", Done)
        val before = only()
        val start = today.minusDays(60)
        assertNull(repository.edit(programme().copy(start = start, phase2Start = null, pause = Pause(today.minusDays(9), today))))
        assertEquals(before, only())
        assertEquals(ProgrammeState.Paused, positionOn(today, repository.programmes.first()).state)
    }

    @Test
    fun `a new programme keeps the old one, its pause and all history`() = runBlocking {
        repository.startProgramme(today.minusDays(40))
        repository.edit(programme().copy(pause = Pause(today.minusDays(20), today.minusDays(10))))
        val old = programme()
        repository.open(today.minusDays(15), "day-1")
        val before = only()
        assertNull(repository.startProgramme(today))
        assertEquals(listOf(old), repository.programmes.first().dropLast(1))
        assertEquals(before, only())
        assertEquals(ProgrammeState.Paused, before.state)
        restart()
        assertEquals(2, repository.programmes.first().size)
        assertEquals(old, repository.programmes.first().first())
    }

    @Test
    fun `impossible dates are refused and change nothing`() = runBlocking {
        repository.startProgramme(today.minusDays(40))
        val before = repository.programmes.first()
        assertEquals(DateProblem.StartNotAfterPreviousProgramme, repository.startProgramme(today.minusDays(40)))
        assertEquals(DateProblem.Phase2BeforeStart, repository.edit(programme().copy(phase2Start = today.minusDays(41))))
        assertEquals(before, repository.programmes.first())
    }

    @Test
    fun `a workout during the pause uses foundation and does not end the pause`() = runBlocking {
        repository.startProgramme(today.minusDays(40))
        repository.edit(programme().copy(phase2Start = today.minusDays(20), pause = Pause(today.minusDays(3), today)))
        val before = repository.programmes.first()
        repository.markComplete(today, "day-2")
        assertEquals(ProgrammeState.Paused, only().state)
        assertEquals(prescribe(Catalogue.workout("day-2"), positionOn(today, before)), only().entries.map { it.planned })
        assertEquals(before, repository.programmes.first())
    }

    @Test
    fun `an exercise finished without a weight has none, whatever was lifted before`() = runBlocking {
        val earlier = repository.open(today.minusDays(7), "day-2")
        repository.setWeight(earlier, "leg-press", 40.0)
        repository.setState(earlier, "leg-press", Done)
        val id = repository.open(today, "day-2")
        repository.setState(id, "leg-press", Done)
        assertNull(sessions().last().entries[1].weightKg)
    }

    @Test
    fun `a wrong tick or a tracking change never deletes a weight`() = runBlocking {
        repository.setTrackWeight(true)
        val id = repository.open(today, "day-2")
        repository.setWeight(id, "leg-press", 40.0)
        repository.setState(id, "leg-press", Done)
        repository.setTrackWeight(false)
        repository.setState(id, "leg-press", NotDone)
        repository.setState(id, "leg-press", Done)
        repository.setTrackWeight(true)
        restart()
        assertTrue(repository.trackWeight.first())
        assertEquals(40.0, only().entries[1].weightKg)
        repository.setWeight(id, "leg-press", null)
        assertNull(only().entries[1].weightKg)
    }

    @Test
    fun `impossible weights are refused`() {
        val id = runBlocking { repository.open(today, "day-2") }
        for (weight in listOf(0.0, -5.0, Double.NaN, Double.POSITIVE_INFINITY, 1000.5)) {
            assertThrows(IllegalArgumentException::class.java) { runBlocking { repository.setWeight(id, "leg-press", weight) } }
        }
        assertThrows("a plank has no weight", IllegalArgumentException::class.java) {
            runBlocking { repository.setWeight(id, "plank", 10.0) }
        }
        assertThrows("not part of this workout", IllegalArgumentException::class.java) {
            runBlocking { repository.setState(id, "hammer-curl", Done) }
        }
    }

    @Test
    fun `an exercise and its weight are saved together or not at all`() = runBlocking {
        val id = repository.open(today, "day-2")
        repository.setWeight(id, "leg-press", 30.0)
        db.failOn("UPDATE OF state ON session_exercise")
        assertTrue(runCatching { repository.complete(id, "leg-press", 40.0) }.isFailure)
        assertEquals(30.0, only().entries[1].weightKg)
        assertEquals(NotDone, only().entries[1].state)
        db.stopFailing()
        repository.complete(id, "leg-press", 40.0)
        assertEquals(40.0, only().entries[1].weightKg)
        assertEquals(Done, only().entries[1].state)
        assertTrue(runCatching { repository.complete(id, "leg-press", 5000.0) }.isFailure)
        assertEquals(40.0, only().entries[1].weightKg)
    }

    @Test
    fun `a session is created with its whole plan or not at all`() = runBlocking {
        db.failOn("INSERT ON session_exercise")
        assertTrue(runCatching { repository.open(today, "day-1") }.isFailure)
        assertTrue(runCatching { repository.markComplete(today, "day-1") }.isFailure)
        assertEquals(emptyList<Session>(), sessions())
        db.stopFailing()
        assertEquals(repository.open(today, "day-1"), only().id)
    }

    @Test
    fun `undoing the same workout twice is harmless`() = runBlocking {
        val id = repository.markComplete(today, "day-1")
        List(4) { async(Dispatchers.IO) { repository.undoFinish(id) } }.awaitAll()
        assertEquals(emptyList<Session>(), sessions())
        val real = repository.open(today, "day-1")
        repository.setState(real, "warm-up", Done)
        repository.finish(real)
        List(4) { async(Dispatchers.IO) { repository.undoFinish(real) } }.awaitAll()
        assertEquals(mapOf("warm-up" to Done), only().states())
    }

    @Test
    fun `only an unfinished session with nothing done can be discarded`() = runBlocking {
        val id = repository.open(today, "day-1")
        only().entries.forEach { repository.setState(id, it.planned.exerciseId, Skipped) }
        repository.setState(id, "warm-up", Done)
        assertTrue(runCatching { repository.discard(id) }.isFailure)
        repository.setState(id, "warm-up", Skipped)
        repository.discard(id)
        repository.discard(id)
        assertEquals(emptyList<Session>(), sessions())
        val finished = repository.markComplete(today, "day-1")
        assertTrue(runCatching { repository.discard(finished) }.isFailure)
        assertEquals(1, sessions().size)
    }

    @Test
    fun `the paused programme can still be resumed when a later one is scheduled`() = runBlocking {
        repository.startProgramme(today.minusDays(40))
        val paused = programme().copy(pause = Pause(today.minusDays(9), today))
        repository.edit(paused)
        assertNull(repository.startProgramme(today.plusDays(30)))
        assertNull(repository.edit(paused.copy(pause = paused.pause!!.copy(resumed = today))))
        val (current, scheduled) = repository.programmes.first()
        assertEquals(today, current.pause!!.resumed)
        assertNull(repository.edit(scheduled.copy(start = today.plusDays(31))))
        repository.cancelScheduled(scheduled.id)
        repository.cancelScheduled(scheduled.id)
        assertEquals(listOf(current), repository.programmes.first())
        assertTrue("a programme that has started stays", runCatching { repository.cancelScheduled(current.id) }.isFailure)
    }
}
