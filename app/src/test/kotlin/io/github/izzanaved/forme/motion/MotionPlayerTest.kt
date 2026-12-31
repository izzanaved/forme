package io.github.izzanaved.forme.motion

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MotionPlayerTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(reducedMotion: Boolean) {
        compose.mainClock.autoAdvance = false
        compose.setContent { MotionPlayer(Motion.RomanianDeadlift, reducedMotion) }
        compose.mainClock.advanceTimeByFrame()
    }

    private fun phase() = compose.onNodeWithContentDescription("Side view", substring = true)
        .fetchSemanticsNode().config[SemanticsProperties.StateDescription]

    @Test
    fun `plays by itself and moves through the phases`() {
        show(reducedMotion = false)
        assertEquals("Lower", phase())
        compose.mainClock.advanceTimeBy(3_500)
        assertEquals("Stand", phase())
    }

    @Test
    fun `pause stops the movement and replay starts it again from the top`() {
        show(reducedMotion = false)
        compose.mainClock.advanceTimeBy(3_500)
        compose.onNodeWithContentDescription("Pause").performClick()
        compose.mainClock.advanceTimeBy(2_000)
        assertEquals("Stand", phase())
        compose.onNodeWithContentDescription("Replay").performClick()
        compose.mainClock.advanceTimeBy(500)
        assertEquals("Lower", phase())
        compose.onNodeWithContentDescription("Pause").assertIsDisplayed()
    }

    @Test
    fun `reduced motion shows a still until the user presses play`() {
        show(reducedMotion = true)
        val still = phase()
        compose.mainClock.advanceTimeBy(3_500)
        assertEquals(still, phase())
        compose.onNodeWithContentDescription("Play").performClick()
        compose.mainClock.advanceTimeBy(2_200)
        assertNotEquals(still, phase())
    }

    @Test
    fun `controls are at least 48dp tall`() {
        show(reducedMotion = false)
        compose.onNodeWithContentDescription("Pause").assertTouchHeightIsEqualTo(48.dp)
        compose.onNodeWithContentDescription("Replay").assertTouchHeightIsEqualTo(48.dp)
    }

    /** Also writes the native frames to build/motion-frames, so a person can look at them. */
    @Test
    fun `native drawing fills the frame without being cut off`() {
        val out = File("build/motion-frames").apply { mkdirs() }
        Motion.entries.forEach { motion ->
            listOf(0f, 0.5f, 1f).forEach { progress ->
                val image = ImageBitmap(720, 560)
                CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(image), Size(720f, 560f)) {
                    drawMotion(motion, progress)
                }
                val bitmap = image.asAndroidBitmap()
                fun drawn(x: Int, y: Int) = bitmap.getPixel(x, y) ushr 24 > 0
                assertTrue("$motion is cut off at the top", (0 until 720).none { drawn(it, 0) })
                val filled = (0 until 720 step 4).sumOf { x -> (0 until 560 step 4).count { y -> drawn(x, y) } }
                assertTrue("$motion drew only $filled samples", filled > 1_500)
                File(out, "$motion-$progress.png").outputStream().use {
                    bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
                }
            }
        }
    }
}
