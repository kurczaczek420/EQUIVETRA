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
            seedKnowledge(db)
        }
    }

    private fun seedKnowledge(db: SupportSQLiteDatabase) {
            val now = System.currentTimeMillis()
            db.execSQL(
                "INSERT OR IGNORE INTO knowledge_sources VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                arrayOf("bhs-fitness-programme", "Developing a fitness programme", "https://www.bhs.org.uk/horse-care-and-welfare/health-care-management/horse-health/horse-fitness/developing-a-fitness-programme/", "British Horse Society", "ORGANIZATION_GUIDANCE", null, now, now, "en", "TIER_2", "Individual planning, fitness, age, prior condition, progression, recovery and variety.")
            )
            db.execSQL(
                "INSERT OR IGNORE INTO knowledge_sources VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                arrayOf("bhs-implementing-fitness", "Implementing a fitness programme", "https://www.bhs.org.uk/horse-care-and-welfare/health-care-management/horse-health/horse-fitness/implementing-a-fitness-programme/", "British Horse Society", "ORGANIZATION_GUIDANCE", null, now, now, "en", "TIER_2", "General guidance on gradual progression, warm-up, cool-down, footing, breaks and monitoring.")
            )
            db.execSQL(
                "INSERT OR IGNORE INTO knowledge_sources VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                arrayOf("eu-equine-welfare-guide", "Guide to good animal welfare practice for the keeping, care, training and use of horses", "https://food.ec.europa.eu/system/files/2022-07/aw_platform_plat-conc_guide_equidae_en.pdf", "European Commission Animal Welfare Platform", "PUBLIC_GUIDANCE", null, now, now, "en", "TIER_1", "European good-practice guidance; interpret within the stated scope and context.")
            )
            db.execSQL(
                "INSERT OR IGNORE INTO knowledge_sources VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                arrayOf("iahaio-equine-guidelines", "International guidelines on care, training and welfare requirements for equines in equine-assisted services", "https://iahaio.org/iahaio-international-guidelines-on-care-training-and-welfare-requirements-for-equines-in-equine-assisted-services/", "IAHAIO", "PROFESSIONAL_GUIDANCE", null, now, now, "en", "TIER_2", "Specific to equine-assisted services; do not generalize to all sport contexts without review.")
            )
            db.execSQL(
                "INSERT OR IGNORE INTO knowledge_rules VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                arrayOf("individual-progression", "Indywidualne i stopniowe zwiększanie obciążenia", "FITNESS", null, "[\"fitness\",\"progression\"]", "[\"current_fitness\",\"age\",\"time_off\"]", "[\"rider_fitness\"]", "[\"footing\",\"weather\"]", "[\"pain\",\"lameness\",\"injury_rehabilitation\"]", "Dostosuj obciążenie do aktualnej kondycji konia i jeźdźca. Zmieniaj częstotliwość, intensywność lub czas stopniowo, nie zwiększaj kilku parametrów naraz. Zapewnij regenerację. To ogólna zasada, nie indywidualna recepta treningowa.", "[\"bhs-fitness-programme\"]", 0.88, "VERIFIED", now)
            )
            db.execSQL(
                "INSERT OR IGNORE INTO knowledge_rules VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                arrayOf("warmup-cooldown", "Rozgrzewka i schłodzenie", "SESSION_STRUCTURE", null, "[\"warmup\",\"cooldown\"]", "[\"current_fitness\"]", "[]", "[\"weather\",\"footing\"]", "[\"pain\",\"lameness\",\"distress\"]", "Uwzględnij stopniową rozgrzewkę, przerwy i schłodzenie. Obserwuj oddech, zmęczenie i jakość ruchu; przerwij wysiłek przy pogorszeniu stanu lub niepokoju. Dostosuj przebieg do dnia i warunków.", "[\"bhs-implementing-fitness\"]", 0.86, "VERIFIED", now)
            )
            db.execSQL(
                "INSERT OR IGNORE INTO knowledge_rules VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                arrayOf("age-capacity", "Dostosowanie do wieku i możliwości", "WELFARE", null, "[\"individualization\"]", "[\"age\",\"development\",\"health_status\"]", "[]", "[]", "[\"pain\",\"lameness\",\"injury_rehabilitation\"]", "Dobieraj metody szkolenia do wieku, rozwoju oraz fizycznych i psychicznych możliwości konia. Wątpliwości zdrowotne wymagają oceny specjalisty.", "[\"eu-equine-welfare-guide\"]", 0.90, "NEEDS_REVIEW", now)
            )
            db.execSQL(
                "INSERT OR IGNORE INTO knowledge_rules VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                arrayOf("learning-welfare", "Uczenie z poszanowaniem dobrostanu", "LEARNING", null, "[\"learning\",\"behavior\"]", "[\"temperament\",\"sensory_capacity\",\"stress_signals\"]", "[\"handling_skill\"]", "[\"environment_stress\"]", "[\"fear_response\",\"distress\",\"pain\"]", "Metody szkolenia powinny uwzględniać sposób uczenia się koni oraz ich stan emocjonalny i fizyczny. Przy oznakach silnego stresu dostosuj lub przerwij podejście. Zakres źródła IAHAIO dotyczy usług z udziałem koni i wymaga ostrożnego stosowania poza tym obszarem.", "[\"iahaio-equine-guidelines\"]", 0.78, "NEEDS_REVIEW", now)
            )
    }

    internal val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("""CREATE TABLE IF NOT EXISTS arena_layouts (
                id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL,
                widthCm INTEGER NOT NULL, lengthCm INTEGER NOT NULL,
                obstacles TEXT NOT NULL, updatedAtEpochMillis INTEGER NOT NULL
            )""")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_arena_layouts_name ON arena_layouts(name)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_arena_layouts_updatedAtEpochMillis ON arena_layouts(updatedAtEpochMillis)")
        }
    }

    private val KNOWLEDGE_BOOTSTRAP = object : androidx.room.RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            seedKnowledge(db)
        }
    }

    internal val ALL_MIGRATIONS = listOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)

    @Volatile
    private var instance: EquiVetraDatabase? = null

    fun get(context: Context): EquiVetraDatabase =
        instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                EquiVetraDatabase::class.java,
                "equivetra.db"
            )
                .addMigrations(*ALL_MIGRATIONS.toTypedArray())
                .addCallback(KNOWLEDGE_BOOTSTRAP)
                .build()
                .also { instance = it }
        }
}
