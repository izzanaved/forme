package io.github.izzanaved.forme.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.izzanaved.forme.data.TrainingRepository
import io.github.izzanaved.forme.domain.ExerciseState
import io.github.izzanaved.forme.domain.Programme
import io.github.izzanaved.forme.domain.Session
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Everything the screens show. Totals and marks are always worked out from it, never stored. */
data class Training(
    val today: LocalDate,
    val programmes: List<Programme>,
    val sessions: List<Session>,
    val trackWeight: Boolean,
) {
    fun session(date: LocalDate, workoutId: String) = sessions.find { it.date == date && it.workoutId == workoutId }
}

/** [writes] outlives the screens, so leaving the app right after a tap doesn't lose it. */
class TrainingModel(
    private val repository: TrainingRepository,
    private val writes: CoroutineScope,
    private val clock: () -> LocalDate,
) : ViewModel() {
    private val today = MutableStateFlow(clock())

    /** Null until the database has been read. */
    val training: StateFlow<Training?> =
        combine(today, repository.programmes, repository.sessions, repository.trackWeight, ::Training)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Called whenever the app comes back to the front, in case midnight has passed. */
    fun refreshToday() {
        today.value = clock()
    }

    private fun write(change: suspend TrainingRepository.() -> Unit) {
        writes.launch { repository.change() }
    }

    fun open(date: LocalDate, workoutId: String) = write { open(date, workoutId) }
    fun markComplete(date: LocalDate, workoutId: String) = write { markComplete(date, workoutId) }
    fun undoFinish(session: Session) = write { undoFinish(session.id) }
    fun finish(session: Session) = write { finish(session.id) }
    fun setState(session: Session, exerciseId: String, state: ExerciseState) = write { setState(session.id, exerciseId, state) }
    fun setWeight(session: Session, exerciseId: String, weightKg: Double?) = write { setWeight(session.id, exerciseId, weightKg) }
    fun setTrackWeight(on: Boolean) = write { setTrackWeight(on) }

    /** The dialogs check dates before they allow saving, and the repository checks them again. */
    fun startProgramme(start: LocalDate) = write { startProgramme(start) }
    fun edit(programme: Programme) = write { edit(programme) }
}
