package io.github.izzanaved.forme.motion

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import kotlin.math.PI
import kotlin.math.cos

/** Demonstrations the owner has approved. Anything else must stay out: see docs/EXERCISE_MEDIA.md. */
enum class Motion(val exerciseId: String, val title: String, val description: String, val phases: List<String>, internal val frame: Rect) {
    RomanianDeadlift(
        "dumbbell-romanian-deadlift",
        "Dumbbell Romanian deadlift",
        "Side view. A person stands holding dumbbells, pushes the hips back and lowers them close to the legs with a flat back, then stands up again.",
        listOf("Lower", "Stretch", "Stand", "Reset"),
        Rect(-105f, -312f, 140f, 10f),
    ),
    LegPress(
        "leg-press",
        "Leg press",
        "Side view. A person lies back on a leg press, bends the knees as the sled comes down, then presses it away without locking the knees.",
        listOf("Lower", "Hold", "Press", "Reset"),
        Rect(-172f, -196f, 264f, 84f),
    ),
    ;

    companion object {
        fun of(exerciseId: String): Motion? = entries.find { it.exerciseId == exerciseId }
    }
}

const val LOOP_SECONDS = 5f

/** Where the movement is: [progress] from 0 (start) to 1 (lowest point shown), and the index of its phase. */
data class Moment(val progress: Float, val phase: Int)

private fun ease(t: Float) = ((1 - cos(PI * t)) / 2).toFloat()

/** 2.2 s down, 0.4 s hold, 1.8 s up, 0.6 s rest. */
fun momentAt(seconds: Float): Moment {
    val t = seconds.mod(LOOP_SECONDS)
    return when {
        t < 2.2f -> Moment(ease(t / 2.2f), 0)
        t < 2.6f -> Moment(1f, 1)
        t < 4.4f -> Moment(1 - ease((t - 2.6f) / 1.8f), 2)
        else -> Moment(0f, 3)
    }
}

fun joints(motion: Motion, progress: Float): Map<String, Offset> = when (motion) {
    Motion.RomanianDeadlift -> deadliftJoints(progress)
    Motion.LegPress -> legPressJoints(progress)
}

fun parts(motion: Motion, progress: Float): List<Part> = when (motion) {
    Motion.RomanianDeadlift -> deadliftParts(progress)
    Motion.LegPress -> legPressParts(progress)
}
