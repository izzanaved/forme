package io.github.izzanaved.forme.data

import androidx.room3.executeSQL
import androidx.room3.useWriterConnection

/** Makes SQLite refuse one kind of change, such as "UPDATE OF state ON session_exercise", like a real write error would. */
suspend fun FormeDatabase.failOn(change: String) = useWriterConnection {
    it.executeSQL("CREATE TRIGGER fail BEFORE $change BEGIN SELECT RAISE(ABORT, 'test failure'); END")
}

suspend fun FormeDatabase.stopFailing() = useWriterConnection { it.executeSQL("DROP TRIGGER fail") }
