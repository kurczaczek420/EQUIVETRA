package pl.equivetra.app.data.local

import android.content.Context
import androidx.room.withTransaction
import org.json.JSONArray
import pl.equivetra.app.data.local.entity.ActivityEntryEntity

/** Imports old journal entries without inventing horse IDs or changing their original date text. */
object LegacyActivityMigration {
    private const val PREFS_NAME = "equivetra"
    private const val MIGRATION_MARKER = "room_activity_entries_migrated_v1"

    suspend fun run(context: Context, database: EquiVetraDatabase) {
        val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (preferences.getBoolean(MIGRATION_MARKER, false)) return

        val raw = preferences.getString("entries", "[]") ?: "[]"
        val json = JSONArray(raw)
        val imported = (0 until json.length()).map { index ->
            val item = json.getJSONObject(index)
            ActivityEntryEntity(
                id = "legacy-${item.getLong("id")}",
                horseId = null,
                horseName = item.optString("horse"),
                category = item.getString("type"),
                note = item.optString("note"),
                occurredAtText = item.optString("date")
            )
        }

        database.withTransaction {
            imported.forEach { database.activityEntryDao().upsert(it) }
        }

        check(preferences.edit().putBoolean(MIGRATION_MARKER, true).commit()) {
            "Nie udało się potwierdzić migracji dziennika. Stare wpisy pozostają zachowane."
        }
    }
}
