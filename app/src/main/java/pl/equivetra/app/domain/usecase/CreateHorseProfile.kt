package pl.equivetra.app.domain.usecase

import pl.equivetra.app.domain.model.HorseProfile
import pl.equivetra.app.domain.repository.HorseRepository
import java.time.Instant
import java.util.UUID

/**
 * Creates a profile only when called after a user's explicit save action.
 * No sample records are generated at startup.
 */
class CreateHorseProfile(
    private val repository: HorseRepository,
    private val clock: () -> Instant = { Instant.now() },
    private val newId: () -> String = { UUID.randomUUID().toString() }
) {
    suspend operator fun invoke(
        name: String,
        breed: String? = null,
        notes: String? = null
    ): HorseProfile {
        val normalizedName = name.trim()
        require(normalizedName.isNotEmpty()) { "Imię konia jest wymagane." }

        val now = clock()
        val profile = HorseProfile(
            id = newId(),
            name = normalizedName,
            breed = breed?.trim()?.takeIf { it.isNotEmpty() },
            notes = notes?.trim()?.takeIf { it.isNotEmpty() },
            createdAt = now,
            updatedAt = now
        )
        repository.save(profile)
        return profile
    }
}
