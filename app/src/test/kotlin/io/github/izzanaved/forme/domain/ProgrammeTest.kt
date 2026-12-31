package io.github.izzanaved.forme.domain

import io.github.izzanaved.forme.domain.ProgrammeState.Finished
import io.github.izzanaved.forme.domain.ProgrammeState.Foundation
import io.github.izzanaved.forme.domain.ProgrammeState.NotStarted
import io.github.izzanaved.forme.domain.ProgrammeState.Paused
import io.github.izzanaved.forme.domain.ProgrammeState.ProgressiveOverload
import io.github.izzanaved.forme.domain.ProgrammeState.StrengthBuilding
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** All dates are invented. 1 March 2023 is a Wednesday. */
class ProgrammeTest {
    private val start = LocalDate.of(2023, 3, 1)
    private fun day(n: Long) = start.plusDays(n - 1)
    private fun on(date: LocalDate, vararg programmes: Programme) = positionOn(date, programmes.toList())
    private fun state(date: LocalDate, vararg programmes: Programme) = on(date, *programmes).state

    @Test
    fun `without a programme nothing has started`() {
        assertEquals(Position(NotStarted), on(start))
        assertEquals(NotStarted, state(day(0), Programme(1, start)))
    }

    @Test
    fun `foundation goes on until phase 2 is chosen`() {
        val programme = Programme(1, start)
        assertEquals(Position(Foundation, 1, programme = programme), on(day(1), programme))
        assertEquals(1, on(day(7), programme).week)
        assertEquals(2, on(day(8), programme).week)
        assertEquals(Foundation, state(day(400), programme))
    }

    @Test
    fun `phases 2 and 3 are 28 days each and nothing restarts afterwards`() {
        val programme = Programme(1, start, phase2Start = day(20))
        assertEquals(Foundation, state(day(19), programme))
        assertEquals(StrengthBuilding to 1, on(day(20), programme).run { state to week })
        assertEquals(StrengthBuilding to 4, on(day(47), programme).run { state to week })
        assertEquals(ProgressiveOverload to 1, on(day(48), programme).run { state to week })
        assertEquals(ProgressiveOverload to 4, on(day(75), programme).run { state to week })
        assertEquals(Finished to null, on(day(76), programme).run { state to week })
        assertEquals(Finished, state(day(2000), programme))
    }

    @Test
    fun `a pause lasts until the user resumes, even past its planned end`() {
        val programme = Programme(1, start, pause = Pause(day(10), day(20)))
        assertEquals(Foundation, state(day(9), programme))
        assertEquals(Paused, state(day(10), programme))
        assertEquals(Paused, state(day(21), programme))
        assertEquals(Paused, state(day(300), programme))
    }

    @Test
    fun `resuming early, on time or late ends the pause on that date`() {
        for (resumed in listOf(12L, 21L, 60L)) {
            val programme = Programme(1, start, pause = Pause(day(10), day(20), day(resumed)))
            assertEquals(Paused, state(day(resumed - 1), programme))
            assertEquals(Foundation, state(day(resumed), programme))
        }
    }

    @Test
    fun `exactly seven dates after resuming are lighter, even midweek`() {
        val programme = Programme(1, start, phase2Start = day(30), pause = Pause(day(10), day(29), day(30)))
        assertFalse(on(day(29), programme).lighter)
        assertTrue(on(day(30), programme).lighter)
        assertTrue(on(day(36), programme).lighter)
        assertFalse(on(day(37), programme).lighter)
        assertEquals(StrengthBuilding, state(day(30), programme))
    }

    @Test
    fun `lighter dates follow the resume date, not the phase 2 date`() {
        val pause = Pause(day(10), day(20), day(21))
        val later = Programme(1, start, phase2Start = day(40), pause = pause)
        assertEquals(Foundation, state(day(39), later))
        assertTrue(on(day(27), later).lighter)
        assertFalse(on(day(40), later).lighter)
        val earlier = Programme(1, start, phase2Start = day(5), pause = pause)
        assertEquals(StrengthBuilding, state(day(21), earlier))
        assertTrue(on(day(21), earlier).lighter)
    }

    @Test
    fun `choosing a phase 2 date never ends a pause`() {
        val programme = Programme(1, start, phase2Start = day(12), pause = Pause(day(10), day(20)))
        assertEquals(Paused, state(day(12), programme))
        assertEquals(Paused, state(day(90), programme))
    }

    @Test
    fun `phase 2 counts from the first unpaused date when it was set inside the pause`() {
        val programme = Programme(1, start, phase2Start = day(12), pause = Pause(day(10), day(20), day(21)))
        assertEquals(1, on(day(21), programme).week)
        assertEquals(StrengthBuilding, state(day(48), programme))
        assertEquals(ProgressiveOverload, state(day(49), programme))
    }

    @Test
    fun `a pause inside phase 2 or 3 moves later dates and shortens nothing`() {
        val inPhase2 = Programme(1, start, phase2Start = day(1), pause = Pause(day(11), day(20), day(21)))
        assertEquals(StrengthBuilding to 2, on(day(21), inPhase2).run { state to week })
        assertEquals(StrengthBuilding, state(day(38), inPhase2))
        assertEquals(ProgressiveOverload, state(day(39), inPhase2))
        assertEquals(ProgressiveOverload, state(day(66), inPhase2))
        assertEquals(Finished, state(day(67), inPhase2))
        val inPhase3 = Programme(1, start, phase2Start = day(1), pause = Pause(day(40), day(49), day(50)))
        assertEquals(ProgressiveOverload, state(day(66), inPhase3))
        assertEquals(Finished, state(day(67), inPhase3))
    }

    @Test
    fun `a date belongs to the latest programme that had started`() {
        val old = Programme(1, start, pause = Pause(day(10), day(20)))
        val new = Programme(2, day(50))
        assertEquals(old, on(day(49), new, old).programme)
        assertEquals(Paused, state(day(49), new, old))
        assertEquals(Position(Foundation, 1, programme = new), on(day(50), new, old))
        assertFalse("the old pause was never resumed", on(day(50), new, old).lighter)
    }

    @Test
    fun `a leap day and the year end count as ordinary days`() {
        val programme = Programme(1, LocalDate.of(2023, 12, 1), phase2Start = LocalDate.of(2024, 2, 10))
        assertEquals(StrengthBuilding, state(LocalDate.of(2024, 3, 8), programme))
        assertEquals(ProgressiveOverload, state(LocalDate.of(2024, 3, 9), programme))
        assertEquals(5, on(LocalDate.of(2023, 12, 31), programme).week)
    }

    @Test
    fun `phase 2 is suggested after 28 unpaused days of foundation`() {
        fun suggests(n: Long, programme: Programme) = suggestsPhase2(day(n), listOf(programme))
        assertFalse(suggests(28, Programme(1, start)))
        assertTrue(suggests(29, Programme(1, start)))
        assertFalse(suggests(29, Programme(1, start, suggestionDismissed = true)))
        assertFalse(suggests(29, Programme(1, start, phase2Start = day(40))))
        val paused = Programme(1, start, pause = Pause(day(11), day(20), day(21)))
        assertFalse(suggests(38, paused))
        assertTrue(suggests(39, paused))
        assertFalse(suggests(60, Programme(1, start, pause = Pause(day(30), day(40)))))
        assertFalse(suggestsPhase2(start, emptyList()))
    }

    @Test
    fun `impossible dates are named`() {
        val today = day(100)
        fun problem(programme: Programme, vararg earlier: Programme) = dateProblem(programme, earlier.toList(), today)
        assertNull(problem(Programme(1, start)))
        assertNull(problem(Programme(1, day(200))))
        assertNull(problem(Programme(1, start, day(5), Pause(day(10), day(10), day(11)))))
        assertEquals(DateProblem.StartNotAfterPreviousProgramme, problem(Programme(2, start), Programme(1, start)))
        assertEquals(DateProblem.PauseBeforeStart, problem(Programme(1, start, pause = Pause(day(0), day(10)))))
        assertEquals(DateProblem.PauseEndsBeforeItStarts, problem(Programme(1, start, pause = Pause(day(10), day(9)))))
        assertEquals(DateProblem.ResumedBeforePause, problem(Programme(1, start, pause = Pause(day(10), day(20), day(10)))))
        assertNull(problem(Programme(1, start, pause = Pause(day(10), day(20), day(100)))))
        assertEquals(DateProblem.ResumedInFuture, problem(Programme(1, start, pause = Pause(day(10), day(20), day(101)))))
        assertEquals(DateProblem.Phase2BeforeStart, problem(Programme(1, start, phase2Start = day(0))))
    }

    @Test
    fun `a scheduled programme does not become the current one before it starts`() {
        val today = LocalDate.of(2023, 3, 15)
        val old = Programme(1, today.minusDays(300))
        val current = Programme(2, today.minusDays(40))
        val scheduled = Programme(3, today.plusDays(20))
        val all = listOf(old, current, scheduled)
        assertEquals(current, currentProgramme(all, today))
        assertEquals(scheduled, scheduledProgramme(all, today))
        assertEquals(scheduled, currentProgramme(all, today.plusDays(20)))
        assertNull(scheduledProgramme(all, today.plusDays(20)))
        assertEquals("the only programme can be edited before it starts", scheduled, currentProgramme(listOf(scheduled), today))
        assertNull(scheduledProgramme(listOf(scheduled), today))
        assertNull(currentProgramme(emptyList(), today))
    }

    @Test
    fun `the current programme must keep starting between its neighbours`() {
        val today = LocalDate.of(2023, 3, 15)
        val old = Programme(1, today.minusDays(300))
        val current = Programme(2, today.minusDays(40))
        val scheduled = Programme(3, today.plusDays(20))
        val all = listOf(old, current, scheduled)
        assertNull(dateProblem(current.copy(start = today.minusDays(50)), all, today))
        assertNull(dateProblem(current.copy(pause = Pause(today.minusDays(5), today, resumed = today)), all, today))
        assertEquals(DateProblem.StartNotAfterPreviousProgramme, dateProblem(current.copy(start = old.start), all, today))
        assertEquals(DateProblem.StartNotBeforeNextProgramme, dateProblem(current.copy(start = scheduled.start), all, today))
        assertEquals(DateProblem.StartNotAfterPreviousProgramme, dateProblem(scheduled.copy(start = current.start), all, today))
        assertEquals(DateProblem.StartNotAfterPreviousProgramme, dateProblem(Programme(0, scheduled.start), all, today))
    }
}
