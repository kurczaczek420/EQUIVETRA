package pl.equivetra.app.data.repository

import pl.equivetra.app.data.local.dao.RiderDao
import pl.equivetra.app.data.local.entity.RiderEntity
import pl.equivetra.app.domain.model.RiderProfile
import pl.equivetra.app.domain.repository.RiderRepository
import java.time.Instant

class RoomRiderRepository(private val dao: RiderDao) : RiderRepository {
    override suspend fun getCurrent(): RiderProfile? = dao.getCurrent()?.toDomain()
    override suspend fun save(profile: RiderProfile) = dao.upsert(profile.toEntity())
    override suspend fun delete() = dao.deleteAll()
}

private fun RiderEntity.toDomain() = RiderProfile(
    id = id,
    displayName = displayName,
    experienceLevel = experienceLevel,
    goals = goals,
    createdAt = Instant.ofEpochMilli(createdAtEpochMillis),
    updatedAt = Instant.ofEpochMilli(updatedAtEpochMillis)
)

private fun RiderProfile.toEntity() = RiderEntity(
    id = id,
    displayName = displayName,
    experienceLevel = experienceLevel,
    goals = goals,
    createdAtEpochMillis = createdAt.toEpochMilli(),
    updatedAtEpochMillis = updatedAt.toEpochMilli()
)
