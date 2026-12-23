package pl.equivetra.app.data.local

import android.content.ContentResolver
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import android.content.ContentValues
import android.util.Base64
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream

/**
 * Validates the complete backup before touching the database, then replaces all
 * tables represented by the backup atomically. Newer tables absent from an older backup are preserved.
 */
class LocalBackupImporter(
    private val database: EquiVetraDatabase,
    private val contentResolver: ContentResolver,
    private val inputStreamProvider: ((Uri) -> java.io.InputStream?)? = null
) {
    private val tables = listOf(
        "horses", "rider_profiles", "training_sessions",
        "activity_entries", "care_records", "research_sources", "knowledge_sources", "knowledge_rules", "arena_layouts"
    )
    private val maxBytes = 20 * 1024 * 1024
    private val maxRows = 100_000

    suspend fun restore(source: Uri): Int = withContext(Dispatchers.IO) {
        val input = inputStreamProvider?.invoke(source) ?: contentResolver.openInputStream(source)
            ?: throw IllegalArgumentException("Nie można otworzyć wybranego pliku.")
        val bytes = input.use { stream ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            var total = 0
            while (true) {
                val count = stream.read(buffer)
                if (count < 0) break
                total += count
                require(total <= maxBytes) { "Plik kopii przekracza limit 20 MB." }
                output.write(buffer, 0, count)
            }
            output.toByteArray()
        }
        val root = JSONObject(String(bytes, Charsets.UTF_8))
        require(root.optString("format") == "equivetra-local-backup") { "To nie jest kopia EQUIVETRA." }
        require(root.optInt("formatVersion", -1) == 1) { "Nieobsługiwana wersja formatu kopii." }
        require(root.optInt("databaseVersion", -1) in 4..6) { "Kopia pochodzi z nieobsługiwanej wersji bazy." }
        val backupDatabaseVersion = root.optInt("databaseVersion", -1)
        val tablesObject = root.optJSONObject("tables")
            ?: throw IllegalArgumentException("Brak sekcji tabel w kopii.")
        val version4Tables = tables.take(6).toSet()
        val version5Tables = tables.take(8).toSet()
        val suppliedTables = tablesObject.keys().asSequence().toSet()
        val expectedTables = when (backupDatabaseVersion) {
            4 -> version4Tables
            5 -> version5Tables
            else -> tables.toSet()
        }
        require(suppliedTables == expectedTables) {
            "Kopia musi zawierać komplet tabel zgodnych z jej wersją."
        }
        // A backup cannot describe tables introduced later; preserve those records.
        val importTables = tables.filter { it in expectedTables }

        val sqlite = database.openHelper.writableDatabase
        val prepared = linkedMapOf<String, List<ContentValues>>()
        var totalRows = 0
        importTables.forEach { table ->
            val expectedColumns = readColumns(sqlite, table)
            val rows = tablesObject.getJSONArray(table)
            val parsedRows = ArrayList<ContentValues>(rows.length())
            for (index in 0 until rows.length()) {
                totalRows++
                require(totalRows <= maxRows) { "Kopia zawiera zbyt wiele rekordów." }
                val row = rows.getJSONObject(index)
                require(row.keys().asSequence().toSet() == expectedColumns.map { it.name }.toSet()) {
                    "Nieprawidłowa struktura tabeli $table."
                }
                val values = ContentValues()
                expectedColumns.forEach { column ->
                    val value = row.get(column.name)
                    require((!column.notNull && !column.primaryKey) || value != JSONObject.NULL) {
                        "Brak wymaganej wartości w tabeli $table."
                    }
                    putValue(values, column, value, table)
                }
                parsedRows.add(values)
            }
            prepared[table] = parsedRows
        }

        sqlite.beginTransaction()
        try {
            importTables.asReversed().forEach { table -> sqlite.delete(table, null, null) }
            importTables.forEach { table ->
                prepared.getValue(table).forEach { values ->
                    val inserted = sqlite.insert(table, SQLiteDatabase.CONFLICT_ABORT, values)
                    check(inserted != -1L) { "Nie udało się odtworzyć tabeli $table." }
                }
            }
            sqlite.setTransactionSuccessful()
        } finally {
            sqlite.endTransaction()
        }
        totalRows
    }

    private data class Column(val name: String, val type: String, val notNull: Boolean, val primaryKey: Boolean)

    private fun readColumns(db: SupportSQLiteDatabase, table: String): List<Column> {
        val result = mutableListOf<Column>()
        db.query("PRAGMA table_info(`$table`)").use { cursor ->
            val nameIndex = cursor.getColumnIndexOrThrow("name")
            val typeIndex = cursor.getColumnIndexOrThrow("type")
            val notNullIndex = cursor.getColumnIndexOrThrow("notnull")
            val pkIndex = cursor.getColumnIndexOrThrow("pk")
            while (cursor.moveToNext()) {
                result += Column(
                    cursor.getString(nameIndex),
                    cursor.getString(typeIndex).uppercase(),
                    cursor.getInt(notNullIndex) == 1,
                    cursor.getInt(pkIndex) > 0
                )
            }
        }
        require(result.isNotEmpty()) { "Nieznana tabela kopii: $table." }
        return result
    }

    private fun putValue(values: ContentValues, column: Column, value: Any, table: String) {
        if (value == JSONObject.NULL) {
            values.putNull(column.name)
            return
        }
        val type = column.type
        when {
            type.contains("INT") -> {
                require(value is Number) { "Nieprawidłowy typ pola ${column.name}." }
                val number = value.toDouble()
                require(number.isFinite() && number % 1.0 == 0.0 && number >= Long.MIN_VALUE && number <= Long.MAX_VALUE) {
                    "Nieprawidłowa liczba całkowita w ${column.name}."
                }
                values.put(column.name, number.toLong())
            }
            type.contains("REAL") || type.contains("FLOA") || type.contains("DOUB") -> {
                require(value is Number && value.toDouble().isFinite()) { "Nieprawidłowa liczba w ${column.name}." }
                values.put(column.name, value.toDouble())
            }
            type.contains("BLOB") -> {
                val encoded = (value as? JSONObject)?.optString("base64")
                    ?: throw IllegalArgumentException("Nieprawidłowy plik binarny w ${column.name}.")
                val decoded = Base64.decode(encoded, Base64.DEFAULT)
                require(Base64.encodeToString(decoded, Base64.NO_WRAP) == encoded) {
                    "Uszkodzony plik binarny w ${column.name}."
                }
                values.put(column.name, decoded)
            }
            else -> {
                require(value is String) { "Nieprawidłowy tekst w ${column.name}." }
                values.put(column.name, value)
            }
        }
    }
}
