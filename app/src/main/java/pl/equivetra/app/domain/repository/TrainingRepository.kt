package pl.equivetra.app.domain.repository

import pl.equivetra.app.domain.model.TrainingSession

interface TrainingRepository {
    suspend fun getForHorse(horseId: String): List<TrainingSession>
    suspend fun save(session: TrainingSession)
    suspend fun delete(id: String)
}
