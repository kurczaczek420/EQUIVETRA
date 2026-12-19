package pl.equivetra.app.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Creates a local database and preserves existing version-1 records during upgrades. */
object DatabaseProvider {
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """CREATE TABLE IF NOT EXISTS activity_entries (
                    id TEXT NOT NULL PRIMARY KEY,
                    horseId TEXT,
                    horseName TEXT NOT NULL,
                    category TEXT NOT NULL,
                    note TEXT NOT NULL,
                    occurredAtText TEXT NOT NULL
                )"""
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS index_activity_entries_horseId ON activity_entries(horseId)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_activity_entries_occurredAtText ON activity_entries(occurredAtText)")
        }
    }

    @Volatile
    private var instance: EquiVetraDatabase? = null

    fun get(context: Context): EquiVetraDatabase =
        instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                EquiVetraDatabase::class.java,
                "equivetra.db"
            )
                .addMigrations(MIGRATION_1_2)
                .build()
                .also { instance = it }
        }
}
