package pl.equivetra.app.domain.model

import java.time.Instant

data class RiderProfile(
    val id: String,
    val displayName: String,
    val experienceLevel: String? = null,
    val goals: List<String> = emptyList(),
    val createdAt: Instant,
    val updatedAt: Instant
)
