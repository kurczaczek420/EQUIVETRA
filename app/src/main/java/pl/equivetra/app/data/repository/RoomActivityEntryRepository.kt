package pl.equivetra.app.data.repository

import pl.equivetra.app.data.local.dao.ActivityEntryDao
import pl.equivetra.app.data.local.entity.ActivityEntryEntity
import pl.equivetra.app.domain.model.ActivityEntry
import pl.equivetra.app.domain.repository.ActivityEntryRepository

class RoomActivityEntryRepository(private val dao: ActivityEntryDao) : ActivityEntryRepository {
    override suspend fun getAll(): List<ActivityEntry> = dao.getAll().map {
        ActivityEntry(it.id, it.horseId, it.horseName, it.category, it.note, it.occurredAtText)
    }

    override suspend fun save(entry: ActivityEntry) {
        dao.upsert(
            ActivityEntryEntity(
                id = entry.id,
                horseId = entry.horseId,
                horseName = entry.horseName,
                category = entry.category,
                note = entry.note,
                occurredAtText = entry.occurredAtText
            )
        )
    }

    override suspend fun delete(id: String) = dao.deleteById(id)
}
