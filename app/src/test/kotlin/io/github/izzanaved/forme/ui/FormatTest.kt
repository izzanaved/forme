package io.github.izzanaved.forme.ui

import io.github.izzanaved.forme.domain.Catalogue
import io.github.izzanaved.forme.domain.Pause
import io.github.izzanaved.forme.domain.Programme
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** All dates are invented. */
class FormatTest {
    private val monday = LocalDate.of(2023, 1, 2)
    private fun planned(id: String) = Catalogue.workouts.flatMap { it.plan }.first { it.exerciseId == id }

    @Test
    fun `dates are short and unambiguous`() {
        assertEquals("Monday 2 January", longDate(monday))
        assertEquals("2 Jan 2023", shortDate(monday))
    }

    @Test
    fun `the phase line says where a date falls`() {
        val programme = Programme(1, monday)
        fun line(day: Long, programme: Programme) = phaseLine(monday.plusDays(day), listOf(programme))
        assertEquals("No start date yet", phaseLine(monday, emptyList()))
        assertEquals("Programme starts Monday 2 January", line(-3, programme))
        assertEquals("Foundation, week 2", line(8, programme))
        assertEquals("Strength building, week 1 of 4", line(28, programme.copy(phase2Start = monday.plusDays(28))))
        assertEquals("Progressive overload, week 4 of 4", line(83, programme.copy(phase2Start = monday.plusDays(28))))
        assertEquals("Programme finished", line(84, programme.copy(phase2Start = monday.plusDays(28))))
        val pause = Pause(monday.plusDays(7), monday.plusDays(13), resumed = monday.plusDays(14))
        assertEquals("Programme paused", line(9, programme.copy(pause = pause)))
        assertEquals("Foundation, week 2, lighter return", line(14, programme.copy(pause = pause)))
    }

    @Test
    fun `plans read naturally`() {
        assertEquals("3 sets of 10–12", detail(planned("machine-chest-press")))
        assertEquals("2 sets of 30 sec", detail(planned("plank")))
        assertEquals("2 sets of 10 per side", detail(planned("dead-bug")))
        assertEquals("5 min", detail(planned("warm-up")))
        assertEquals("A few minutes", detail(planned("cool-down")))
        assertEquals("3 × 10–12" to "sets × reps", headline(planned("machine-chest-press")))
        assertEquals("2 × 10" to "sets × reps per side", headline(planned("pallof-press")))
        assertEquals("2 × 30" to "sets × seconds", headline(planned("plank")))
        assertEquals("15–20" to "minutes", headline(planned("elliptical")))
        assertEquals("A few" to "minutes", headline(planned("cool-down")))
    }

    @Test
    fun `weights accept a comma and refuse anything else`() {
        assertEquals("8 kg", kg(8.0))
        assertEquals("8.5 kg", kg(8.5))
        assertEquals(8.5, parseKg(" 8,5 ")!!, 0.0)
        for (bad in listOf("", "0", "-4", "1000.1", "NaN", "1e2", "8kg", ".")) assertNull(bad, parseKg(bad))
    }
}
