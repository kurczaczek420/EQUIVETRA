package pl.equivetra.app.data.local

import android.content.Context
import androidx.room.withTransaction
import org.json.JSONArray
import pl.equivetra.app.data.local.entity.HorseEntity
import java.time.Instant

/**
 * One-time, idempotent import of horse profiles from the pre-Room MVP.
 * The legacy preference key is intentionally retained after import.
 * Legacy age is preserved as a note; it is never guessed into a birth date.
 */
object LegacyHorseMigration {
    private const val PREFS_NAME = "equivetra"
    private const val MIGRATION_MARKER = "room_horses_migrated_v1"

    suspend fun run(context: Context, database: EquiVetraDatabase) {
        val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (preferences.getBoolean(MIGRATION_MARKER, false)) return

        val raw = preferences.getString("horses", "[]") ?: "[]"
        val json = JSONArray(raw)
        val now = Instant.now().toEpochMilli()
        val imported = (0 until json.length()).map { index ->
            val item = json.getJSONObject(index)
            val legacyId = item.getLong("id")
            val legacyAge = item.optString("age").trim()
            val preservedNotes = legacyAge.takeIf { it.isNotEmpty() }
                ?.let { "Wiek podany w poprzedniej wersji: $it" }

            HorseEntity(
                id = "legacy-$legacyId",
                name = item.getString("name").trim(),
                breed = item.optString("breed").trim().takeIf { it.isNotEmpty() },
                birthDateIso = null,
                sex = null,
                heightCm = null,
                colour = null,
                notes = preservedNotes,
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now
            )
        }

        // Transaction + deterministic IDs make retry safe if the marker write is interrupted.
        database.withTransaction {
            imported.forEach { database.horseDao().upsert(it) }
        }

        check(preferences.edit().putBoolean(MIGRATION_MARKER, true).commit()) {
            "Nie udało się zapisać znacznika migracji. Stare dane pozostają zachowane."
        }
    }
}
