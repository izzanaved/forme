package io.github.izzanaved.forme.motion

import androidx.compose.ui.geometry.Offset

private const val BACK = 152f
private const val FLOOR = -78f
private const val SLED_HALF = 13f
private const val STOP_HALF = 5f
private val rail = direction(45f)
private val plateNormal = direction(35f)
private val toe = plateNormal.left()
private val railStart = Offset(78f, 32f)

/** Ankle position at the lowest point shown, with the knee bent 85 degrees. */
private val lowestAnkle = direction(102f) * THIGH + direction(17f) * SHANK
private val handle = Offset(8f, -7f)

/** [p] is 0 with the legs nearly straight and 1 at the lowest point shown. */
internal fun legPressJoints(p: Float): Map<String, Offset> {
    val hip = Offset.Zero
    val ankle = lowestAnkle + rail * (38 * (1 - p))
    val shoulder = direction(BACK) * TORSO
    val wrist = handle - direction(-25f) * 8f
    return mapOf(
        "ankle" to ankle,
        "knee" to middleJoint(hip, ankle, THIGH, SHANK, 1),
        "hip" to hip,
        "shoulder" to shoulder,
        "elbow" to middleJoint(shoulder, wrist, UPPER_ARM, FOREARM, -1),
        "wrist" to wrist,
    )
}

private fun carriage(ankle: Offset) = ankle + plateNormal * 21f - toe * 6f
private fun track(distance: Float) = railStart + rail * distance
private fun slide(ankle: Offset) = (carriage(ankle) - railStart).let { it.x * rail.x + it.y * rail.y }
private fun pad(along: Float, out: Float) = direction(BACK).let { it * along + it.left() * out }
private fun seat(along: Float, out: Float) = direction(14f).let { it * along + it.left() * out }

internal fun legPressParts(p: Float): List<Part> {
    val joints = legPressJoints(p)
    val (ankle, knee, hip) = listOf("ankle", "knee", "hip").map(joints::getValue)
    val (shoulder, elbow, wrist) = listOf("shoulder", "elbow", "wrist").map(joints::getValue)
    val behind = Offset(3f, 5f)
    val trunk = trunk(hip, shoulder, BACK - 4, supported = true)
    val face = ankle + plateNormal * 12f
    val weight = carriage(ankle) + plateNormal * 17f
    val shoe = track(slide(ankle))
    // The stop catches the sled just after the lowest working position.
    val stop = track(slide(lowestAnkle) - SLED_HALF - 5 - STOP_HALF)
    fun stopCorner(x: Float, y: Float) = stop + rail * x + rail.left() * y
    return buildList {
        add(bar(Offset(-175f, FLOOR - 1.5f), Offset(262f, FLOOR - 1.5f), 3f, Ink.floor))
        add(bar(Offset(-120f, FLOOR + 5), Offset(232f, FLOOR + 5), 10f, Ink.frameDark))
        add(bar(Offset(-92f, FLOOR + 8), pad(84f, 26f), 8f, Ink.frameDark))
        add(bar(Offset(-6f, FLOOR + 8), pad(6f, 24f), 9f, Ink.frameDark))
        add(bar(Offset(8f, FLOOR + 8), track(-22f), 9f, Ink.frameDark))
        add(bar(Offset(222f, FLOOR + 8), track(168f), 9f, Ink.frameDark))
        add(bar(track(-24f), track(170f), 8f, Ink.frame))
        add(polygon(Ink.pad, listOf(pad(-8f, 19f), pad(140f, 19f), pad(140f, 26f), pad(-8f, 26f)), rounding = 5f))
        add(polygon(Ink.pad, listOf(pad(104f, 13f), pad(136f, 13f), pad(136f, 19f), pad(104f, 19f)), rounding = 5f))
        add(polygon(Ink.pad, listOf(seat(-6f, -25f), seat(30f, -25f), seat(30f, -19f), seat(-6f, -19f)), rounding = 5f))
        addAll(leg(hip + behind, knee + behind, ankle + behind, toe, plateNormal, 1, far = true))
        add(disc(weight, 31f, Ink.frameDark))
        add(disc(weight, 27f, Ink.frame))
        add(disc(weight, 9f, Ink.frameDark))
        add(polygon(Ink.stop, listOf(stopCorner(-STOP_HALF, -6f), stopCorner(STOP_HALF, -6f), stopCorner(STOP_HALF, 17f), stopCorner(-STOP_HALF, 17f))))
        add(bar(carriage(ankle), shoe, 11f, Ink.frameDark))
        add(bar(shoe - rail * SLED_HALF, shoe + rail * SLED_HALF, 14f, Ink.frameDark))
        add(polygon(Ink.footplate, listOf(face - toe * 34f, face + toe * 52f, face + toe * 52f + plateNormal * 5f, face - toe * 34f + plateNormal * 5f), rounding = 3f))
        addAll(trunk.head)
        add(trunk.shirt)
        add(trunk.pelvis)
        addAll(leg(hip, knee, ankle, toe, plateNormal, 1, far = false))
        // Green lines mark what stays in contact: back and hips on the pad, heel to toe on the plate.
        add(line(pad(-6f, 17.6f), pad(92f, 17.6f), Ink.contact, 2.6f))
        add(line(face - toe * 9f, face + toe * 33f, Ink.contact, 2.6f))
        add(bar(seat(2f, -22f), handle, 5f, Ink.frame))
        add(arm(shoulder, elbow, wrist, far = false))
        add(chain(Ink.skin, wrist to 4f, wrist + (wrist - elbow).unit() * 11f to 5.4f))
        add(sleeve(shoulder, elbow))
    }
}
