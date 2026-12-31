package io.github.izzanaved.forme.data

import androidx.room3.withWriteTransaction
import io.github.izzanaved.forme.domain.Catalogue
import io.github.izzanaved.forme.domain.DateProblem
import io.github.izzanaved.forme.domain.Entry
import io.github.izzanaved.forme.domain.ExerciseState
import io.github.izzanaved.forme.domain.Load
import io.github.izzanaved.forme.domain.Pause
import io.github.izzanaved.forme.domain.Planned
import io.github.izzanaved.forme.domain.Programme
import io.github.izzanaved.forme.domain.Session
import io.github.izzanaved.forme.domain.SessionStatus
import io.github.izzanaved.forme.domain.dateProblem
import io.github.izzanaved.forme.domain.finishedStatus
import io.github.izzanaved.forme.domain.positionOn
import io.github.izzanaved.forme.domain.prescribe
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val MAX_WEIGHT_KG = 1000.0

/** The only way to read or change logs. Every change is one transaction, so a crash leaves the old or the new state. */
class TrainingRepository(private val db: FormeDatabase, private val today: () -> LocalDate) {
    private val dao = db.dao()

    val programmes: Flow<List<Programme>> = dao.programmes().map { rows -> rows.map(ProgrammeRow::toProgramme) }
    val sessions: Flow<List<Session>> = dao.sessions().map { rows -> rows.map(SessionWithExercises::toSession) }
    val trackWeight: Flow<Boolean> = dao.trackWeight().map { it ?: false }

    suspend fun setTrackWeight(on: Boolean) = dao.save(SettingsRow(id = 1, trackWeight = on))

    /** Adds a programme and keeps the earlier ones. Returns what is wrong, or null when saved. */
    suspend fun startProgramme(start: LocalDate): DateProblem? = db.withWriteTransaction {
        val programme = Programme(id = 0, start = start)
        dateProblem(programme, storedProgrammes(), today()) ?: null.also { dao.insert(programme.toRow()) }
    }

    /** Saves changed dates of the current programme. Returns what is wrong, or null when saved. */
    suspend fun edit(programme: Programme): DateProblem? = db.withWriteTransaction {
        val stored = storedProgrammes()
        require(programme.id == stored.lastOrNull()?.id) { "Only the current programme can be edited" }
        dateProblem(programme, stored.dropLast(1), today()) ?: null.also { dao.update(programme.toRow()) }
    }

    /** Opens the session for [date]. If there is none, creates it with the plan for that date, which then never changes. */
    suspend fun open(date: LocalDate, workoutId: String): Long = db.withWriteTransaction { openOrCreate(date, workoutId) }

    /** Marks a workout complete without exercise logs. Real logs stay as they are. */
    suspend fun markComplete(date: LocalDate, workoutId: String): Long = db.withWriteTransaction {
        openOrCreate(date, workoutId).also { id ->
            val session = stored(id)
            if (session.status != SessionStatus.Complete) {
                dao.setStatus(id, SessionStatus.Complete, selfReported = finishedStatus(session.entries) != SessionStatus.Complete)
            }
        }
    }

    /** Reopens a finished session. One that was only marked complete, with nothing logged, is removed. */
    suspend fun undoFinish(sessionId: Long) = db.withWriteTransaction {
        val session = stored(sessionId)
        val nothingLogged = session.entries.all { it.state == ExerciseState.NotDone && it.weightKg == null }
        if (session.selfReported && nothingLogged) {
            dao.deleteSession(sessionId)
        } else {
            dao.setStatus(sessionId, SessionStatus.InProgress, selfReported = false)
        }
    }

    suspend fun setState(sessionId: Long, exerciseId: String, state: ExerciseState) = db.withWriteTransaction {
        require(dao.setState(sessionId, exerciseId, state) == 1) { "$exerciseId is not in session $sessionId" }
        val session = stored(sessionId)
        val status = finishedStatus(session.entries)
        when {
            session.status == SessionStatus.InProgress -> Unit
            session.selfReported && status != SessionStatus.Complete -> Unit
            else -> dao.setStatus(sessionId, status, selfReported = false)
        }
    }

    /** Null clears the weight. */
    suspend fun setWeight(sessionId: Long, exerciseId: String, weightKg: Double?) {
        require(weightKg == null || weightKg > 0 && weightKg <= MAX_WEIGHT_KG) { "Not a possible weight: $weightKg" }
        require(Catalogue.exercise(exerciseId).load != Load.None) { "$exerciseId has no weight" }
        require(dao.setWeight(sessionId, exerciseId, weightKg) == 1) { "$exerciseId is not in session $sessionId" }
    }

    /** Ticks an exercise and saves its weight together, or neither. */
    suspend fun complete(sessionId: Long, exerciseId: String, weightKg: Double?) {
        setWeight(sessionId, exerciseId, weightKg)
        setState(sessionId, exerciseId, ExerciseState.Done)
    }

    /** Removes an unfinished session in which nothing was done. */
    suspend fun discard(sessionId: Long): Unit = TODO()

    /** Removes a programme that has not started yet. */
    suspend fun cancelScheduled(programmeId: Long): Unit = TODO()

    /** Does nothing when no exercise was done. */
    suspend fun finish(sessionId: Long) = db.withWriteTransaction {
        val session = stored(sessionId)
        if (session.status == SessionStatus.InProgress) {
            dao.setStatus(sessionId, finishedStatus(session.entries), selfReported = false)
        }
    }

    private suspend fun storedProgrammes() = dao.allProgrammes().map(ProgrammeRow::toProgramme)

    private suspend fun stored(id: Long): Session = requireNotNull(dao.session(id)) { "No session $id" }.toSession()

    private suspend fun openOrCreate(date: LocalDate, workoutId: String): Long {
        require(date <= today()) { "$date is in the future" }
        dao.sessionId(date, workoutId)?.let { return it }
        val position = positionOn(date, storedProgrammes())
        val id = dao.insert(
            SessionRow(
                id = 0,
                date = date,
                workoutId = workoutId,
                programmeId = position.programme?.id,
                state = position.state,
                lighter = position.lighter,
                status = SessionStatus.InProgress,
                selfReported = false,
            ),
        )
        dao.insert(prescribe(Catalogue.workout(workoutId), position).mapIndexed { index, planned -> planned.toRow(id, index) })
        return id
    }
}

private fun ProgrammeRow.toProgramme() = Programme(
    id = id,
    start = start,
    phase2Start = phase2Start,
    pause = if (pauseStart != null && pausePlannedEnd != null) Pause(pauseStart, pausePlannedEnd, pauseResumed) else null,
    suggestionDismissed = suggestionDismissed,
)

private fun Programme.toRow() =
    ProgrammeRow(id, start, phase2Start, pause?.start, pause?.plannedEnd, pause?.resumed, suggestionDismissed)

private fun Planned.toRow(sessionId: Long, position: Int) =
    SessionExerciseRow(sessionId, exerciseId, position, section, sets, min, max, unit, ExerciseState.NotDone, weightKg = null)

private fun SessionWithExercises.toSession() = Session(
    id = session.id,
    date = session.date,
    workoutId = session.workoutId,
    programmeId = session.programmeId,
    state = session.state,
    lighter = session.lighter,
    status = session.status,
    selfReported = session.selfReported,
    entries = exercises.sortedBy { it.position }.map {
        Entry(Planned(it.exerciseId, it.section, it.sets, it.min, it.max, it.unit), it.state, it.weightKg)
    },
)
