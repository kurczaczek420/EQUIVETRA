package pl.equivetra.app.data.repository

import pl.equivetra.app.data.local.dao.ResearchSourceDao
import pl.equivetra.app.data.local.entity.ResearchSourceEntity

class ResearchSourceRepository(private val dao: ResearchSourceDao) {
    suspend fun getAll(): List<ResearchSourceEntity> = dao.getAll()
    suspend fun save(source: ResearchSourceEntity) = dao.insert(source)
    suspend fun delete(id: String) = dao.deleteById(id)
}
