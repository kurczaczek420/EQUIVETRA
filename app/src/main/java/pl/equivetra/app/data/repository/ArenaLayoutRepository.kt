package pl.equivetra.app.data.repository

import pl.equivetra.app.data.local.dao.ArenaLayoutDao
import pl.equivetra.app.data.local.entity.ArenaLayoutEntity
import pl.equivetra.app.domain.model.ArenaLayout
import pl.equivetra.app.domain.validation.ArenaLayoutValidator

/** Offline-first persistence for user-authored arena plans. */
class ArenaLayoutRepository(private val dao: ArenaLayoutDao) {
    suspend fun getAll(): List<ArenaLayout> = dao.getAll().map(ArenaLayoutEntity::toDomain)

    suspend fun getById(id: String): ArenaLayout? = dao.getById(id)?.toDomain()

    suspend fun save(layout: ArenaLayout) {
        val validation = ArenaLayoutValidator.validate(layout)
        require(validation.valid) { validation.errors.joinToString(" ") }
        dao.upsert(layout.toEntity())
    }

    suspend fun delete(id: String) = dao.deleteById(id)
}

private fun ArenaLayoutEntity.toDomain() = ArenaLayout(
    id = id,
    name = name,
    widthCm = widthCm,
    lengthCm = lengthCm,
    obstacles = obstacles
)

private fun ArenaLayout.toEntity() = ArenaLayoutEntity(
    id = id,
    name = name,
    widthCm = widthCm,
    lengthCm = lengthCm,
    obstacles = obstacles,
    updatedAtEpochMillis = System.currentTimeMillis()
)
