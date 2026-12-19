package pl.equivetra.app.data.repository

import pl.equivetra.app.data.local.dao.HorseDao
import pl.equivetra.app.data.local.entity.HorseEntity
import pl.equivetra.app.domain.model.HorseProfile
import pl.equivetra.app.domain.repository.HorseRepository
import java.time.Instant
import java.time.LocalDate

class RoomHorseRepository(private val dao: HorseDao) : HorseRepository {
    override suspend fun getAll(): List<HorseProfile> = dao.getAll().map(HorseEntity::toDomain)
    override suspend fun getById(id: String): HorseProfile? = dao.getById(id)?.toDomain()
    override suspend fun save(profile: HorseProfile) = dao.upsert(profile.toEntity())
    override suspend fun delete(id: String) = dao.deleteById(id)
}

private fun HorseEntity.toDomain() = HorseProfile(
    id = id,
    name = name,
    breed = breed,
    birthDate = birthDateIso?.let(LocalDate::parse),
    sex = sex,
    heightCm = heightCm,
    colour = colour,
    notes = notes,
    createdAt = Instant.ofEpochMilli(createdAtEpochMillis),
    updatedAt = Instant.ofEpochMilli(updatedAtEpochMillis)
)

private fun HorseProfile.toEntity() = HorseEntity(
    id = id,
    name = name,
    breed = breed,
    birthDateIso = birthDate?.toString(),
    sex = sex,
    heightCm = heightCm,
    colour = colour,
    notes = notes,
    createdAtEpochMillis = createdAt.toEpochMilli(),
    updatedAtEpochMillis = updatedAt.toEpochMilli()
)
