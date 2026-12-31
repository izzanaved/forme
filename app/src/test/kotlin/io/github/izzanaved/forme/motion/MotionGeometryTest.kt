package io.github.izzanaved.forme.motion

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Test

/** The native figure must match the reviewed prototype. Geometry only: this does not judge exercise form. */
class MotionGeometryTest {
    private val rows = checkNotNull(javaClass.getResource("/pilot-joints.txt")).readText().lines()
        .filter { it.isNotBlank() && !it.startsWith("#") }.map { it.split(" ") }
    private val ids = mapOf("romanian-deadlift" to Motion.RomanianDeadlift, "leg-press" to Motion.LegPress)

    @Test
    fun `joints match the prototype through the whole movement`() {
        val expected = rows.filter { it[0] in ids }
        assertEquals(65, expected.size)
        expected.forEach { (id, joint, progress, x, y) ->
            val actual = joints(ids.getValue(id), progress.toFloat()).getValue(joint)
            val far = (actual - Offset(x.toFloat(), y.toFloat())).getDistance()
            assertEquals("$id $joint at $progress", 0f, far, 0.05f)
        }
    }

    @Test
    fun `timing matches the prototype and repeats every five seconds`() {
        rows.filter { it[0] == "timing" }.forEach { (_, _, seconds, progress, phase) ->
            val moment = momentAt(seconds.toFloat())
            assertEquals("progress at $seconds s", progress.toFloat(), moment.progress, 0.001f)
            assertEquals("phase at $seconds s", phase.toInt(), moment.phase)
        }
        assertEquals(momentAt(1.3f).progress, momentAt(6.3f).progress, 0.001f)
    }

    @Test
    fun `bones keep their length at 60 frames per second`() {
        val bones = listOf("ankle" to "knee", "knee" to "hip", "hip" to "shoulder", "shoulder" to "elbow", "elbow" to "wrist")
        Motion.entries.forEach { motion ->
            val frames = (0 until 300).map { joints(motion, momentAt(it / 60f).progress) }
            bones.forEach { (a, b) ->
                val lengths = frames.map { (it.getValue(a) - it.getValue(b)).getDistance() }
                assertEquals("$motion $a to $b", lengths.min(), lengths.max(), 0.05f)
            }
        }
    }
}
