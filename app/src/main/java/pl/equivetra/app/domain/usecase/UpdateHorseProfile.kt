package pl.equivetra.app.domain.usecase

import pl.equivetra.app.domain.model.HorseProfile
import pl.equivetra.app.domain.repository.HorseRepository
import java.time.Instant

/** Updates only a profile explicitly selected and edited by the user. */
class UpdateHorseProfile(
    private val repository: HorseRepository,
    private val clock: () -> Instant = { Instant.now() }
) {
    suspend operator fun invoke(id: String, name: String, breed: String?, notes: String?): HorseProfile {
        val normalizedName = name.trim()
        require(normalizedName.isNotEmpty()) { "Imię konia jest wymagane." }
        val current = repository.getById(id) ?: error("Nie znaleziono profilu konia.")
        val updated = current.copy(
            name = normalizedName,
            breed = breed?.trim()?.takeIf(String::isNotEmpty),
            notes = notes?.trim()?.takeIf(String::isNotEmpty),
            updatedAt = clock()
        )
        repository.save(updated)
        return updated
    }
}
