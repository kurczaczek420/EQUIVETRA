package pl.equivetra.app.domain.model

import java.time.Instant

data class TrainingSession(
    val id: String,
    val horseId: String,
    val riderId: String,
    val occurredAt: Instant,
    val durationMinutes: Int? = null,
    val discipline: String? = null,
    val intensity: String? = null,
    val objectives: List<String> = emptyList(),
    val notes: String? = null
)
