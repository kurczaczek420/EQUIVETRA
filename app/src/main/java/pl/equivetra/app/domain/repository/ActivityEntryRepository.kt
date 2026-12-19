package pl.equivetra.app.domain.repository

import pl.equivetra.app.domain.model.ActivityEntry

interface ActivityEntryRepository {
    suspend fun getAll(): List<ActivityEntry>
    suspend fun save(entry: ActivityEntry)
    suspend fun delete(id: String)
}
