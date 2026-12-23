package pl.equivetra.app.data.repository
import pl.equivetra.app.data.local.dao.ResearchSourceDao
import pl.equivetra.app.data.local.entity.ResearchSourceEntity
import pl.equivetra.app.domain.model.ResearchSource
import pl.equivetra.app.domain.repository.ResearchSourceRepository
class RoomResearchSourceRepository(private val dao: ResearchSourceDao) : ResearchSourceRepository {
 override suspend fun getAll() = dao.getAll().map { ResearchSource(it.id,it.title,it.url,it.snippet,it.publishedDate,it.relevanceScore,it.retrievedAtEpochMillis) }
 override suspend fun save(source: ResearchSource) { dao.upsert(ResearchSourceEntity(source.id,source.title,source.url,source.snippet,source.publishedDate,source.relevanceScore,source.retrievedAtEpochMillis)) }
 override suspend fun delete(id: String) { dao.deleteById(id) }
}
