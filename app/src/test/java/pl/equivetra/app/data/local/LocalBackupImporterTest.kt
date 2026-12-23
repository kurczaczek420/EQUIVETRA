package pl.equivetra.app.data.local

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class LocalBackupImporterTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val database = Room.inMemoryDatabaseBuilder(context, EquiVetraDatabase::class.java)
        .allowMainThreadQueries().build()
    private val uri = Uri.parse("content://equivetra.test/backup")

    @After fun closeDatabase() = database.close()

    @Test
    fun importsV4V5V6AndPreservesTablesAbsentFromOlderBackup() = runBlocking {
        val sqlite = database.openHelper.writableDatabase
        sqlite.execSQL("INSERT INTO horses VALUES ('existing', 'Existing', NULL, NULL, NULL, NULL, NULL, NULL, 1, 1)")
        sqlite.execSQL("INSERT INTO knowledge_sources VALUES ('source-keep', 'Keep', 'https://example.org', 'Test', 'GUIDE', NULL, 1, 1, 'en', 'TIER_2', 'test')")
        val seededSources = scalarCount("knowledge_sources")

        restore(backup(4, true))
        assertEquals("restored", horseName("horse-v4"))
        assertEquals(seededSources, scalarCount("knowledge_sources"))

        restore(backup(5, true))
        assertEquals("restored", horseName("horse-v5"))

        restore(backup(6, true))
        assertEquals("restored", horseName("horse-v6"))
    }

    @Test
    fun invalidBackupLeavesExistingDataUntouched() {
        database.openHelper.writableDatabase.execSQL(
            "INSERT INTO horses VALUES ('keep-me', 'Keep me', NULL, NULL, NULL, NULL, NULL, NULL, 1, 1)"
        )
        val invalid = backup(6, true).put("formatVersion", 999)
        assertThrows(IllegalArgumentException::class.java) { restore(invalid) }
        assertEquals("Keep me", horseName("keep-me"))
    }

    @Test
    fun duplicatePrimaryKeyRollsBackReplacementTransaction() {
        database.openHelper.writableDatabase.execSQL(
            "INSERT INTO horses VALUES ('keep-me', 'Keep me', NULL, NULL, NULL, NULL, NULL, NULL, 1, 1)"
        )
        val root = backup(6, false)
        val rows = root.getJSONObject("tables").getJSONArray("horses")
        rows.put(horse("duplicate"))
        rows.put(horse("duplicate"))
        assertThrows(IllegalStateException::class.java) { restore(root) }
        assertEquals("Keep me", horseName("keep-me"))
    }

    private fun restore(root: JSONObject): Int {
        val json = root.toString()
        return runBlocking {
            LocalBackupImporter(database, context.contentResolver) {
                ByteArrayInputStream(json.toByteArray(Charsets.UTF_8))
            }.restore(uri)
        }
    }

    private fun scalarCount(table: String): Int {
        database.openHelper.writableDatabase.query("SELECT COUNT(*) FROM " + table).use { cursor ->
            cursor.moveToFirst()
            return cursor.getInt(0)
        }
    }

    private fun horseName(id: String): String? {
        database.openHelper.writableDatabase.query("SELECT name FROM horses WHERE id=?", arrayOf(id)).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }

    private fun backup(version: Int, includeHorse: Boolean): JSONObject {
        val names = when (version) {
            4 -> listOf("horses", "rider_profiles", "training_sessions", "activity_entries", "care_records", "research_sources")
            5 -> listOf("horses", "rider_profiles", "training_sessions", "activity_entries", "care_records", "research_sources", "knowledge_sources", "knowledge_rules")
            else -> listOf("horses", "rider_profiles", "training_sessions", "activity_entries", "care_records", "research_sources", "knowledge_sources", "knowledge_rules", "arena_layouts")
        }
        val tables = JSONObject()
        names.forEach { tables.put(it, JSONArray()) }
        if (includeHorse) tables.getJSONArray("horses").put(horse("horse-v" + version))
        return JSONObject().put("format", "equivetra-local-backup")
            .put("formatVersion", 1).put("databaseVersion", version).put("tables", tables)
    }

    private fun horse(id: String) = JSONObject()
        .put("id", id).put("name", "restored")
        .put("breed", JSONObject.NULL).put("birthDateIso", JSONObject.NULL)
        .put("sex", JSONObject.NULL).put("heightCm", JSONObject.NULL)
        .put("colour", JSONObject.NULL).put("notes", JSONObject.NULL)
        .put("createdAtEpochMillis", 1).put("updatedAtEpochMillis", 1)
}
