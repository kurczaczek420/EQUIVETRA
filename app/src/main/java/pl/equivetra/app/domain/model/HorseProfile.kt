package pl.equivetra.app.domain.model

import java.time.Instant
import java.time.LocalDate

/**
 * Horse data is created from explicit user input. This model contains no
 * demo defaults and must never be instantiated as a bundled sample record.
 */
data class HorseProfile(
    val id: String,
    val name: String,
    val breed: String? = null,
    val birthDate: LocalDate? = null,
    val sex: String? = null,
    val heightCm: Int? = null,
    val colour: String? = null,
    val notes: String? = null,
    val createdAt: Instant,
    val updatedAt: Instant
)
