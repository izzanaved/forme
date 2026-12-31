package io.github.izzanaved.forme.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.izzanaved.forme.domain.Catalogue
import io.github.izzanaved.forme.domain.Entry
import io.github.izzanaved.forme.domain.ExerciseState
import io.github.izzanaved.forme.domain.Section
import io.github.izzanaved.forme.domain.Session
import io.github.izzanaved.forme.domain.SessionStatus
import io.github.izzanaved.forme.domain.positionOn
import io.github.izzanaved.forme.domain.prescribe
import java.time.LocalDate
import kotlinx.coroutines.launch

/** The logged entries, or the plan for [date] when the workout has not been started. */
fun Training.entries(workoutId: String, date: LocalDate): List<Entry> =
    session(date, workoutId)?.entries ?: prescribe(Catalogue.workout(workoutId), positionOn(date, programmes)).map { Entry(it) }

/** For the summary of a finished workout. */
fun entryText(entry: Entry, selfReported: Boolean): String = when (entry.state) {
    ExerciseState.Done -> entry.weightKg?.let { "${detail(entry.planned)}, ${kg(it)}" } ?: detail(entry.planned)
    ExerciseState.Skipped -> "Skipped"
    ExerciseState.NotDone -> if (selfReported) detail(entry.planned) else "Not done"
}

private val Section.title: String
    get() = when (this) {
        Section.WarmUp -> "Warm-up"
        Section.CoolDown -> "Cool-down"
        else -> name
    }

private val Section.colour: Color
    get() = when (this) {
        Section.Strength -> Palette.Lavender
        Section.Core, Section.CoolDown -> Palette.Mint
        Section.WarmUp, Section.Cardio -> Palette.Peach
    }

/** The checklist. Before a workout is started it shows the plan for that date, without boxes to tick. */
@Composable
fun WorkoutScreen(training: Training, workoutId: String, date: LocalDate, model: TrainingModel, onBack: () -> Unit, onExercise: (Int) -> Unit) {
    val workout = Catalogue.workout(workoutId)
    val session = training.session(date, workoutId)
    val entries = training.entries(workoutId, date)
    val done = entries.count { it.state == ExerciseState.Done }
    var finishing by rememberSaveable { mutableStateOf(false) }
    var marking by rememberSaveable { mutableStateOf(false) }
    var discarding by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun leaveAfter(save: suspend () -> Boolean) {
        scope.launch { if (save()) onBack() }
    }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Row(Modifier.padding(8.dp, 8.dp, 20.dp, 12.dp)) {
                RoundIcon(Icons.Back, "Back", onClick = onBack)
                Column(Modifier.padding(start = 4.dp, top = 6.dp)) {
                    Text(workout.name, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
                    Text("Day ${workout.day}" + if (session != null) ", $done of ${entries.size} done" else "", color = Palette.Mute)
                    if (date != training.today) Text(longDate(date), color = Palette.Mute)
                    if (session != null && session.status != SessionStatus.InProgress) {
                        Text(session.statusText, style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
            Column(Modifier.padding(20.dp, 0.dp, 20.dp, 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                entries.withIndex().groupBy { it.value.planned.section }.forEach { (section, items) ->
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(section.colour).padding(16.dp, 10.dp, 14.dp, 4.dp),
                    ) {
                        Text(section.title, Modifier.semantics { heading() }, color = Palette.Mute, style = MaterialTheme.typography.titleSmall)
                        items.forEach { (index, entry) ->
                            ExerciseRow(entry, session, { onExercise(index) }) { state ->
                                session?.let { model.setState(it, entry.planned.exerciseId, state) }
                            }
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = Palette.Line)
        Column(Modifier.padding(20.dp, 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            val upNext = entries.indexOfFirst { it.state == ExerciseState.NotDone }
            when {
                session == null && date > training.today -> Text("You can start or log this workout when the day comes.", color = Palette.Mute)
                session == null -> {
                    PrimaryButton("Start Day ${workout.day}") { model.open(date, workoutId) }
                    PlainButton("Mark as done") { marking = true }
                }
                session.status != SessionStatus.InProgress ->
                    PlainButton(if (session.status == SessionStatus.Complete) "Undo completion" else "Reopen workout") { model.undoFinish(session) }
                else -> {
                    if (upNext < 0 && done == 0) {
                        Text("You skipped every exercise. Tap one to do it after all, or discard this workout.", color = Palette.Mute)
                    }
                    if (upNext >= 0) {
                        PrimaryButton("Continue: ${Catalogue.exercise(entries[upNext].planned.exerciseId).name}") { onExercise(upNext) }
                        if (done > 0) PlainButton("Finish workout") { finishing = true }
                    } else if (done > 0) {
                        PrimaryButton("Finish workout") {
                            if (done == entries.size) leaveAfter { model.finish(session) } else finishing = true
                        }
                    }
                    if (done == 0) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PlainButton("Mark as done") { marking = true }
                            PlainButton("Discard workout") { discarding = true }
                        }
                    }
                }
            }
        }
    }
    if (finishing && session != null) {
        ConfirmDialog("Finish with $done of ${entries.size} done?", "It’s saved as partly done. You can still change it later.", "Finish", { finishing = false }) {
            leaveAfter { model.finish(session) }
        }
    }
    if (discarding && session != null) {
        ConfirmDialog("Discard this workout?", "Nothing in it is ticked. Skips and weights you entered are removed.", "Yes, discard it", { discarding = false }) {
            leaveAfter { model.discard(session) }
        }
    }
    if (marking) MarkDoneDialog(workout, date, { marking = false }) { model.markComplete(date, workoutId) }
}

@Composable
private fun ExerciseRow(entry: Entry, session: Session?, onOpen: () -> Unit, onState: (ExerciseState) -> Unit) {
    val exercise = Catalogue.exercise(entry.planned.exerciseId)
    val isDone = entry.state == ExerciseState.Done
    val muscles = exercise.muscles.takeIf { entry.planned.section == Section.Strength }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(
            Modifier.weight(1f).clickable(role = Role.Button, onClick = onOpen).heightIn(min = 54.dp).padding(vertical = 5.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(exercise.name, style = MaterialTheme.typography.titleMedium)
            Text(
                listOfNotNull(
                    muscles,
                    detail(entry.planned),
                    entry.weightKg?.takeIf { isDone }?.let(::kg),
                    "Skipped".takeIf { entry.state == ExerciseState.Skipped },
                ).joinToString(" · "),
                color = Palette.Mute,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        if (session == null) {
            Icon(Icons.Next, null, Modifier.size(20.dp), tint = Palette.Mute)
        } else {
            Box(
                Modifier.size(48.dp)
                    .toggleable(isDone, role = Role.Checkbox) { onState(if (it) ExerciseState.Done else ExerciseState.NotDone) }
                    .semantics { contentDescription = "${exercise.name} done" },
                contentAlignment = Alignment.Center,
            ) {
                val box = Modifier.size(28.dp).clip(RoundedCornerShape(10.dp))
                if (isDone) {
                    Box(box.background(Palette.Deep), contentAlignment = Alignment.Center) {
                        Icon(Icons.Check, null, Modifier.size(18.dp), tint = Color.White)
                    }
                } else {
                    Box(box.background(Color.White).border(2.dp, Palette.Outline, RoundedCornerShape(10.dp)))
                }
            }
        }
    }
}
