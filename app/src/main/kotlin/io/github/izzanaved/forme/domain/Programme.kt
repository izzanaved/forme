package io.github.izzanaved.forme.domain

import io.github.izzanaved.forme.domain.ProgrammeState.Finished
import io.github.izzanaved.forme.domain.ProgrammeState.Foundation
import io.github.izzanaved.forme.domain.ProgrammeState.NotStarted
import io.github.izzanaved.forme.domain.ProgrammeState.Paused
import io.github.izzanaved.forme.domain.ProgrammeState.ProgressiveOverload
import io.github.izzanaved.forme.domain.ProgrammeState.StrengthBuilding
import java.time.LocalDate
import java.time.temporal.ChronoUnit.DAYS

/** Paused from [start] until the day before [resumed]. Without [resumed] it is still open, even past [plannedEnd]. */
data class Pause(val start: LocalDate, val plannedEnd: LocalDate, val resumed: LocalDate? = null)

data class Programme(
    val id: Long,
    val start: LocalDate,
    val phase2Start: LocalDate? = null,
    val pause: Pause? = null,
    val suggestionDismissed: Boolean = false,
)

enum class ProgrammeState { NotStarted, Foundation, Paused, StrengthBuilding, ProgressiveOverload, Finished }

/** Where a date falls. [week] counts unpaused weeks within the phase, from 1. */
data class Position(
    val state: ProgrammeState,
    val week: Int? = null,
    val lighter: Boolean = false,
    val programme: Programme? = null,
)

enum class DateProblem { StartNotAfterPreviousProgramme, PauseBeforeStart, PauseEndsBeforeItStarts, ResumedBeforePause, ResumedInFuture, Phase2BeforeStart, StartNotBeforeNextProgramme }

private const val PHASE_DAYS = 28
private const val LIGHTER_DAYS = 7L

private operator fun Pause.contains(date: LocalDate) = date >= start && (resumed == null || date < resumed)

/** Dates from [from] up to and including [date], leaving out paused ones. */
private fun Programme.unpausedDays(from: LocalDate, date: LocalDate): Int {
    val all = DAYS.between(from, date) + 1
    if (pause == null) return all.toInt()
    val pausedFrom = maxOf(from, pause.start)
    val pausedUntil = minOf(date.plusDays(1), pause.resumed ?: LocalDate.MAX)
    return (all - maxOf(0, DAYS.between(pausedFrom, pausedUntil))).toInt()
}

private fun week(day: Int) = (day - 1) / 7 + 1

fun positionOn(date: LocalDate, programmes: List<Programme>): Position {
    val programme = programmes.filter { it.start <= date }.maxByOrNull { it.start } ?: return Position(NotStarted)
    val pause = programme.pause
    if (pause != null && date in pause) return Position(Paused, programme = programme)
    val lighter = pause?.resumed != null && date >= pause.resumed && date < pause.resumed.plusDays(LIGHTER_DAYS)
    val phase2 = programme.phase2Start
    if (phase2 == null || date < phase2) {
        return Position(Foundation, week(programme.unpausedDays(programme.start, date)), lighter, programme)
    }
    val day = programme.unpausedDays(phase2, date)
    return when {
        day <= PHASE_DAYS -> Position(StrengthBuilding, week(day), lighter, programme)
        day <= 2 * PHASE_DAYS -> Position(ProgressiveOverload, week(day - PHASE_DAYS), lighter, programme)
        else -> Position(Finished, null, lighter, programme)
    }
}

/** Four unpaused weeks of foundation are over and the user has not chosen a phase 2 date. */
fun suggestsPhase2(date: LocalDate, programmes: List<Programme>): Boolean {
    val position = positionOn(date, programmes)
    val programme = position.programme ?: return false
    return position.state == Foundation && programme.phase2Start == null && !programme.suggestionDismissed &&
        programme.unpausedDays(programme.start, date) > PHASE_DAYS
}

/** What is wrong with the dates of [programme], or null. It must stay in its place among [programmes]; a new one comes last. */
fun dateProblem(programme: Programme, programmes: List<Programme>, today: LocalDate): DateProblem? {
    val stored = programmes.find { it.id == programme.id }
    val others = programmes.filter { it.id != programme.id }
    val (earlier, later) = others.partition { stored == null || it.start < stored.start }
    val pause = programme.pause
    val resumed = pause?.resumed
    return when {
        earlier.any { it.start >= programme.start } -> DateProblem.StartNotAfterPreviousProgramme
        later.any { it.start <= programme.start } -> DateProblem.StartNotBeforeNextProgramme
        programme.phase2Start != null && programme.phase2Start < programme.start -> DateProblem.Phase2BeforeStart
        pause == null -> null
        pause.start < programme.start -> DateProblem.PauseBeforeStart
        pause.plannedEnd < pause.start -> DateProblem.PauseEndsBeforeItStarts
        resumed != null && resumed <= pause.start -> DateProblem.ResumedBeforePause
        resumed != null && resumed > today -> DateProblem.ResumedInFuture
        else -> null
    }
}

/** The programme that [today] belongs to, or the first one when none has started. */
fun currentProgramme(programmes: List<Programme>, today: LocalDate): Programme? =
    programmes.filter { it.start <= today }.maxByOrNull { it.start } ?: programmes.minByOrNull { it.start }

/** A programme scheduled to follow the current one. */
fun scheduledProgramme(programmes: List<Programme>, today: LocalDate): Programme? =
    programmes.filter { it.start > today && it != currentProgramme(programmes, today) }.minByOrNull { it.start }
