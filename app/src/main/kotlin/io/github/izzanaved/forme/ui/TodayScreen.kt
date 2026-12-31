package io.github.izzanaved.forme.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.izzanaved.forme.domain.Catalogue
import io.github.izzanaved.forme.domain.DayMark
import io.github.izzanaved.forme.domain.Programme
import io.github.izzanaved.forme.domain.ProgrammeState
import io.github.izzanaved.forme.domain.Session
import io.github.izzanaved.forme.domain.SessionStatus
import io.github.izzanaved.forme.domain.WeekLine
import io.github.izzanaved.forme.domain.Workout
import io.github.izzanaved.forme.domain.dateProblem
import io.github.izzanaved.forme.domain.dayMark
import io.github.izzanaved.forme.domain.nextWorkout
import io.github.izzanaved.forme.domain.positionOn
import io.github.izzanaved.forme.domain.suggestsPhase2
import io.github.izzanaved.forme.domain.weekLines
import io.github.izzanaved.forme.domain.weekStart
import io.github.izzanaved.forme.domain.weekSummary
import io.github.izzanaved.forme.motion.Motion
import io.github.izzanaved.forme.motion.MotionStill
import java.time.LocalDate

private enum class TodayDialog { Start, Resume, Phase2 }

@Composable
fun TodayScreen(
    training: Training,
    date: LocalDate,
    model: TrainingModel,
    onSelect: (LocalDate) -> Unit,
    onOpen: (workoutId: String, date: LocalDate) -> Unit,
    onSettings: () -> Unit,
) {
    val (today, programmes, sessions) = training
    val position = positionOn(date, programmes)
    val paused = position.state == ProgrammeState.Paused
    val pausedNow = positionOn(today, programmes).state == ProgrammeState.Paused
    val finished = sessions.filter { it.date == date && it.status != SessionStatus.InProgress }
    val next = if (paused || finished.isNotEmpty()) null else nextWorkout(date, sessions)
    var dialog by rememberSaveable { mutableStateOf<TodayDialog?>(null) }
    var marking by rememberSaveable { mutableStateOf<String?>(null) }
    fun start(workout: Workout) {
        model.open(date, workout.id)
        onOpen(workout.id, date)
    }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Header(if (date == today) "Today" else longDate(date), phaseLine(date, programmes))
            LimitTextSize(1.3f) {
                val start = weekStart(date)
                Row(Modifier.fillMaxWidth().padding(8.dp, 4.dp, 8.dp, 0.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    RoundIcon(Icons.Back, "Previous week") { onSelect(date.minusWeeks(1)) }
                    Text("${dayAndMonth(start)} – ${dayAndMonth(start.plusDays(6))}", color = Palette.Mute, style = MaterialTheme.typography.titleSmall)
                    // Nothing can be logged in a later week, so there is no reason to go there.
                    val more = start < weekStart(today)
                    RoundIcon(Icons.Next, "Next week", enabled = more) { onSelect(date.plusWeeks(1)) }
                }
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                    for (day in 0L..6L) {
                        val cell = weekStart(date).plusDays(day)
                        DateCell(cell, dayMark(cell, sessions, programmes), cell == today, cell == date, Modifier.weight(1f)) { onSelect(cell) }
                    }
                }
            }
            val otherWeek = weekStart(date) != weekStart(today)
            if (otherWeek) LinkButton("Back to today") { onSelect(today) }
            Column(Modifier.padding(20.dp, 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (programmes.isEmpty()) {
                    Card(Palette.Peach) {
                        Text("Set the day your programme starts to see your phases and weeks. You can also just start a workout.")
                        LinkButton("Set a start date") { dialog = TodayDialog.Start }
                    }
                }
                if (date == today && suggestsPhase2(today, programmes)) {
                    Card(Palette.Peach) {
                        Text("Ready for strength building?", style = MaterialTheme.typography.titleLarge)
                        Text("You’ve had four weeks of foundation. Move on when it feels right, there’s no rush.")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                            LinkButton("Choose a date") { dialog = TodayDialog.Phase2 }
                            LinkButton("Not now") { position.programme?.let { model.edit(it.copy(suggestionDismissed = true)) } }
                        }
                    }
                }
                if (paused) PauseCard(position.programme, onSettings)
                finished.forEach { FinishedCard(it) { onOpen(it.workoutId, date) } }
                next?.let { workout ->
                    NextCard(workout, date <= today, training.session(date, workout.id) != null, { onOpen(workout.id, date) }) { marking = workout.id }
                }
            }
            Column(Modifier.padding(horizontal = 20.dp)) {
                val week = weekSummary(date, sessions, programmes)
                FlowRow(
                    Modifier.fillMaxWidth().padding(4.dp, 4.dp, 4.dp, 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    SectionTitle(if (paused) "Feel like moving?" else "This week")
                    val count = if (week.target != null) "${week.completed} of ${week.target} workouts" else if (week.completed == 1) "1 workout" else "${week.completed} workouts"
                    Text(count, color = Palette.Mute)
                }
                if (paused) Text("Workouts still count, and the pause stays on.", Modifier.padding(4.dp, 0.dp, 4.dp, 8.dp), color = Palette.Mute)
                val shown = (finished.map { it.workoutId } + listOfNotNull(next?.id)).toSet()
                weekLines(date, sessions, shown).forEach { WeekRow(it, paused) { of -> onOpen(it.workout.id, of ?: date) } }
            }
        }
        val bottom: Pair<String, () -> Unit>? = when {
            paused && pausedNow && date == today -> "Resume programme" to { dialog = TodayDialog.Resume }
            next != null && date <= today -> {
                val verb = if (training.session(date, next.id) == null) "Start" else "Continue"
                "$verb Day ${next.day}" to { start(next) }
            }
            date != today && weekStart(date) == weekStart(today) -> "Back to today" to { onSelect(today) }
            else -> null
        }
        bottom?.let { (text, action) -> PrimaryButton(text, Modifier.padding(20.dp, 10.dp, 20.dp, 12.dp), onClick = action) }
    }

    marking?.let { id ->
        MarkDoneDialog(Catalogue.workout(id), date, { marking = null }) { model.markComplete(date, id) }
    }
    when (dialog) {
        TodayDialog.Start -> StartDialog(training, { dialog = null }, model::startProgramme)
        TodayDialog.Resume -> ResumeDialog(training, { dialog = null }, model::edit)
        TodayDialog.Phase2 -> Phase2Dialog(training, today, { dialog = null }, model::edit)
        null -> Unit
    }
}

@Composable
fun MarkDoneDialog(workout: Workout, date: LocalDate, onDismiss: () -> Unit, onConfirm: () -> Unit) = ConfirmDialog(
    title = "Mark Day ${workout.day} as done?",
    text = "${workout.name} will count as completed on ${longDate(date)}. Exercises you haven’t ticked stay unticked.",
    confirm = "Yes, mark it done",
    onDismiss = onDismiss,
    onConfirm = onConfirm,
)

@Composable
private fun NextCard(workout: Workout, canLog: Boolean, started: Boolean, onOpen: () -> Unit, onMark: () -> Unit) {
    val motion = workout.plan.firstNotNullOfOrNull { Motion.of(it.exerciseId) }
    val roomForPicture = LocalDensity.current.fontScale < 1.3f
    Card(Palette.Lavender) {
        Text(if (started) "In progress" else "Next workout", color = Palette.Mute, style = MaterialTheme.typography.titleSmall)
        Text(workout.name, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Day ${workout.day}")
                Text("7 exercises", color = Palette.Mute)
                Text("45–60 min", color = Palette.Mute)
                if (canLog) LinkButton("Mark as done", onClick = onMark) else LinkButton("See exercises", onClick = onOpen)
            }
            if (motion != null && roomForPicture) MotionStill(motion, 0.55f, Modifier.width(190.dp).height(124.dp))
        }
        if (!canLog) Text("You can start or log this workout when the day comes.", color = Palette.Mute, style = MaterialTheme.typography.bodySmall)
    }
}

/** The status in words, for cards and the checklist. */
val Session.statusText: String
    get() = when {
        status == SessionStatus.InProgress -> "In progress"
        status == SessionStatus.Partial -> "Partly done"
        selfReported -> "Completed, marked by you"
        else -> "Completed"
    }

@Composable
private fun FinishedCard(session: Session, onEdit: () -> Unit) {
    Card(Palette.Mint) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            StateIcon(if (session.status == SessionStatus.Complete) DayMark.Completed else DayMark.Partial)
            Text(session.statusText, style = MaterialTheme.typography.titleSmall)
        }
        Text(Catalogue.workout(session.workoutId).name, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
        if (session.selfReported) Text("Planned for that day. You didn’t tick every exercise.", style = MaterialTheme.typography.bodySmall)
        session.entries.drop(1).dropLast(1).forEach { entry ->
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(Catalogue.exercise(entry.planned.exerciseId).name, Modifier.weight(1f))
                Text(entryText(entry, session.selfReported))
            }
        }
        LinkButton("Edit this workout", onClick = onEdit)
    }
}

@Composable
private fun PauseCard(programme: Programme?, onChange: () -> Unit) {
    Card(Palette.Mint) {
        Text("You’re on a planned pause", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
        val pause = programme?.pause
        if (pause?.resumed == null) {
            Text("It stays on until you resume. Your first seven days back are lighter.")
            pause?.let { Text("Planned until ${longDate(it.plannedEnd)}.") }
        }
        LinkButton("Change pause dates", onClick = onChange)
    }
}

/** Opens the session it describes, or the workout on the selected date when there is none. */
@Composable
private fun WeekRow(line: WeekLine, paused: Boolean, onOpen: (LocalDate?) -> Unit) {
    val (workout, session) = line
    val note = when {
        session != null -> ", " + longDate(session.date).substringBefore(' ')
        paused -> ", two sets each"
        else -> ""
    }
    LinkRow(
        title = workout.name,
        sub = "Day ${workout.day}$note",
        trailing = when (session?.status) {
            SessionStatus.Complete -> "Done"
            SessionStatus.Partial -> "Partly done"
            SessionStatus.InProgress -> "In progress"
            null -> null
        },
        done = session?.status == SessionStatus.Complete,
    ) { onOpen(session?.date) }
}

@Composable
fun StartDialog(training: Training, onDismiss: () -> Unit, onSave: (LocalDate) -> Unit) {
    val again = training.programmes.isNotEmpty()
    DatesDialog(
        title = if (again) "Start a new programme" else "Set a start date",
        text = if (again) "Foundation starts again on this date. Your earlier programme, its pause and every workout stay as they are." else "You can change this later in Settings.",
        fields = listOf(DateField("Starts on", training.today)),
        today = training.today,
        problem = { (start) -> start?.let { dateProblem(Programme(0, it), training.programmes, training.today)?.message } },
        onDismiss = onDismiss,
    ) { (start) -> start?.let(onSave) }
}

/** Checks dates exactly as the database will. */
fun Training.problemWith(programme: Programme): String? = dateProblem(programme, programmes, today)?.message

@Composable
fun Phase2Dialog(training: Training, suggested: LocalDate?, onDismiss: () -> Unit, onSave: (Programme) -> Unit) {
    val programme = training.currentProgramme ?: return
    DatesDialog(
        title = "Strength building",
        text = "Full sets start on this date and run for 28 days, not counting a pause. Without a date, foundation continues.",
        fields = listOf(DateField("Strength building from", suggested, optional = true)),
        today = training.today,
        problem = { (date) -> training.problemWith(programme.copy(phase2Start = date)) },
        onDismiss = onDismiss,
    ) { (date) -> onSave(programme.copy(phase2Start = date)) }
}

/** Suggests today as the phase 2 date too, unless phase 2 had already begun before the pause. */
@Composable
fun ResumeDialog(training: Training, onDismiss: () -> Unit, onSave: (Programme) -> Unit) {
    val programme = training.currentProgramme ?: return
    val pause = programme.pause ?: return
    val phase2 = programme.phase2Start
    fun edited(dates: List<LocalDate?>) = programme.copy(pause = pause.copy(resumed = dates[0]), phase2Start = dates[1])
    DatesDialog(
        title = "Resume programme",
        text = "Your first seven days back are lighter: two sets each, at a comfortable weight.",
        fields = listOf(
            DateField("Back from", training.today),
            DateField("Strength building from", phase2?.takeIf { it < pause.start || it > training.today } ?: training.today, optional = true),
        ),
        today = training.today,
        problem = { training.problemWith(edited(it)) },
        onDismiss = onDismiss,
    ) { onSave(edited(it)) }
}
