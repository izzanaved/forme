package io.github.izzanaved.forme.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.izzanaved.forme.domain.DateProblem
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun ConfirmDialog(title: String, text: String, confirm: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
        text = { Text(text, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = { PlainButton(confirm) { onDismiss(); onConfirm() } },
        dismissButton = { PlainButton("Cancel", onClick = onDismiss) },
    )
}

/** One date to choose. An [optional] one can be cleared. */
data class DateField(val label: String, val value: LocalDate?, val optional: Boolean = false)

/** Edits one or more dates. [problem] explains why they can't be saved, or returns null. */
@Composable
fun DatesDialog(
    title: String,
    text: String,
    fields: List<DateField>,
    today: LocalDate,
    problem: (List<LocalDate?>) -> String?,
    onDismiss: () -> Unit,
    onSave: (List<LocalDate?>) -> Unit,
) {
    var values by remember { mutableStateOf(fields.map { it.value }) }
    var picking by remember { mutableStateOf<Int?>(null) }
    fun set(index: Int, date: LocalDate?) {
        values = values.toMutableList().also { it[index] = date }
    }
    val wrong = problem(values)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text, style = MaterialTheme.typography.bodyMedium)
                fields.forEachIndexed { index, field ->
                    HorizontalDivider(color = Palette.Line)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(
                            Modifier.weight(1f).clickable(role = Role.Button) { picking = index }.heightIn(min = 56.dp),
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(field.label, style = MaterialTheme.typography.bodySmall)
                            Text(values[index]?.let(::shortDate) ?: "Choose a date", color = Palette.Ink, style = MaterialTheme.typography.titleMedium)
                        }
                        if (field.optional && values[index] != null) {
                            RoundIcon(Icons.Close, "Clear ${field.label.lowercase()}") { set(index, null) }
                        }
                    }
                }
                wrong?.let { Text(it, color = Palette.Ink, style = MaterialTheme.typography.titleSmall) }
            }
        },
        confirmButton = {
            if (wrong == null) PlainButton("Save") { onDismiss(); onSave(values) }
        },
        dismissButton = { PlainButton("Cancel", onClick = onDismiss) },
    )
    picking?.let { index ->
        PickDate(values[index] ?: today, onDismiss = { picking = null }) { set(index, it); picking = null }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PickDate(initial: LocalDate, onDismiss: () -> Unit, onPick: (LocalDate) -> Unit) {
    // The picker works in UTC milliseconds, so convert with UTC in both directions.
    val state = rememberDatePickerState(initial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            PlainButton("Use this date") {
                state.selectedDateMillis?.let { onPick(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()) }
            }
        },
        dismissButton = { PlainButton("Back", onClick = onDismiss) },
    ) { DatePicker(state, Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) }
}

val DateProblem.message: String
    get() = when (this) {
        DateProblem.StartNotAfterPreviousProgramme -> "Choose a date after your previous programme started."
        DateProblem.PauseBeforeStart -> "The pause can’t start before the programme."
        DateProblem.PauseEndsBeforeItStarts -> "The pause ends before it starts."
        DateProblem.ResumedBeforePause -> "Resume at least one day after the pause starts. To skip the pause, clear its dates in Settings."
        DateProblem.ResumedInFuture -> "You can’t resume on a future date. Come back on the day."
        DateProblem.StartNotBeforeNextProgramme -> "Choose a date before your next programme starts."
        DateProblem.Phase2BeforeStart -> "Strength building can’t start before the programme."
    }
