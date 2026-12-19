package pl.equivetra.app.domain.repository

import pl.equivetra.app.domain.model.RiderProfile

interface RiderRepository {
    suspend fun getCurrent(): RiderProfile?
    suspend fun save(profile: RiderProfile)
    suspend fun delete()
}
