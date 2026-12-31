package io.github.izzanaved.forme.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.izzanaved.forme.data.TrainingRepository
import io.github.izzanaved.forme.domain.ExerciseState
import io.github.izzanaved.forme.domain.Programme
import io.github.izzanaved.forme.domain.Session
import io.github.izzanaved.forme.domain.currentProgramme
import io.github.izzanaved.forme.domain.scheduledProgramme
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Everything the screens show. Totals and marks are always worked out from it, never stored. */
data class Training(
    val today: LocalDate,
    val programmes: List<Programme>,
    val sessions: List<Session>,
    val trackWeight: Boolean,
) {
    val currentProgramme = currentProgramme(programmes, today)
    val scheduledProgramme = scheduledProgramme(programmes, today)

    fun session(date: LocalDate, workoutId: String) = sessions.find { it.date == date && it.workoutId == workoutId }
}

sealed interface Loaded {
    data object Waiting : Loaded
    data object Failed : Loaded
    data class Ready(val training: Training) : Loaded
}

/** [writes] outlives the screens, so leaving the app right after a tap doesn't lose it. */
@OptIn(ExperimentalCoroutinesApi::class)
class TrainingModel(
    private val repository: TrainingRepository,
    private val writes: CoroutineScope,
    private val clock: () -> LocalDate,
) : ViewModel() {
    private val today = MutableStateFlow(clock())
    private val attempt = MutableStateFlow(0)

    val loaded: StateFlow<Loaded> = attempt.flatMapLatest {
        combine(today, repository.programmes, repository.sessions, repository.trackWeight, ::Training)
            .map<Training, Loaded>(Loaded::Ready)
            .catch { error ->
                Log.e(TAG, "Reading failed", error)
                emit(Loaded.Failed)
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Loaded.Waiting)

    private val failures = Channel<Unit>(Channel.CONFLATED)

    /** Emits when a change could not be saved. The database is then as it was before. */
    val failedSaves: Flow<Unit> = failures.receiveAsFlow()

    fun loadAgain() = attempt.update { it + 1 }

    fun refreshToday() {
        today.value = clock()
    }

    /** Returns false, after telling the user, when nothing was saved. */
    private suspend fun save(change: suspend TrainingRepository.() -> Unit): Boolean = writes.async {
        try {
            repository.change()
            true
        } catch (stopped: CancellationException) {
            throw stopped
        } catch (error: Exception) {
            Log.e(TAG, "Saving failed", error)
            failures.trySend(Unit)
            false
        }
    }.await()

    private fun write(change: suspend TrainingRepository.() -> Unit) {
        writes.launch { save(change) }
    }

    fun open(date: LocalDate, workoutId: String) = write { open(date, workoutId) }
    fun markComplete(date: LocalDate, workoutId: String) = write { markComplete(date, workoutId) }
    fun undoFinish(session: Session) = write { undoFinish(session.id) }
    fun setState(session: Session, exerciseId: String, state: ExerciseState) = write { setState(session.id, exerciseId, state) }
    fun setWeight(session: Session, exerciseId: String, weightKg: Double?) = write { setWeight(session.id, exerciseId, weightKg) }
    fun setTrackWeight(on: Boolean) = write { setTrackWeight(on) }

    // These return once saved, so a screen moves on only when that is true.
    suspend fun finish(session: Session) = save { finish(session.id) }
    suspend fun discard(session: Session) = save { discard(session.id) }
    suspend fun log(session: Session, exerciseId: String, state: ExerciseState) = save { setState(session.id, exerciseId, state) }
    suspend fun complete(session: Session, exerciseId: String, weightKg: Double?) = save { complete(session.id, exerciseId, weightKg) }

    /** The dialogs check dates before they allow saving, so a refusal here is rare, but it is never silent. */
    fun startProgramme(start: LocalDate) = write { startProgramme(start)?.let { error("Refused: $it") } }
    fun edit(programme: Programme) = write { edit(programme)?.let { error("Refused: $it") } }
    fun cancelScheduled(programme: Programme) = write { cancelScheduled(programme.id) }

    private companion object {
        const val TAG = "Forme"
    }
}
