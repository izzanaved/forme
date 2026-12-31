package io.github.izzanaved.forme.ui

import androidx.activity.compose.BackHandler
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import io.github.izzanaved.forme.domain.Catalogue
import io.github.izzanaved.forme.domain.Entry
import io.github.izzanaved.forme.domain.ExerciseState
import io.github.izzanaved.forme.domain.Load
import io.github.izzanaved.forme.domain.guidance
import io.github.izzanaved.forme.domain.previousWeight
import io.github.izzanaved.forme.domain.restGuidance
import io.github.izzanaved.forme.motion.Motion
import io.github.izzanaved.forme.motion.MotionPlayer
import java.time.LocalDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** One exercise at a time. It edits the same session as the checklist, and only shows guidance when none is started. */
@Composable
fun GuidedScreen(
    training: Training,
    workoutId: String,
    date: LocalDate,
    index: Int,
    model: TrainingModel,
    reducedMotion: Boolean,
    onIndex: (Int) -> Unit,
    onClose: () -> Unit,
) {
    val session = training.session(date, workoutId)
    val entries = training.entries(workoutId, date)
    val entry = entries[index]
    val exerciseId = entry.planned.exerciseId
    val last = index == entries.lastIndex
    val load = Catalogue.exercise(exerciseId).load
    val weighs = training.trackWeight && session != null && load != Load.None
    val weight = key(workoutId, date, index) { rememberTextFieldState(entry.weightKg?.let(::weightText).orEmpty()) }
    val typed = weight.text.toString()
    val weightIsFine = !weighs || typed.isBlank() || parseKg(typed) != null

    // Saving keeps the buttons busy, and the next exercise ignores taps for a moment, so a double tap can't tick two.
    var busy by remember(index) { mutableStateOf(true) }
    LaunchedEffect(index) {
        delay(400)
        busy = false
    }
    val scope = rememberCoroutineScope()
    fun next() = if (last) onClose() else onIndex(index + 1)
    fun leave(state: ExerciseState) {
        if (busy || session == null || state == ExerciseState.Done && !weightIsFine) return
        busy = true
        scope.launch {
            val saved = if (state == ExerciseState.Done && weighs) {
                model.complete(session, exerciseId, parseKg(typed))
            } else {
                model.log(session, exerciseId, state)
            }
            if (saved) next() else busy = false
        }
    }
    /** Keeps the final weight when the user goes elsewhere without completing the exercise. */
    fun keepWeight() {
        if (weighs && weightIsFine && parseKg(typed) != entry.weightKg) model.setWeight(session, exerciseId, parseKg(typed))
    }
    fun close() {
        keepWeight()
        onClose()
    }
    BackHandler(onBack = ::close)
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { keepWeight() }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val large = LocalDensity.current.fontScale >= 1.5f
        // The demonstration stays in view unless that would leave too little room to read.
        val pinned = !large && maxHeight >= 560.dp
        val demoHeight = maxHeight * if (maxHeight > 700.dp) 0.385f else 0.27f
        Column {
            val top: @Composable () -> Unit = {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)).background(Palette.Lavender).padding(8.dp),
                ) {
                    Row(Modifier.padding(end = 12.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                        RoundIcon(Icons.Close, "Close and return to the checklist", onClick = ::close)
                        Row(Modifier.weight(1f).clearAndSetSemantics { }, Arrangement.spacedBy(4.dp)) {
                            entries.forEachIndexed { i, it ->
                                val colour = if (it.state == ExerciseState.Done) Palette.Deep else if (i == index) Color(0xFF9C8CC4) else Color(0xFFD3C9E6)
                                Box(Modifier.weight(1f).height(6.dp).background(colour, RoundedCornerShape(3.dp)))
                            }
                        }
                        Text("${index + 1} of ${entries.size}", fontWeight = FontWeight.Bold)
                    }
                    val motion = Motion.of(exerciseId)
                    if (motion != null) {
                        key(motion) { MotionPlayer(motion, reducedMotion, Modifier.fillMaxWidth().height(demoHeight)) }
                    } else {
                        Column(Modifier.fillMaxWidth().padding(16.dp, 12.dp, 16.dp, 16.dp)) {
                            Text("No animation yet", style = MaterialTheme.typography.titleLarge)
                            Text("Follow the steps below, and ask your trainer if you’re unsure.", color = Palette.Mute)
                        }
                    }
                }
            }
            val scroll = key(index) { rememberScrollState() }
            if (pinned) top()
            Column(Modifier.weight(1f).verticalScroll(scroll)) {
                if (!pinned) top()
                key(index) {
                    Details(entry, Modifier.padding(20.dp, 16.dp)) {
                        if (weighs) WeightField(weight, weightIsFine, load, previousWeight(exerciseId, date, training.sessions)?.kg)
                    }
                }
            }
            HorizontalDivider(color = Palette.Line)
            val previous: @Composable () -> Unit = {
                if (index > 0) RoundIcon(Icons.Back, "Previous exercise") { keepWeight(); onIndex(index - 1) }
            }
            val skip: @Composable () -> Unit = { if (session != null) PlainButton("Skip") { leave(ExerciseState.Skipped) } }
            val nextButton: @Composable () -> Unit = {
                when {
                    session != null -> PrimaryButton(if (last) "Complete" else "Complete & Next") { leave(ExerciseState.Done) }
                    last -> PrimaryButton("Back to workout", onClick = onClose)
                    else -> PrimaryButton("Next exercise", onClick = ::next)
                }
            }
            if (large) {
                Column(Modifier.padding(16.dp, 8.dp)) {
                    nextButton()
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) { previous(); skip() }
                }
            } else {
                Row(Modifier.padding(8.dp, 10.dp, 20.dp, 12.dp), Arrangement.spacedBy(4.dp), Alignment.CenterVertically) {
                    previous()
                    skip()
                    Box(Modifier.weight(1f).padding(start = 8.dp)) { nextButton() }
                }
            }
        }
    }
}

@Composable
private fun Details(entry: Entry, modifier: Modifier, weight: @Composable () -> Unit) {
    val exercise = Catalogue.exercise(entry.planned.exerciseId)
    val guide = guidance(exercise.id)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                exercise.name,
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
            )
            val state = when (entry.state) {
                ExerciseState.Done -> "Done"
                ExerciseState.Skipped -> "Skipped"
                ExerciseState.NotDone -> null
            }
            Text(listOfNotNull(exercise.muscles, state).joinToString(" · "), color = Palette.Mute)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val (numbers, meaning) = headline(entry.planned)
            Column(Modifier.semantics(mergeDescendants = true) { }) {
                Text(numbers, style = MaterialTheme.typography.displayLarge)
                Text(meaning, color = Palette.Mute, style = MaterialTheme.typography.bodySmall)
            }
            weight()
        }
        restGuidance(entry.planned)?.let { Text(it, style = MaterialTheme.typography.titleMedium) }
        Text("Equipment: ${guide.equipment}", color = Palette.Mute)
        guide.steps.forEachIndexed { i, step ->
            Row(Modifier.semantics(mergeDescendants = true) { }, Arrangement.spacedBy(8.dp)) {
                Text("${i + 1}.", Modifier.widthIn(min = 20.dp), style = MaterialTheme.typography.bodyLarge)
                Text(step, style = MaterialTheme.typography.bodyLarge)
            }
        }
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("Keep safe. ") }
                append(guide.safety)
                append(" Stop if you feel sharp pain or dizziness.")
            },
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

/** Starts empty unless a weight was entered for this session. The last weight is only shown. Nothing is saved while typing. */
@Composable
private fun WeightField(field: TextFieldState, isFine: Boolean, load: Load, previous: Double?) {
    val unit = if (load == Load.PerHand) "kg per hand" else "kg on the machine"
    val focus = remember { FocusRequester() }
    Column(
        Modifier.widthIn(min = 150.dp).width(IntrinsicSize.Max).clip(RoundedCornerShape(18.dp)).background(Color.White)
            // The whole box is the touch target, so the line itself can stay slim.
            .pointerInput(Unit) { detectTapGestures { focus.requestFocus() } }
            .border(2.dp, Palette.Outline, RoundedCornerShape(18.dp)).padding(14.dp, 7.dp),
    ) {
        Text("Weight today, optional", style = MaterialTheme.typography.titleSmall)
        BasicTextField(
            state = field,
            modifier = Modifier.fillMaxWidth().focusRequester(focus).semantics { contentDescription = "Weight today in $unit, optional" },
            lineLimits = TextFieldLineLimits.SingleLine,
            textStyle = MaterialTheme.typography.titleLarge.copy(color = Palette.Ink),
            cursorBrush = SolidColor(Palette.Deep),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
            decorator = { input ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        input()
                        HorizontalDivider(color = Palette.Outline)
                    }
                    Text(unit)
                }
            },
        )
        if (!isFine) {
            Text("Enter a weight up to 1000 kg", Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.titleSmall)
        }
        previous?.let { Text("Last time: ${kg(it)}", color = Palette.Mute, style = MaterialTheme.typography.bodySmall) }
    }
}
