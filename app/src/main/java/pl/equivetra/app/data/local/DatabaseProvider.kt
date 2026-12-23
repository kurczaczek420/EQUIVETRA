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

    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("""CREATE TABLE IF NOT EXISTS care_records (
                id TEXT NOT NULL PRIMARY KEY, horseId TEXT NOT NULL, recordType TEXT NOT NULL,
                title TEXT NOT NULL, occurredAtEpochMillis INTEGER NOT NULL, provider TEXT,
                nextDueAtEpochMillis INTEGER, notes TEXT
            )""")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_care_records_horseId ON care_records(horseId)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_care_records_occurredAtEpochMillis ON care_records(occurredAtEpochMillis)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_care_records_nextDueAtEpochMillis ON care_records(nextDueAtEpochMillis)")
        }
    }

    private val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("""CREATE TABLE IF NOT EXISTS research_sources (
                id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, url TEXT NOT NULL,
                domain TEXT, summary TEXT NOT NULL, retrievedAtEpochMillis INTEGER NOT NULL,
                createdAtEpochMillis INTEGER NOT NULL
            )""")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_research_sources_createdAtEpochMillis ON research_sources(createdAtEpochMillis)")
        }
    }

    private val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("""CREATE TABLE IF NOT EXISTS knowledge_sources (
                id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, url TEXT NOT NULL,
                publisher TEXT NOT NULL, sourceType TEXT NOT NULL, publicationDate TEXT,
                reviewedAtEpochMillis INTEGER NOT NULL, accessedAtEpochMillis INTEGER NOT NULL,
                language TEXT NOT NULL, authorityTier TEXT NOT NULL, scopeNotes TEXT NOT NULL
            )""")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_knowledge_sources_authorityTier ON knowledge_sources(authorityTier)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_knowledge_sources_reviewedAtEpochMillis ON knowledge_sources(reviewedAtEpochMillis)")
            db.execSQL("""CREATE TABLE IF NOT EXISTS knowledge_rules (
                id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, domain TEXT NOT NULL,
                discipline TEXT, goalTags TEXT NOT NULL, horseFactors TEXT NOT NULL,
                riderFactors TEXT NOT NULL, environmentFactors TEXT NOT NULL,
                contraindicationTags TEXT NOT NULL, guidance TEXT NOT NULL,
                sourceIds TEXT NOT NULL, confidenceScore REAL NOT NULL,
                reviewState TEXT NOT NULL, updatedAtEpochMillis INTEGER NOT NULL
            )""")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_knowledge_rules_domain ON knowledge_rules(domain)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_knowledge_rules_reviewState ON knowledge_rules(reviewState)")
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
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                .build()
                .also { instance = it }
        }
}
