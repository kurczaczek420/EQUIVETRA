package pl.equivetra.app.data.local

import android.content.Context
import androidx.room.withTransaction
import pl.equivetra.app.data.local.entity.RiderEntity

/** Imports the former single-name rider setting; blank settings create no profile row. */
object LegacyRiderMigration {
    private const val PREFS_NAME = "equivetra"
    private const val MIGRATION_MARKER = "room_rider_profile_migrated_v1"

    suspend fun run(context: Context, database: EquiVetraDatabase) {
        val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (preferences.getBoolean(MIGRATION_MARKER, false)) return

        val legacyName = preferences.getString("rider", "").orEmpty().trim()
        if (legacyName.isNotEmpty()) {
            val now = System.currentTimeMillis()
            database.withTransaction {
                database.riderDao().upsert(
                    RiderEntity(
                        id = "legacy-local-rider",
                        displayName = legacyName,
                        experienceLevel = null,
                        goals = emptyList(),
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    )
                )
            }
        }

        check(preferences.edit().putBoolean(MIGRATION_MARKER, true).commit()) {
            "Nie udało się potwierdzić migracji profilu jeźdźca. Stara wartość pozostaje zachowana."
        }
    }
}
