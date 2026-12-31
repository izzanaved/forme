package io.github.izzanaved.forme.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import java.time.LocalDate
import kotlinx.serialization.Serializable

@Serializable data object TodayTab : NavKey
@Serializable data object PlanTab : NavKey
@Serializable data object SettingsTab : NavKey

/** A workout on a date. Together they identify a session, whether or not it exists yet. */
@Serializable data class WorkoutKey(val workoutId: String, val date: String) : NavKey
@Serializable data class GuidedKey(val workoutId: String, val date: String, val index: Int) : NavKey

private enum class Tab(val key: NavKey, val title: String, val icon: ImageVector) {
    Today(TodayTab, "Today", Icons.Today),
    Plan(PlanTab, "Plan", Icons.Plan),
    Settings(SettingsTab, "Settings", Icons.Settings),
}

@Composable
fun FormeApp(model: TrainingModel, reducedMotion: Boolean) = FormeTheme {
    val training by model.training.collectAsStateWithLifecycle()
    LifecycleResumeEffect(model) {
        model.refreshToday()
        onPauseOrDispose { }
    }
    val backStack = rememberNavBackStack(TodayTab)
    // Null follows today, also past midnight.
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    fun select(tab: Tab) {
        while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
        if (tab != Tab.Today) backStack.add(tab.key)
    }
    fun back() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    val current = Tab.entries.find { it.key == backStack.last() }
    Scaffold(Modifier.imePadding(), bottomBar = { if (current != null) BottomBar(current, ::select) }) { insets ->
        val loaded = training
        Box(Modifier.fillMaxSize().padding(insets)) {
            if (loaded != null) {
                CompositionLocalProvider(LocalTextStyle provides MaterialTheme.typography.bodyMedium) {
                    NavDisplay(
                        backStack = backStack,
                        onBack = ::back,
                        entryProvider = entryProvider {
                            entry<TodayTab> {
                                TodayScreen(
                                    loaded,
                                    selected?.let(LocalDate::parse) ?: loaded.today,
                                    model,
                                    onSelect = { date -> selected = date.takeIf { it != loaded.today }?.toString() },
                                    onOpen = { id, date -> backStack.add(WorkoutKey(id, date.toString())) },
                                    onSettings = { select(Tab.Settings) },
                                )
                            }
                            entry<PlanTab> { PlanScreen(loaded) { id -> backStack.add(WorkoutKey(id, loaded.today.toString())) } }
                            entry<SettingsTab> { SettingsScreen(loaded, model) }
                            entry<WorkoutKey> { key ->
                                WorkoutScreen(loaded, key.workoutId, LocalDate.parse(key.date), model, ::back) { index ->
                                    backStack.add(GuidedKey(key.workoutId, key.date, index))
                                }
                            }
                            // Moving between exercises replaces the key, so Back always returns to the checklist.
                            entry<GuidedKey>(clazzContentKey = { "guided-${it.workoutId}-${it.date}" }) { key ->
                                GuidedScreen(
                                    loaded, key.workoutId, LocalDate.parse(key.date), key.index, model, reducedMotion,
                                    onIndex = { backStack[backStack.lastIndex] = key.copy(index = it) },
                                    onClose = ::back,
                                )
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomBar(current: Tab, onSelect: (Tab) -> Unit) = LimitTextSize(1.3f) {
    Column {
        HorizontalDivider(color = Palette.Line)
        NavigationBar(containerColor = Palette.Background) {
            Tab.entries.forEach { tab ->
                NavigationBarItem(
                    selected = tab == current,
                    onClick = { onSelect(tab) },
                    icon = { Icon(tab.icon, null) },
                    label = { Text(tab.title, style = MaterialTheme.typography.labelMedium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Palette.Ink, selectedTextColor = Palette.Ink, indicatorColor = Palette.Lavender,
                        unselectedIconColor = Palette.Mute, unselectedTextColor = Palette.Mute,
                    ),
                )
            }
        }
    }
}
