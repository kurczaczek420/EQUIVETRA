package pl.equivetra.app.domain.usecase

import pl.equivetra.app.domain.model.HorseProfile
import pl.equivetra.app.domain.repository.HorseRepository

class GetHorseProfiles(private val repository: HorseRepository) {
    suspend operator fun invoke(): List<HorseProfile> = repository.getAll()
}
