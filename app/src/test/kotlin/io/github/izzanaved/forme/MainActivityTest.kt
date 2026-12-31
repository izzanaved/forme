package io.github.izzanaved.forme

import android.Manifest
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MainActivityTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app starts on Today`() {
        compose.waitUntil(5_000) { compose.onAllNodes(hasText("Today") and isHeading()).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun `app cannot use the network`() {
        val context = compose.activity
        assertEquals(
            PackageManager.PERMISSION_DENIED,
            context.packageManager.checkPermission(Manifest.permission.INTERNET, context.packageName),
        )
    }

    @Test
    fun `logs are never backed up`() {
        val flags = compose.activity.applicationInfo.flags
        assertFalse(flags and ApplicationInfo.FLAG_ALLOW_BACKUP != 0)
    }

    @Test
    fun `turning animations off or on takes effect on returning to the app`() {
        val scale = { value: Float ->
            Settings.Global.putFloat(compose.activity.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, value)
        }
        assertFalse(compose.activity.reducedMotion)
        compose.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        scale(0f)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        assertTrue(compose.activity.reducedMotion)
    }
}
