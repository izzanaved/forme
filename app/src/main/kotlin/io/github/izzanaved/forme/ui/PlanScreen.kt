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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.izzanaved.forme.domain.Catalogue
import io.github.izzanaved.forme.domain.DayMark
import io.github.izzanaved.forme.domain.ProgrammeState
import io.github.izzanaved.forme.domain.Section
import io.github.izzanaved.forme.domain.Span
import io.github.izzanaved.forme.domain.positionOn
import io.github.izzanaved.forme.domain.timeline
import java.time.LocalDate

@Composable
fun PlanScreen(training: Training, onOpen: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header("Plan", "Three workouts a week, on any days")
        Column(Modifier.padding(20.dp, 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionTitle("Your workouts")
            Catalogue.workouts.zip(listOf(Palette.Peach, Palette.Mint, Palette.Lavender)).forEach { (workout, colour) ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(colour)
                        .clickable(role = Role.Button) { onOpen(workout.id) }.heightIn(min = 76.dp).padding(16.dp, 10.dp),
                    Arrangement.spacedBy(14.dp),
                    Alignment.CenterVertically,
                ) {
                    Text("${workout.day}", Modifier.widthIn(min = 24.dp).clearAndSetSemantics { }, style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold))
                    Column(Modifier.weight(1f)) {
                        Text(workout.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        val cardio = workout.plan.first { it.section == Section.Cardio }
                        Text("5 strength, 1 core, ${Catalogue.exercise(cardio.exerciseId).name.lowercase()}", style = MaterialTheme.typography.bodySmall)
                    }
                    Icon(Icons.Next, null, Modifier.size(20.dp))
                }
            }
            SectionTitle("Your programme", Modifier.padding(top = 10.dp))
            val programme = training.currentProgramme
            val next = training.scheduledProgramme?.start
            val spans = remember(programme, next, training.today) {
                programme?.let { timeline(it, training.today, next) }
                    ?: listOf(ProgrammeState.Foundation, ProgrammeState.StrengthBuilding, ProgrammeState.ProgressiveOverload).map { Span(it, null, null) }
            }
            spans.forEach { Phase(it, training) }
            next?.let { Text("Your next programme starts ${longDate(it)}.") }
            if (positionOn(training.today, training.programmes).state == ProgrammeState.Finished) {
                Text("All three phases are done. Every workout stays here for as long as you like.", color = Palette.Mute)
            }
        }
    }
}

private fun dates(span: Span): String? {
    val start = span.start ?: return if (span.state == ProgrammeState.Foundation) null else "Starts when you’re ready"
    return span.end?.let { "${shortDate(start)} – ${shortDate(it)}" } ?: "From ${shortDate(start)}"
}

private fun about(state: ProgrammeState) = when (state) {
    ProgrammeState.Foundation -> "Two sets each, comfortable weights"
    ProgrammeState.Paused -> "Never counted as missed. The first seven days back are lighter"
    ProgrammeState.StrengthBuilding -> "Full sets, as they feel right"
    ProgrammeState.ProgressiveOverload -> "Same exercises. Add weight only when every rep is comfortable, with 2–3 still in you"
    else -> ""
}

private operator fun Span.contains(date: LocalDate) = start != null && date >= start && (end == null || date <= end)

@Composable
private fun Phase(span: Span, training: Training) {
    val now = training.today in span
    val past = span.end != null && span.end < training.today
    val state = when {
        now && span.state != ProgrammeState.Paused -> phaseLine(training.today, training.programmes).substringAfter(", ").replaceFirstChar(Char::uppercase)
        now -> "Now"
        past -> "Finished"
        else -> null
    }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(if (now) Palette.Lavender else Palette.Background)
            .padding(14.dp, if (now) 12.dp else 7.dp).semantics(mergeDescendants = true) { },
        Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.padding(top = 3.dp)) {
            when {
                span.state == ProgrammeState.Paused -> StateIcon(DayMark.Paused)
                past -> StateIcon(DayMark.Completed)
                else -> Box(Modifier.size(18.dp).border(if (now) 6.dp else 2.dp, Palette.Deep, CircleShape))
            }
        }
        Column(Modifier.weight(1f)) {
            FlowRow(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text(span.state.title, fontWeight = FontWeight.Bold)
                state?.let { Text(it, color = if (now) Palette.Ink else Palette.Mute, style = MaterialTheme.typography.titleSmall) }
            }
            dates(span)?.let { Text(it, color = Palette.Mute, style = MaterialTheme.typography.bodySmall) }
            if (!past) Text(about(span.state), style = MaterialTheme.typography.bodySmall)
        }
    }
}
