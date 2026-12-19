package pl.equivetra.app.data.repository

import pl.equivetra.app.data.local.dao.TrainingSessionDao
import pl.equivetra.app.data.local.entity.TrainingSessionEntity
import pl.equivetra.app.domain.model.TrainingSession
import pl.equivetra.app.domain.repository.TrainingRepository
import java.time.Instant

class RoomTrainingRepository(private val dao: TrainingSessionDao) : TrainingRepository {
    override suspend fun getForHorse(horseId: String): List<TrainingSession> =
        dao.getForHorse(horseId).map(TrainingSessionEntity::toDomain)

    override suspend fun save(session: TrainingSession) = dao.upsert(session.toEntity())
    override suspend fun delete(id: String) = dao.deleteById(id)
}

private fun TrainingSessionEntity.toDomain() = TrainingSession(
    id = id,
    horseId = horseId,
    riderId = riderId,
    occurredAt = Instant.ofEpochMilli(occurredAtEpochMillis),
    durationMinutes = durationMinutes,
    discipline = discipline,
    intensity = intensity,
    objectives = objectives,
    notes = notes
)

private fun TrainingSession.toEntity() = TrainingSessionEntity(
    id = id,
    horseId = horseId,
    riderId = riderId,
    occurredAtEpochMillis = occurredAt.toEpochMilli(),
    durationMinutes = durationMinutes,
    discipline = discipline,
    intensity = intensity,
    objectives = objectives,
    notes = notes
)
