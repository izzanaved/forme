package io.github.izzanaved.forme.data

import android.database.sqlite.SQLiteDatabase
import io.github.izzanaved.forme.domain.Amount
import io.github.izzanaved.forme.domain.Entry
import io.github.izzanaved.forme.domain.ExerciseState
import io.github.izzanaved.forme.domain.Pause
import io.github.izzanaved.forme.domain.Planned
import io.github.izzanaved.forme.domain.Programme
import io.github.izzanaved.forme.domain.ProgrammeState
import io.github.izzanaved.forme.domain.Section
import io.github.izzanaved.forme.domain.Session
import io.github.izzanaved.forme.domain.SessionStatus
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/**
 * Builds a database from a committed schema, fills it with real-looking rows and opens it with the current app.
 * Every later version adds a test here that starts from each released schema.
 */
@RunWith(RobolectricTestRunner::class)
class SchemaTest {
    private val context = RuntimeEnvironment.getApplication()

    private fun create(version: Int, vararg rows: String) {
        val schema = JSONObject(File("schemas/${FormeDatabase::class.java.name}/$version.json").readText()).getJSONObject("database")
        fun JSONArray.objects() = (0 until length()).map(::getJSONObject)
        val file = context.getDatabasePath(FormeDatabase.FILE).apply { parentFile?.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            schema.getJSONArray("entities").objects().forEach { entity ->
                fun run(sql: JSONObject) = db.execSQL(sql.getString("createSql").replace("\${TABLE_NAME}", entity.getString("tableName")))
                run(entity)
                entity.optJSONArray("indices")?.objects()?.forEach(::run)
            }
            schema.getJSONArray("setupQueries").let { queries -> repeat(queries.length()) { db.execSQL(queries.getString(it)) } }
            rows.forEach(db::execSQL)
            db.version = version
        }
    }

    @Test
    fun `version 1 opens with every row intact`() = runBlocking {
        create(
            1,
            "INSERT INTO programme (id, start, phase2Start, pauseStart, pausePlannedEnd, pauseResumed, suggestionDismissed) " +
                "VALUES (3, '2023-01-02', '2023-03-01', '2023-02-01', '2023-02-20', '2023-02-22', 1)",
            "INSERT INTO session (id, date, workoutId, programmeId, state, lighter, status, selfReported) " +
                "VALUES (7, '2023-02-23', 'day-2', 3, 'Foundation', 1, 'Partial', 0)",
            "INSERT INTO session_exercise (sessionId, exerciseId, position, section, sets, min, max, unit, state, weightKg) " +
                "VALUES (7, 'leg-press', 1, 'Strength', 2, 12, 12, 'Reps', 'Done', 37.5), " +
                "(7, 'cool-down', 8, 'CoolDown', NULL, NULL, NULL, 'Minutes', 'Skipped', NULL)",
            "INSERT INTO settings (id, trackWeight) VALUES (1, 1)",
        )
        val db = FormeDatabase.open(context)
        val repository = TrainingRepository(db) { LocalDate.of(2023, 3, 1) }
        val pause = Pause(LocalDate.of(2023, 2, 1), LocalDate.of(2023, 2, 20), LocalDate.of(2023, 2, 22))
        assertEquals(
            listOf(Programme(3, LocalDate.of(2023, 1, 2), LocalDate.of(2023, 3, 1), pause, suggestionDismissed = true)),
            repository.programmes.first(),
        )
        assertEquals(
            listOf(
                Session(
                    7, LocalDate.of(2023, 2, 23), "day-2", 3, ProgrammeState.Foundation, lighter = true, SessionStatus.Partial, selfReported = false,
                    entries = listOf(
                        Entry(Planned("leg-press", Section.Strength, 2, 12, 12, Amount.Reps), ExerciseState.Done, 37.5),
                        Entry(Planned("cool-down", Section.CoolDown, null, null, null, Amount.Minutes), ExerciseState.Skipped),
                    ),
                ),
            ),
            repository.sessions.first(),
        )
        assertTrue(repository.trackWeight.first())
        db.close()
    }
}
