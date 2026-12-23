package pl.equivetra.app.data.local
import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
object DatabaseProvider {
 private val MIGRATION_1_2 = object : Migration(1,2) {
  override fun migrate(db: SupportSQLiteDatabase) {
   db.execSQL("""CREATE TABLE IF NOT EXISTS activity_entries (id TEXT NOT NULL PRIMARY KEY, horseId TEXT, horseName TEXT NOT NULL, category TEXT NOT NULL, note TEXT NOT NULL, occurredAtText TEXT NOT NULL)""")
   db.execSQL("CREATE INDEX IF NOT EXISTS index_activity_entries_horseId ON activity_entries(horseId)")
   db.execSQL("CREATE INDEX IF NOT EXISTS index_activity_entries_occurredAtText ON activity_entries(occurredAtText)")
  }
 }
 private val MIGRATION_2_3 = object : Migration(2,3) {
  override fun migrate(db: SupportSQLiteDatabase) {
   db.execSQL("""CREATE TABLE IF NOT EXISTS care_records (id TEXT NOT NULL PRIMARY KEY, horseId TEXT NOT NULL, recordType TEXT NOT NULL, title TEXT NOT NULL, occurredAtEpochMillis INTEGER NOT NULL, provider TEXT, nextDueAtEpochMillis INTEGER, notes TEXT)""")
   db.execSQL("CREATE INDEX IF NOT EXISTS index_care_records_horseId ON care_records(horseId)")
   db.execSQL("CREATE INDEX IF NOT EXISTS index_care_records_occurredAtEpochMillis ON care_records(occurredAtEpochMillis)")
   db.execSQL("CREATE INDEX IF NOT EXISTS index_care_records_nextDueAtEpochMillis ON care_records(nextDueAtEpochMillis)")
  }
 }
 private val MIGRATION_3_4 = object : Migration(3,4) {
  override fun migrate(db: SupportSQLiteDatabase) {
   db.execSQL("""CREATE TABLE IF NOT EXISTS research_sources (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, url TEXT NOT NULL, snippet TEXT NOT NULL, publishedDate TEXT, relevanceScore REAL, retrievedAtEpochMillis INTEGER NOT NULL)""")
   db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_research_sources_url ON research_sources(url)")
   db.execSQL("CREATE INDEX IF NOT EXISTS index_research_sources_retrievedAtEpochMillis ON research_sources(retrievedAtEpochMillis)")
  }
 }
 @Volatile private var instance: EquiVetraDatabase? = null
 fun get(context: Context): EquiVetraDatabase = instance ?: synchronized(this) {
  instance ?: Room.databaseBuilder(context.applicationContext,EquiVetraDatabase::class.java,"equivetra.db")
   .addMigrations(MIGRATION_1_2,MIGRATION_2_3,MIGRATION_3_4).build().also { instance = it }
 }
}
