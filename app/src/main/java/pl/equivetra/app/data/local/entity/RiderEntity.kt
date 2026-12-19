package pl.equivetra.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rider_profiles")
data class RiderEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val experienceLevel: String?,
    val goals: List<String>,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
)
