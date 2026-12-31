package io.github.izzanaved.forme.domain

import io.github.izzanaved.forme.domain.ExerciseState.Done
import io.github.izzanaved.forme.domain.ExerciseState.NotDone
import io.github.izzanaved.forme.domain.ExerciseState.Skipped
import io.github.izzanaved.forme.domain.SessionStatus.Complete
import io.github.izzanaved.forme.domain.SessionStatus.InProgress
import io.github.izzanaved.forme.domain.SessionStatus.Partial
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** All dates are invented. 6 March 2023 is a Monday. */
class SessionsTest {
    private val monday = LocalDate.of(2023, 3, 6)
    private val sunday = monday.plusDays(6)
    private var nextId = 1L

    private fun entry(state: ExerciseState, kg: Double? = null, id: String = "leg-press") =
        Entry(Planned(id, Section.Strength, 3, 12, 12, Amount.Reps), state, kg)

    private fun session(date: LocalDate, workout: String = "day-1", status: SessionStatus = Complete, vararg entries: Entry = arrayOf(entry(Done))) =
        Session(nextId++, date, workout, null, ProgrammeState.Foundation, false, status, false, entries.toList())

    @Test
    fun `finishing is complete only when every exercise was done`() {
        assertEquals(Complete, finishedStatus(listOf(entry(Done), entry(Done))))
        assertEquals(Partial, finishedStatus(listOf(entry(Done), entry(Skipped))))
        assertEquals(Partial, finishedStatus(listOf(entry(Done), entry(NotDone))))
        assertEquals("nothing was done", InProgress, finishedStatus(listOf(entry(Skipped), entry(NotDone))))
    }

    @Test
    fun `workout days are distinct dates with a completed workout`() {
        val sessions = listOf(
            session(monday), session(monday, "day-2"), session(sunday), session(monday.plusDays(1), status = Partial),
            session(monday.plusDays(2), status = InProgress),
        )
        assertEquals(2, workoutDays(sessions))
        assertEquals(0, workoutDays(emptyList()))
    }

    @Test
    fun `a week runs Monday to Sunday, also across a year end`() {
        assertEquals(monday, weekStart(monday))
        assertEquals(monday, weekStart(sunday))
        assertEquals(LocalDate.of(2024, 12, 30), weekStart(LocalDate.of(2025, 1, 1)))
    }

    @Test
    fun `the week counts distinct completed workouts out of three`() {
        val sessions = listOf(
            session(monday), session(sunday), session(monday.plusDays(1), "day-2", Partial),
            session(monday.minusDays(1), "day-3"), session(sunday.plusDays(1), "day-3"),
        )
        assertEquals(WeekSummary(1, 3), weekSummary(monday.plusDays(3), sessions, emptyList()))
    }

    @Test
    fun `a week with any paused date has no target`() {
        fun target(pause: Pause) = weekSummary(monday, listOf(session(monday)), listOf(Programme(1, monday.minusDays(30), pause = pause)))
        assertEquals(WeekSummary(1, null), target(Pause(sunday, sunday)))
        assertEquals(WeekSummary(1, null), target(Pause(monday.minusDays(9), monday, monday.plusDays(1))))
        assertEquals(WeekSummary(1, 3), target(Pause(monday.minusDays(9), monday, monday)))
        assertEquals(WeekSummary(1, 3), target(Pause(sunday.plusDays(1), sunday.plusDays(9))))
    }

    @Test
    fun `the next workout is the first one not completed this week`() {
        assertEquals("day-1", nextWorkout(monday, emptyList())?.id)
        assertEquals("day-1", nextWorkout(monday, listOf(session(monday.minusDays(1))))?.id)
        assertEquals("day-2", nextWorkout(sunday, listOf(session(monday), session(monday, "day-3")))?.id)
        assertEquals("day-1", nextWorkout(sunday, listOf(session(monday, status = Partial)))?.id)
        assertNull(nextWorkout(sunday, listOf(session(monday), session(monday, "day-2"), session(monday, "day-3"))))
    }

    @Test
    fun `a workout already open on the date comes first`() {
        assertEquals("day-3", nextWorkout(monday, listOf(session(monday, "day-3", InProgress)))?.id)
        assertEquals("day-1", nextWorkout(sunday, listOf(session(monday, "day-3", InProgress)))?.id)
    }

    @Test
    fun `a date shows its best state, and a workout outranks the pause`() {
        val programmes = listOf(Programme(1, monday, pause = Pause(monday.plusDays(1), sunday)))
        fun mark(date: LocalDate, vararg sessions: Session) = dayMark(date, sessions.toList(), programmes)
        assertNull(mark(monday))
        assertEquals(DayMark.Paused, mark(sunday))
        assertEquals(DayMark.Completed, mark(sunday, session(sunday), session(sunday, "day-2", Partial)))
        assertEquals(DayMark.Partial, mark(sunday, session(sunday, status = Partial)))
        assertEquals(DayMark.Partial, mark(monday, session(monday, status = InProgress)))
        assertNull("opened but nothing done", mark(monday, session(monday, "day-1", InProgress, entry(NotDone), entry(Skipped))))
        assertNull(mark(monday, session(sunday)))
    }

    @Test
    fun `weight history holds only weights logged for finished exercises`() {
        val sessions = listOf(
            session(sunday, "day-2", Complete, entry(Done, 40.0)),
            session(monday, "day-2", Partial, entry(Done, 37.5)),
            session(monday.plusDays(1), "day-2", Complete, entry(Done, null)),
            session(monday.plusDays(2), "day-2", Partial, entry(Skipped, 50.0)),
            session(monday.plusDays(3), "day-1", Complete, entry(Done, 20.0, "pec-deck-fly")),
        )
        assertEquals(listOf(LoggedWeight(monday, 37.5), LoggedWeight(sunday, 40.0)), weightHistory("leg-press", sessions))
        assertEquals(emptyList<LoggedWeight>(), weightHistory("hammer-curl", sessions))
    }

    @Test
    fun `the previous weight comes from an earlier date`() {
        val sessions = listOf(session(monday, "day-2", Complete, entry(Done, 37.5)), session(sunday, "day-2", Complete, entry(Done, 40.0)))
        assertEquals(LoggedWeight(sunday, 40.0), previousWeight("leg-press", sunday.plusDays(1), sessions))
        assertEquals(LoggedWeight(monday, 37.5), previousWeight("leg-press", sunday, sessions))
        assertNull(previousWeight("leg-press", monday, sessions))
    }
}
