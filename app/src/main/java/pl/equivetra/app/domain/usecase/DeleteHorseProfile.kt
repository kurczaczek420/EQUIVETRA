package pl.equivetra.app.domain.usecase

import pl.equivetra.app.domain.repository.HorseRepository

/** Deletes a profile only after an explicit user action in the UI. */
class DeleteHorseProfile(private val repository: HorseRepository) {
    suspend operator fun invoke(id: String) {
        require(id.isNotBlank()) { "Nieprawidłowy identyfikator profilu." }
        repository.delete(id)
    }
}
