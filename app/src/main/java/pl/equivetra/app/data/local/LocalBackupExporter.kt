package pl.equivetra.app.data.local

import android.content.ContentResolver
import android.net.Uri
import android.util.Base64
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Exports a consistent read-only snapshot of user tables to a user-selected document.
 * No records are seeded, uploaded, or sent to a remote service.
 */
class LocalBackupExporter(
    private val database: EquiVetraDatabase,
    private val contentResolver: ContentResolver
) {
    suspend fun export(destination: Uri) = withContext(Dispatchers.IO) {
        val sqlite = database.openHelper.writableDatabase
        val tables = listOf(
            "horses",
            "rider_profiles",
            "training_sessions",
            "activity_entries",
            "care_records",
            "research_sources",
            "knowledge_sources",
            "knowledge_rules",
            "arena_layouts"
        )
        val backup = JSONObject()
            .put("format", "equivetra-local-backup")
            .put("formatVersion", 1)
            .put("databaseVersion", 6)
            .put("exportedAtEpochMillis", System.currentTimeMillis())
        val records = JSONObject()

        sqlite.beginTransaction()
        try {
            tables.forEach { table ->
                records.put(table, readTable(sqlite, table))
            }
            sqlite.setTransactionSuccessful()
        } finally {
            sqlite.endTransaction()
        }
        backup.put("tables", records)

        val output = contentResolver.openOutputStream(destination, "w")
            ?: throw IllegalStateException("Nie można otworzyć wybranego pliku.")
        output.bufferedWriter(Charsets.UTF_8).use { writer ->
            writer.write(backup.toString(2))
        }
    }

    private fun readTable(database: SupportSQLiteDatabase, table: String): JSONArray {
        val rows = JSONArray()
        database.query("SELECT * FROM $table").use { cursor ->
            val columns = cursor.columnNames
            while (cursor.moveToNext()) {
                val row = JSONObject()
                columns.forEachIndexed { index, column ->
                    when (cursor.getType(index)) {
                        android.database.Cursor.FIELD_TYPE_NULL -> row.put(column, JSONObject.NULL)
                        android.database.Cursor.FIELD_TYPE_INTEGER -> row.put(column, cursor.getLong(index))
                        android.database.Cursor.FIELD_TYPE_FLOAT -> row.put(column, cursor.getDouble(index))
                        android.database.Cursor.FIELD_TYPE_BLOB -> row.put(
                            column,
                            JSONObject().put("base64", Base64.encodeToString(cursor.getBlob(index), Base64.NO_WRAP))
                        )
                        else -> row.put(column, cursor.getString(index))
                    }
                }
                rows.put(row)
            }
        }
        return rows
    }
}
