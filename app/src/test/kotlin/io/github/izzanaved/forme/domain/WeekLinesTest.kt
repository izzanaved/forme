package io.github.izzanaved.forme.domain

import io.github.izzanaved.forme.domain.SessionStatus.Complete
import io.github.izzanaved.forme.domain.SessionStatus.InProgress
import io.github.izzanaved.forme.domain.SessionStatus.Partial
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

/** All dates are invented. */
class WeekLinesTest {
    private val monday = LocalDate.of(2023, 3, 13)
    private val wednesday = monday.plusDays(2)
    private fun session(id: Long, workout: String, date: LocalDate, status: SessionStatus) =
        Session(id, date, workout, null, ProgrammeState.NotStarted, false, status, false, emptyList())

    private fun lines(vararg sessions: Session, shown: Set<String> = emptySet()) =
        weekLines(wednesday, sessions.toList(), shown).map { it.workout.id to it.session?.id }

    @Test
    fun `every workout is offered once when nothing is logged`() =
        assertEquals(listOf("day-1" to null, "day-2" to null, "day-3" to null), lines())

    @Test
    fun `a completed workout shows only its own session`() =
        assertEquals(listOf("day-1" to 1L, "day-2" to null, "day-3" to null), lines(session(1, "day-1", monday, Complete)))

    @Test
    fun `an unfinished workout from another day is listed apart from a new one`() {
        for (status in listOf(InProgress, Partial)) {
            assertEquals(
                listOf("day-1" to null, "day-2" to 1L, "day-2" to null, "day-3" to null),
                lines(session(1, "day-2", monday, status)),
            )
        }
    }

    @Test
    fun `the unfinished session stays reachable when the workout is already on the card above`() =
        assertEquals(
            listOf("day-1" to 1L, "day-2" to null, "day-3" to null),
            lines(session(1, "day-1", monday, InProgress), shown = setOf("day-1")),
        )

    @Test
    fun `a session on the selected date comes with the others of that week only`() =
        assertEquals(
            listOf("day-1" to null, "day-2" to 2L, "day-3" to null),
            lines(session(1, "day-2", monday.minusDays(1), InProgress), session(2, "day-2", wednesday, InProgress)),
        )
}
