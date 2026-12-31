package io.github.izzanaved.forme.pilots

import android.provider.Settings
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class PilotReviewActivityTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    @Test
    fun `turning off animations in Android settings stops both loops`() {
        Settings.Global.putFloat(RuntimeEnvironment.getApplication().contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        Robolectric.buildActivity(PilotReviewActivity::class.java).use {
            it.setup()
            compose.onAllNodesWithContentDescription("Play").assertCountEquals(2)
        }
    }
}
