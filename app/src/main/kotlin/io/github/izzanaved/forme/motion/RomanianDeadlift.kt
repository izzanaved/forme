package io.github.izzanaved.forme.motion

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

private const val FIST = 5.2f
private const val HEAD_FROM_HAND = 15.5f
private const val HEAD_HALF = 3f
private const val HEAD_NARROW = 3.4f
private const val HEAD_TALL = 11.5f

/** [p] is 0 when standing and 1 at the lowest point shown. */
internal fun deadliftJoints(p: Float): Map<String, Offset> {
    val lean = mix(2f, 72f, p)
    val ankle = Offset(0f, 11.7f)
    val knee = ankle + direction(90 - mix(3f, -5f, p)) * SHANK
    val hip = knee + direction(90 + mix(5f, 30f, p)) * THIGH
    val shoulder = hip + direction(90 - lean) * TORSO
    val lower = FOREARM + GRIP
    val softElbow = cos(8 * PI / 180).toFloat()
    val reach = sqrt(UPPER_ARM * UPPER_ARM + lower * lower + 2 * UPPER_ARM * lower * softElbow)

    fun frontOfLeg(y: Float) = if (y > knee.y) {
        val t = min(1f, (y - knee.y) / (hip.y - knee.y))
        mix(knee.x, hip.x, t) + mix(9.5f, 14.5f, t)
    } else {
        val t = max(0f, (y - ankle.y) / (knee.y - ankle.y))
        mix(ankle.x, knee.x, t) + mix(5.5f, 9.5f, t)
    }

    // Hang the arm so the fist just clears the front of the leg.
    var hand = Offset.Zero
    var x = 20f
    repeat(30) {
        hand = Offset(x, shoulder.y - sqrt(reach * reach - (x - shoulder.x) * (x - shoulder.x)))
        val clear = listOf(-5f, -2.5f, 0f, 2.5f, 5f).maxOf { frontOfLeg(hand.y + it) }
        x = mix(x, clear + FIST + 2.5f, .5f)
    }
    val elbow = middleJoint(shoulder, hand, UPPER_ARM, lower, -1)
    val wrist = elbow + (hand - elbow) * (FOREARM / lower)
    return mapOf("ankle" to ankle, "knee" to knee, "hip" to hip, "shoulder" to shoulder, "elbow" to elbow, "wrist" to wrist, "hand" to hand)
}

/** Seen at an angle, so both heads, the handle and the hand are visible. */
private class Dumbbell(val hand: Offset, wrist: Offset, private val far: Boolean) {
    private val axis = (hand - wrist).unit().left()
    private val dark = if (far) Ink.frame else Ink.weight
    private val face = if (far) Ink.weightFar else Ink.pad

    fun at(x: Float, y: Float) = hand + axis * x + axis.left() * y

    private fun oval(x: Float, scale: Float, fill: Color) = filled(fill) {
        smooth(ring { c, s -> at(x + scale * HEAD_NARROW * c, scale * HEAD_TALL * s) })
    }

    private fun head(x: Float) = listOf(
        oval(x + HEAD_HALF, 1f, dark),
        polygon(dark, listOf(at(x - HEAD_HALF, HEAD_TALL), at(x + HEAD_HALF, HEAD_TALL), at(x + HEAD_HALF, -HEAD_TALL), at(x - HEAD_HALF, -HEAD_TALL))),
        oval(x - HEAD_HALF, 1f, face),
        oval(x - HEAD_HALF, .5f, dark),
    )

    val behindHand = head(HEAD_FROM_HAND) +
        line(at(-HEAD_FROM_HAND, 0f), at(HEAD_FROM_HAND - HEAD_HALF, 0f), if (far) Ink.weightFar else Ink.frame, 4.5f)
    val inFrontOfHand = head(-HEAD_FROM_HAND)
}

private fun fist(wrist: Offset, bell: Dumbbell, far: Boolean): List<Part> {
    val shape = chain(if (far) Ink.skinFar else Ink.skin, wrist to 4f, bell.at(0f, 2.5f) to 5f, bell.at(0f, -1.5f) to FIST)
    if (far) return listOf(shape)
    return listOf(
        shape,
        line(bell.at(3.6f, 4.5f), bell.at(4.4f, -3.2f), Ink.skinLine, 1.1f),
        line(bell.at(-2.2f, -5.6f), bell.at(-2.2f, -2.4f), Ink.skinLine, .9f),
        line(bell.at(.8f, -5.8f), bell.at(.8f, -2.6f), Ink.skinLine, .9f),
    )
}

internal fun deadliftParts(p: Float): List<Part> {
    val near = deadliftJoints(p)
    val far = near.mapValues { it.value + Offset(7f, 2.5f) }
    val toe = Offset(1f, 0f)
    val sole = Offset(0f, -1f)
    fun Map<String, Offset>.leg(far: Boolean) = leg(getValue("hip"), getValue("knee"), getValue("ankle"), toe, sole, -1, far)
    fun Map<String, Offset>.arm(far: Boolean) = arm(getValue("shoulder"), getValue("elbow"), getValue("wrist"), far)
    val nearBell = Dumbbell(near.getValue("hand"), near.getValue("wrist"), false)
    val farBell = Dumbbell(far.getValue("hand"), far.getValue("wrist"), true)
    val trunk = trunk(near.getValue("hip"), near.getValue("shoulder"), 90 - mix(2f, 72f, p), supported = false)
    return buildList {
        add(bar(Offset(-105f, -1.5f), Offset(130f, -1.5f), 3f, Ink.floor))
        addAll(farBell.behindHand)
        add(far.arm(true))
        addAll(fist(far.getValue("wrist"), farBell, true))
        addAll(farBell.inFrontOfHand)
        addAll(far.leg(true))
        addAll(trunk.head)
        addAll(near.leg(false))
        add(trunk.pelvis)
        add(trunk.shirt)
        addAll(nearBell.behindHand)
        add(near.arm(false))
        addAll(fist(near.getValue("wrist"), nearBell, false))
        add(sleeve(near.getValue("shoulder"), near.getValue("elbow")))
        addAll(nearBell.inFrontOfHand)
        add(line(Offset(-9f, .4f), Offset(33f, .4f), Ink.contact, 2.6f))
    }
}
