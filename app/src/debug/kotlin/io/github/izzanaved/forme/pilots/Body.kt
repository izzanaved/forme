package io.github.izzanaved.forme.pilots

import androidx.compose.ui.geometry.Offset
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

// Bone lengths as fractions of body height (Drillis and Contini, 1966).
internal const val THIGH = .245f * 300
internal const val SHANK = .246f * 300
internal const val TORSO = .288f * 300
internal const val UPPER_ARM = .186f * 300
internal const val FOREARM = .146f * 300
internal const val GRIP = .05f * 300

/** Middle joint of a two-bone chain. [side] is +1 or -1 and picks which way it bends. */
internal fun middleJoint(a: Offset, b: Offset, first: Float, second: Float, side: Int): Offset {
    val reach = min((b - a).getDistance(), first + second - .01f)
    val u = (b - a).unit()
    val k = (first * first - second * second + reach * reach) / (2 * reach)
    return a + u * k + u.left() * (side * sqrt(max(0f, first * first - k * k)))
}

/** [front] is +1 when the toes are on the left of the leg's direction, else -1. */
internal fun leg(hip: Offset, knee: Offset, ankle: Offset, toe: Offset, sole: Offset, front: Int, far: Boolean): List<Part> {
    val fabric = if (far) Ink.legsFar else Ink.legs
    fun shoe(x: Float, y: Float) = ankle + toe * x - sole * y
    return listOf(
        chain(
            fabric,
            hip to 13.8f, along(hip, knee, .35f, front * .8f) to 13f, knee to 9.2f,
            along(knee, ankle, .3f, front * -1.8f) to 9f, along(knee, ankle, .65f, front * -.8f) to 6.8f, ankle to 5.3f,
        ),
        filled(if (far) Ink.shoeFar else Ink.shoe, if (far) Ink.legsFar else Ink.outline, 1.6f) {
            smooth(
                listOf(
                    shoe(-10f, -9f), shoe(-12f, -2f), shoe(-7f, 5f), shoe(3f, 6f), shoe(14f, 0f), shoe(27f, -4f),
                    shoe(34f, -7.5f), shoe(33f, -11.7f), shoe(10f, -11.7f), shoe(-8f, -11.7f),
                ),
            )
        },
    )
}

internal fun arm(shoulder: Offset, elbow: Offset, wrist: Offset, far: Boolean) = chain(
    if (far) Ink.skinFar else Ink.skin,
    shoulder to 8f, along(shoulder, elbow, .4f) to 7.6f, elbow to 6.1f, along(elbow, wrist, .3f) to 6.1f, wrist to 4f,
)

internal fun sleeve(shoulder: Offset, elbow: Offset) =
    chain(Ink.top, shoulder to 9.4f, along(shoulder, elbow, .3f) to 9f)

internal class Trunk(val head: List<Part>, val shirt: Part, val pelvis: Part)

/** [supported] means the back is pressed against a pad, so its outline is straight. */
internal fun trunk(hip: Offset, shoulder: Offset, headDegrees: Float, supported: Boolean): Trunk {
    fun row(at: Float, front: Float, back: Float) = Row(at, if (supported) 16.5f else back, front)
    val u = (shoulder - hip).unit()
    val neck = shoulder + u * 5f
    val up = direction(headDegrees)
    val head = neck + up * 31f - up.left() * 2.5f
    return Trunk(
        head = listOf(
            outline(neck, neck + up * 20f, listOf(Row(0f, 8f, 8f), Row(1f, 7.2f, 7.2f)), 5f, 4f, Ink.skin),
            filled(Ink.skin) { smooth(ring { c, s -> head + up * (18.5f * c) + up.left() * (14.8f * s * (1 + .06f * c)) }) },
        ),
        shirt = outline(
            hip, shoulder,
            listOf(row(-.03f, 13f, 16.5f), row(.14f, 13.5f, 16.5f), row(.38f, 13.5f, 12f), row(.68f, 16.5f, 14.5f), row(.93f, 13f, 13f)),
            13f, 9f, Ink.top,
        ),
        pelvis = outline(hip, hip + u * 18f, listOf(row(-.2f, 13f, 16.5f), row(.4f, 13.6f, 17f), row(.95f, 13.6f, 16f)), 13f, 2f, Ink.legs),
    )
}
