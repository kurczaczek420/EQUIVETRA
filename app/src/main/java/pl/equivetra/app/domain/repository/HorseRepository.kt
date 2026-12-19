package pl.equivetra.app.domain.repository

import pl.equivetra.app.domain.model.HorseProfile

/** Persistence boundary. Implementations belong in the data layer. */
interface HorseRepository {
    suspend fun getAll(): List<HorseProfile>
    suspend fun getById(id: String): HorseProfile?
    suspend fun save(profile: HorseProfile)
    suspend fun delete(id: String)
}
