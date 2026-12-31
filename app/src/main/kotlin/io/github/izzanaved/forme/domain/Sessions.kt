package io.github.izzanaved.forme.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

enum class ExerciseState { NotDone, Done, Skipped }

enum class SessionStatus { InProgress, Partial, Complete }

/** One exercise in a session: what was planned when the session was created, and what the user logged. */
data class Entry(val planned: Planned, val state: ExerciseState = ExerciseState.NotDone, val weightKg: Double? = null)

/** [state] and [lighter] are the programme's position when the session was created. */
data class Session(
    val id: Long,
    val date: LocalDate,
    val workoutId: String,
    val programmeId: Long?,
    val state: ProgrammeState,
    val lighter: Boolean,
    val status: SessionStatus,
    val selfReported: Boolean,
    val entries: List<Entry>,
)

/** The status after the user finishes a session, or edits one that is already finished. */
fun finishedStatus(entries: List<Entry>): SessionStatus = when {
    entries.all { it.state == ExerciseState.Done } -> SessionStatus.Complete
    entries.any { it.state == ExerciseState.Done } -> SessionStatus.Partial
    else -> SessionStatus.InProgress
}

private fun List<Session>.completed() = filter { it.status == SessionStatus.Complete }

fun workoutDays(sessions: List<Session>): Int = sessions.completed().distinctBy { it.date }.size

/** [target] is null in a week with a paused date, so that it never reads as missed. */
data class WeekSummary(val completed: Int, val target: Int?)

fun weekStart(date: LocalDate): LocalDate = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

private fun List<Session>.inWeekOf(date: LocalDate) = filter { weekStart(it.date) == weekStart(date) }

fun weekSummary(date: LocalDate, sessions: List<Session>, programmes: List<Programme>): WeekSummary {
    val completed = sessions.completed().inWeekOf(date).distinctBy { it.workoutId }.size
    val paused = (0L..6L).any { positionOn(weekStart(date).plusDays(it), programmes).state == ProgrammeState.Paused }
    return WeekSummary(completed, Catalogue.workouts.size.takeUnless { paused })
}

/** The first workout not completed in the week of [date], or null when all are done. An open one on [date] comes first. */
fun nextWorkout(date: LocalDate, sessions: List<Session>): Workout? {
    val open = sessions.firstOrNull { it.date == date && it.status == SessionStatus.InProgress }
    if (open != null) return Catalogue.workout(open.workoutId)
    val done = sessions.completed().inWeekOf(date).map { it.workoutId }
    return Catalogue.workouts.firstOrNull { it.id !in done }
}

enum class DayMark { Completed, Partial, Paused }

fun dayMark(date: LocalDate, sessions: List<Session>, programmes: List<Programme>): DayMark? {
    val onDate = sessions.filter { it.date == date }
    return when {
        onDate.any { it.status == SessionStatus.Complete } -> DayMark.Completed
        onDate.any { session -> session.entries.any { it.state == ExerciseState.Done } } -> DayMark.Partial
        positionOn(date, programmes).state == ProgrammeState.Paused -> DayMark.Paused
        else -> null
    }
}

data class LoggedWeight(val date: LocalDate, val kg: Double)

/** Weights really logged for exercises that were done, oldest first. */
fun weightHistory(exerciseId: String, sessions: List<Session>): List<LoggedWeight> =
    sessions.sortedBy { it.date }.flatMap { session ->
        session.entries
            .filter { it.planned.exerciseId == exerciseId && it.state == ExerciseState.Done && it.weightKg != null }
            .map { LoggedWeight(session.date, it.weightKg!!) }
    }

/** For reference only. Never save it as the weight of another day. */
fun previousWeight(exerciseId: String, before: LocalDate, sessions: List<Session>): LoggedWeight? =
    weightHistory(exerciseId, sessions).lastOrNull { it.date < before }

/** A line under "This week". Without a [session] it offers the workout on the selected date. */
data class WeekLine(val workout: Workout, val session: Session?)

/** What to list for the week of [date], leaving out the workouts already shown in full as [shown]. */
fun weekLines(date: LocalDate, sessions: List<Session>, shown: Set<String>): List<WeekLine> = Catalogue.workouts.flatMap { workout ->
    val ofWeek = sessions.inWeekOf(date).filter { it.workoutId == workout.id }
    val onDate = ofWeek.find { it.date == date }
    val completed = ofWeek.find { it.status == SessionStatus.Complete && it != onDate }
    val unfinished = ofWeek.filter { it.status != SessionStatus.Complete && it != onDate }
    val own = WeekLine(workout, onDate).takeIf { workout.id !in shown }
    if (completed != null) listOfNotNull(WeekLine(workout, completed), own.takeIf { onDate != null }) else unfinished.map { WeekLine(workout, it) } + listOfNotNull(own)
}
