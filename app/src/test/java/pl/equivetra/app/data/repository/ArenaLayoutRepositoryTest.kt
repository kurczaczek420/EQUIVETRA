package pl.equivetra.app.data.repository

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.fail
import org.junit.Test
import pl.equivetra.app.data.local.dao.ArenaLayoutDao
import pl.equivetra.app.data.local.entity.ArenaLayoutEntity
import pl.equivetra.app.domain.model.ArenaLayout
import pl.equivetra.app.domain.model.ArenaObstacle
import pl.equivetra.app.domain.model.ObstacleKind

class ArenaLayoutRepositoryTest {
    @Test
    fun saveAndReadMapsTheCompleteLayoutThroughDaoContract() = runBlocking {
        val dao = InMemoryArenaLayoutDao()
        val repository = ArenaLayoutRepository(dao)
        val obstacle = ArenaObstacle(
            id = "pole-1", kind = ObstacleKind.GROUND_POLE,
            centerXRatio = 0.5, centerYRatio = 0.5, rotationDegrees = 0.0,
            widthCm = 300, depthCm = 12, label = "Drąg"
        )
        val layout = ArenaLayout("layout-1", "Plac A", 2000, 4000, listOf(obstacle))

        repository.save(layout)

        assertEquals(layout, repository.getById("layout-1"))
        assertEquals(listOf(layout), repository.getAll())
    }

    @Test
    fun invalidLayoutIsRejectedBeforeDaoWrite() = runBlocking {
        val dao = InMemoryArenaLayoutDao()
        val repository = ArenaLayoutRepository(dao)

        try {
            repository.save(ArenaLayout("invalid", "Plac", 0, 4000))
            fail("Invalid dimensions should be rejected.")
        } catch (_: IllegalArgumentException) {
            assertFalse(dao.getAll().isNotEmpty())
        }
    }

    private class InMemoryArenaLayoutDao : ArenaLayoutDao {
        private val rows = linkedMapOf<String, ArenaLayoutEntity>()

        override suspend fun getAll(): List<ArenaLayoutEntity> =
            rows.values.sortedWith(compareByDescending<ArenaLayoutEntity> { it.updatedAtEpochMillis }.thenBy { it.name.lowercase() })

        override suspend fun getById(id: String): ArenaLayoutEntity? = rows[id]

        override suspend fun upsert(layout: ArenaLayoutEntity) {
            rows[layout.id] = layout
        }

        override suspend fun deleteById(id: String) {
            rows.remove(id)
        }
    }
}
