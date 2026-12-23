package pl.equivetra.app.domain.repository
import pl.equivetra.app.domain.model.ResearchSource
interface ResearchSourceRepository {
 suspend fun getAll(): List<ResearchSource>
 suspend fun save(source: ResearchSource)
 suspend fun delete(id: String)
}
