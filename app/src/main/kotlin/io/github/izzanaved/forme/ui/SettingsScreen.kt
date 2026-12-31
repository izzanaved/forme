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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.izzanaved.forme.domain.Pause
import java.time.LocalDate

private enum class SettingsDialog { New, Scheduled, Start, Pause, Resumed, Phase2 }

@Composable
fun SettingsScreen(training: Training, model: TrainingModel) {
    var dialog by rememberSaveable { mutableStateOf<SettingsDialog?>(null) }
    val programme = training.currentProgramme
    val scheduled = training.scheduledProgramme
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header("Settings", "Changes save straight away")
        Column(Modifier.padding(20.dp, 16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Palette.Lavender).padding(10.dp, 14.dp, 10.dp, 10.dp).selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SectionTitle("What to record", Modifier.padding(8.dp, 0.dp, 8.dp, 4.dp))
                Choice("Completion only", "One tap per exercise", !training.trackWeight) { model.setTrackWeight(false) }
                Choice("Completion and weight", "Adding a weight is always optional", training.trackWeight) { model.setTrackWeight(true) }
            }
            Column {
                SectionTitle("Your programme", Modifier.padding(bottom = 6.dp))
                if (programme == null) {
                    DateRow("Starts", "Set a start date") { dialog = SettingsDialog.New }
                } else {
                    val pause = programme.pause
                    DateRow("Started", shortDate(programme.start)) { dialog = SettingsDialog.Start }
                    DateRow("Pause", pause?.let { "${shortDate(it.start)} – ${shortDate(it.plannedEnd)}" } ?: "None") { dialog = SettingsDialog.Pause }
                    if (pause != null) DateRow("Resumed", pause.resumed?.let(::shortDate) ?: "Not yet") { dialog = SettingsDialog.Resumed }
                    DateRow("Strength building from", programme.phase2Start?.let(::shortDate) ?: "Not yet") { dialog = SettingsDialog.Phase2 }
                }
                HorizontalDivider(color = Palette.Line)
                if (programme != null) {
                    Text(
                        "Changing a date moves the weeks ahead. Workouts you’ve logged keep the sets and reps you had.",
                        Modifier.padding(top = 10.dp),
                        color = Palette.Mute,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    if (scheduled == null) {
                        LinkButton("Start a new programme") { dialog = SettingsDialog.New }
                    } else {
                        DateRow("Next programme", shortDate(scheduled.start)) { dialog = SettingsDialog.Scheduled }
                    }
                }
            }
            Card(Palette.Peach) {
                SectionTitle("Your data stays on this phone")
                Text("Removing Forme or changing phones erases it.")
            }
        }
    }

    val close = { dialog = null }
    when (dialog) {
        null -> Unit
        SettingsDialog.New -> StartDialog(training, close, model::startProgramme)
        SettingsDialog.Scheduled -> scheduled?.let {
            DatesDialog(
                "Next programme", "Your current programme goes on until this date. Clear the date to cancel the next one.",
                listOf(DateField("Starts on", it.start, optional = true)), training.today,
                { (start) -> start?.let { date -> training.problemWith(it.copy(start = date)) } }, close,
            ) { (start) -> if (start == null) model.cancelScheduled(it) else model.edit(it.copy(start = start)) }
        }
        SettingsDialog.Phase2 -> Phase2Dialog(training, programme?.phase2Start, close, model::edit)
        SettingsDialog.Start -> programme?.let {
            DatesDialog(
                "Start date", "To begin again from foundation, start a new programme instead.",
                listOf(DateField("Started on", it.start)), training.today,
                { (start) -> start?.let { date -> training.problemWith(it.copy(start = date)) } }, close,
            ) { (start) -> start?.let { date -> model.edit(it.copy(start = date)) } }
        }
        SettingsDialog.Pause -> programme?.let {
            fun edited(from: LocalDate?, until: LocalDate?) =
                it.copy(pause = if (from == null || until == null) null else Pause(from, until, it.pause?.resumed))
            DatesDialog(
                "Pause", "Choose both dates, or clear both for no pause. The pause stays on until you resume.",
                listOf(DateField("Pause from", it.pause?.start, optional = true), DateField("Planned until", it.pause?.plannedEnd, optional = true)),
                training.today,
                { (from, until) -> if ((from == null) != (until == null)) "Choose the other date too." else training.problemWith(edited(from, until)) },
                close,
            ) { (from, until) -> model.edit(edited(from, until)) }
        }
        SettingsDialog.Resumed -> {
            val pause = programme?.pause
            if (pause != null) {
                DatesDialog(
                    "Resumed", "The seven days from this date are lighter. Clear it to go back to the pause.",
                    listOf(DateField("Back from", pause.resumed, optional = true)), training.today,
                    { (date) -> training.problemWith(programme.copy(pause = pause.copy(resumed = date))) }, close,
                ) { (date) -> model.edit(programme.copy(pause = pause.copy(resumed = date))) }
            }
        }
    }
}

@Composable
private fun Choice(title: String, sub: String, chosen: Boolean, onChoose: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape).background(if (chosen) Color.White else Color.Transparent)
            .border(2.dp, if (chosen) Palette.Deep else Color.Transparent, shape)
            .selectable(chosen, role = Role.RadioButton, onClick = onChoose).heightIn(min = 64.dp).padding(14.dp, 8.dp),
        Arrangement.spacedBy(14.dp),
        Alignment.CenterVertically,
    ) {
        Box(Modifier.size(22.dp).background(Color.White, CircleShape).border(if (chosen) 7.dp else 2.dp, Palette.Deep, CircleShape))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(sub, color = Palette.Mute, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun DateRow(name: String, value: String, onClick: () -> Unit) {
    HorizontalDivider(color = Palette.Line)
    FlowRow(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).heightIn(min = 50.dp).padding(vertical = 12.dp),
        Arrangement.SpaceBetween,
    ) {
        Text(name)
        Text(value, style = MaterialTheme.typography.labelLarge)
    }
}
