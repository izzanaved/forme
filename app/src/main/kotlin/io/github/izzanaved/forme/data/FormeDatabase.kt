package io.github.izzanaved.forme.data

import android.content.Context
import androidx.room3.ColumnTypeConverter
import androidx.room3.ColumnTypeConverters
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Relation
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.Transaction
import androidx.room3.Update
import androidx.room3.Upsert
import androidx.sqlite.driver.AndroidSQLiteDriver
import io.github.izzanaved.forme.domain.Amount
import io.github.izzanaved.forme.domain.ExerciseState
import io.github.izzanaved.forme.domain.ProgrammeState
import io.github.izzanaved.forme.domain.Section
import io.github.izzanaved.forme.domain.SessionStatus
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** One programme and its one pause. Starting a new programme adds a row and leaves the old ones alone. */
@Entity(tableName = "programme", indices = [Index("start", unique = true)])
data class ProgrammeRow(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val start: LocalDate,
    val phase2Start: LocalDate?,
    val pauseStart: LocalDate?,
    val pausePlannedEnd: LocalDate?,
    val pauseResumed: LocalDate?,
    val suggestionDismissed: Boolean,
)

/** The unique index makes a duplicate workout on one date impossible. */
@Entity(
    tableName = "session",
    foreignKeys = [ForeignKey(entity = ProgrammeRow::class, parentColumns = ["id"], childColumns = ["programmeId"])],
    indices = [Index("date", "workoutId", unique = true), Index("programmeId")],
)
data class SessionRow(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val date: LocalDate,
    val workoutId: String,
    val programmeId: Long?,
    val state: ProgrammeState,
    val lighter: Boolean,
    val status: SessionStatus,
    val selfReported: Boolean,
)

/** The plan as it was when the session was created, and what the user logged. Only state and weight ever change. */
@Entity(
    tableName = "session_exercise",
    primaryKeys = ["sessionId", "exerciseId"],
    foreignKeys = [
        ForeignKey(entity = SessionRow::class, parentColumns = ["id"], childColumns = ["sessionId"], onDelete = ForeignKey.CASCADE),
    ],
)
data class SessionExerciseRow(
    val sessionId: Long,
    val exerciseId: String,
    val position: Int,
    val section: Section,
    val sets: Int?,
    val min: Int?,
    val max: Int?,
    val unit: Amount,
    val state: ExerciseState,
    val weightKg: Double?,
)

@Entity(tableName = "settings")
data class SettingsRow(@PrimaryKey val id: Int, val trackWeight: Boolean)

data class SessionWithExercises(
    @Embedded val session: SessionRow,
    @Relation(parentColumns = ["id"], entityColumns = ["sessionId"]) val exercises: List<SessionExerciseRow>,
)

/** Dates are stored as text, such as 2023-03-01, so no time zone can move them. */
class DateConverter {
    @ColumnTypeConverter
    fun toText(date: LocalDate): String = date.toString()

    @ColumnTypeConverter
    fun toDate(text: String): LocalDate = LocalDate.parse(text)
}

@Dao
interface TrainingDao {
    @Query("SELECT * FROM programme ORDER BY start")
    fun programmes(): Flow<List<ProgrammeRow>>

    @Query("SELECT * FROM programme ORDER BY start")
    suspend fun allProgrammes(): List<ProgrammeRow>

    @Insert
    suspend fun insert(programme: ProgrammeRow)

    @Update
    suspend fun update(programme: ProgrammeRow)

    @Query("DELETE FROM programme WHERE id = :id")
    suspend fun deleteProgramme(id: Long)

    @Transaction
    @Query("SELECT * FROM session ORDER BY date, id")
    fun sessions(): Flow<List<SessionWithExercises>>

    @Transaction
    @Query("SELECT * FROM session WHERE id = :id")
    suspend fun session(id: Long): SessionWithExercises?

    @Query("SELECT id FROM session WHERE date = :date AND workoutId = :workoutId")
    suspend fun sessionId(date: LocalDate, workoutId: String): Long?

    @Insert
    suspend fun insert(session: SessionRow): Long

    @Insert
    suspend fun insert(exercises: List<SessionExerciseRow>)

    @Query("UPDATE session SET status = :status, selfReported = :selfReported WHERE id = :id")
    suspend fun setStatus(id: Long, status: SessionStatus, selfReported: Boolean)

    @Query("DELETE FROM session WHERE id = :id")
    suspend fun deleteSession(id: Long)

    @Query("UPDATE session_exercise SET state = :state WHERE sessionId = :sessionId AND exerciseId = :exerciseId")
    suspend fun setState(sessionId: Long, exerciseId: String, state: ExerciseState): Int

    @Query("UPDATE session_exercise SET weightKg = :weightKg WHERE sessionId = :sessionId AND exerciseId = :exerciseId")
    suspend fun setWeight(sessionId: Long, exerciseId: String, weightKg: Double?): Int

    @Query("SELECT trackWeight FROM settings WHERE id = 1")
    fun trackWeight(): Flow<Boolean?>

    @Upsert
    suspend fun save(settings: SettingsRow)
}

@Database(
    entities = [ProgrammeRow::class, SessionRow::class, SessionExerciseRow::class, SettingsRow::class],
    version = 1,
)
@ColumnTypeConverters(DateConverter::class)
abstract class FormeDatabase : RoomDatabase() {
    abstract fun dao(): TrainingDao

    companion object {
        const val FILE = "forme.db"

        /** No destructive migration, ever: this file is the only copy of the user's history. */
        fun open(context: Context): FormeDatabase =
            Room.databaseBuilder<FormeDatabase>(context, FILE).setDriver(AndroidSQLiteDriver()).build()
    }
}
