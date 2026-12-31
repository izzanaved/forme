package io.github.izzanaved.forme

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@Entity
data class ProbeRow(@PrimaryKey val id: String, val weightKg: Double?)

@Dao
interface ProbeDao {
    @Insert
    suspend fun insert(row: ProbeRow)

    @Query("SELECT * FROM ProbeRow")
    suspend fun all(): List<ProbeRow>
}

@Database(entities = [ProbeRow::class], version = 1, exportSchema = false)
abstract class ProbeDatabase : RoomDatabase() {
    abstract fun dao(): ProbeDao
}

@Serializable
data object ProbeScreen : NavKey

/** Proves the chosen library versions work together. Delete once real code covers it. */
@RunWith(RobolectricTestRunner::class)
class StackCompatibilityTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `Room keeps data after the database is closed and reopened`() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        fun open() = Room.databaseBuilder<ProbeDatabase>(context, "probe.db")
            .setDriver(AndroidSQLiteDriver())
            .build()

        open().apply { dao().insert(ProbeRow("leg-press", null)) }.close()

        val reopened = open()
        assertEquals(listOf(ProbeRow("leg-press", null)), reopened.dao().all())
        reopened.close()
    }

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
