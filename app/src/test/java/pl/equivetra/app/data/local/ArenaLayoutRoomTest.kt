package pl.equivetra.app.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlinx.coroutines.runBlocking
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import pl.equivetra.app.data.local.entity.ArenaLayoutEntity
import pl.equivetra.app.domain.model.ArenaObstacle
import pl.equivetra.app.domain.model.ObstacleKind

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class ArenaLayoutRoomTest {
    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext<Context>(), EquiVetraDatabase::class.java
    ).allowMainThreadQueries().build()

    @After fun closeDatabase() = database.close()

    @Test
    fun persistsReadsAndDeletesLayoutUsingRoomConverter() = runBlocking {
        val obstacle = ArenaObstacle("o1", ObstacleKind.CAVALETTI, 0.4, 0.6, 37.0, 250, 40, 25, "Cavaletti")
        val layout = ArenaLayoutEntity("l1", "Plac", 2000, 4000, listOf(obstacle), 1234L)
        val dao = database.arenaLayoutDao()
        dao.upsert(layout)
        assertEquals(layout, dao.getById("l1"))
        assertEquals(listOf(layout), dao.getAll())
        dao.deleteById("l1")
        assertNull(dao.getById("l1"))
    }

    @Test
    fun obstacleConverterRoundTripsNullableHeight() {
        val source = listOf(
            ArenaObstacle("a", ObstacleKind.OXER, 0.5, 0.5, 90.0, 300, 180, null, "Oxer"),
            ArenaObstacle("b", ObstacleKind.GROUND_POLE, 0.2, 0.8, 0.0, 250, 12, 0, "Drąg")
        )
        val converter = Converters()
        assertEquals(source, converter.toArenaObstacles(converter.fromArenaObstacles(source)))
    }

    @Test
    fun migrationFiveToSixAddsArenaTableAndPreservesLegacyRows() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val helper = androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory().create(
            androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(null)
                .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(5) {
                    override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE legacy_records (id TEXT NOT NULL PRIMARY KEY, value TEXT NOT NULL)")
                        db.execSQL("INSERT INTO legacy_records VALUES ('legacy-1', 'preserve-me')")
                    }
                    override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                }).build()
        )
        try {
            val sqlite = helper.writableDatabase
            DatabaseProvider.MIGRATION_5_6.migrate(sqlite)
            sqlite.query("SELECT value FROM legacy_records WHERE id='legacy-1'").use { cursor ->
                assertEquals(true, cursor.moveToFirst())
                assertEquals("preserve-me", cursor.getString(0))
            }
            sqlite.query("PRAGMA table_info(arena_layouts)").use { cursor ->
                assertEquals(true, cursor.moveToFirst())
            }
            sqlite.query("SELECT name FROM sqlite_master WHERE type='index' AND name='index_arena_layouts_name'").use { cursor ->
                assertEquals(true, cursor.moveToFirst())
            }
        } finally {
            helper.close()
        }
    }

    @Test
    fun migrationChainIsExplicitAndContinuous() {
        assertEquals(listOf(1 to 2, 2 to 3, 3 to 4, 4 to 5, 5 to 6),
            DatabaseProvider.ALL_MIGRATIONS.map { it.startVersion to it.endVersion })
    }
}
