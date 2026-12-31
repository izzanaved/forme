package io.github.izzanaved.forme.domain

import java.time.LocalDate

/** Consecutive dates in one state. [start] is null for a phase that has no date yet, [end] for one with no known end. */
data class Span(val state: ProgrammeState, val start: LocalDate?, val end: LocalDate?)

/**
 * The whole programme as dates. An open pause is expected to last until its planned end, or at least through [today].
 * The programme ends the day before the [next] one starts.
 */
fun timeline(programme: Programme, today: LocalDate, next: LocalDate? = null): List<Span> {
    val pause = programme.pause
    val resumed = pause?.let { it.resumed ?: maxOf(it.plannedEnd, today).plusDays(1) }
    val expected = programme.copy(pause = pause?.copy(resumed = resumed))
    // Without a phase 2 date nothing changes after the pause, so there is no need to look further.
    val lastLook = if (programme.phase2Start == null && next == null) resumed ?: programme.start else null

    val spans = mutableListOf<Span>()
    var date = programme.start
    while (lastLook == null || date <= lastLook) {
        if (date == next) return spans
        val state = positionOn(date, listOf(expected)).state
        if (state == ProgrammeState.Finished) return spans
        val last = spans.lastOrNull()
        if (last?.state == state) spans[spans.lastIndex] = last.copy(end = date) else spans += Span(state, date, date)
        date = date.plusDays(1)
    }
    spans[spans.lastIndex] = spans.last().copy(end = null)
    return spans + Span(ProgrammeState.StrengthBuilding, null, null) + Span(ProgrammeState.ProgressiveOverload, null, null)
}
