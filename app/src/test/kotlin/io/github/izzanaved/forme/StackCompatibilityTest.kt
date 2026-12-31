package io.github.izzanaved.forme

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@Serializable
data object ProbeScreen : NavKey

/** Proves the chosen library versions work together. Delete once real code covers it. */
@RunWith(RobolectricTestRunner::class)
class StackCompatibilityTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `Navigation 3 shows the first screen`() {
        compose.setContent {
            NavDisplay(
                backStack = rememberNavBackStack(ProbeScreen),
                entryProvider = entryProvider { entry<ProbeScreen> { Text("First screen") } },
            )
        }
        compose.onNodeWithText("First screen").assertIsDisplayed()
    }
}
