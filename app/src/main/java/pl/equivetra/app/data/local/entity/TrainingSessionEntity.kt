package pl.equivetra.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "training_sessions",
    indices = [Index("horseId"), Index("riderId"), Index("occurredAtEpochMillis")]
)
data class TrainingSessionEntity(
    @PrimaryKey val id: String,
    val horseId: String,
    val riderId: String,
    val occurredAtEpochMillis: Long,
    val durationMinutes: Int?,
    val discipline: String?,
    val intensity: String?,
    val objectives: List<String>,
    val notes: String?
)
