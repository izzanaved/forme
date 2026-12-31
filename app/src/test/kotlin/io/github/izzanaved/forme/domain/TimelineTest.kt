package io.github.izzanaved.forme.domain

import io.github.izzanaved.forme.domain.ProgrammeState.Foundation
import io.github.izzanaved.forme.domain.ProgrammeState.Paused
import io.github.izzanaved.forme.domain.ProgrammeState.ProgressiveOverload
import io.github.izzanaved.forme.domain.ProgrammeState.StrengthBuilding
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

/** All dates are invented. */
class TimelineTest {
    private fun day(n: Long) = LocalDate.of(2023, 1, 2).plusDays(n)
    private val started = Programme(1, day(0))

    @Test
    fun `without a phase 2 date foundation is open-ended and later phases have no dates`() {
        assertEquals(
            listOf(Span(Foundation, day(0), null), Span(StrengthBuilding, null, null), Span(ProgressiveOverload, null, null)),
            timeline(started, today = day(40)),
        )
    }

    @Test
    fun `phases follow the phase 2 date, for 28 days each`() {
        assertEquals(
            listOf(
                Span(Foundation, day(0), day(27)),
                Span(StrengthBuilding, day(28), day(55)),
                Span(ProgressiveOverload, day(56), day(83)),
            ),
            timeline(started.copy(phase2Start = day(28)), today = day(3)),
        )
    }

    @Test
    fun `a pause inside a phase splits it and moves the rest`() {
        val programme = started.copy(phase2Start = day(28), pause = Pause(day(30), day(39), resumed = day(42)))
        assertEquals(
            listOf(
                Span(Foundation, day(0), day(27)),
                Span(StrengthBuilding, day(28), day(29)),
                Span(Paused, day(30), day(41)),
                Span(StrengthBuilding, day(42), day(67)),
                Span(ProgressiveOverload, day(68), day(95)),
            ),
            timeline(programme, today = day(50)),
        )
    }

    @Test
    fun `an open pause is expected to end as planned, or not before tomorrow`() {
        val programme = started.copy(pause = Pause(day(10), day(19)))
        fun pauseEnd(today: Long) = timeline(programme, day(today)).first { it.state == Paused }.end
        assertEquals(day(19), pauseEnd(today = 12))
        assertEquals(day(19), pauseEnd(today = 19))
        assertEquals(day(25), pauseEnd(today = 25))
        assertEquals(Span(Foundation, day(20), null), timeline(programme, day(12))[2])
    }

    @Test
    fun `a scheduled programme ends the current one`() {
        assertEquals(listOf(Span(Foundation, day(0), day(49))), timeline(started, day(40), next = day(50)))
        assertEquals(
            listOf(Span(Foundation, day(0), day(27)), Span(StrengthBuilding, day(28), day(49))),
            timeline(started.copy(phase2Start = day(28)), day(40), next = day(50)),
        )
    }
}
