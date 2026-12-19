package pl.equivetra.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "horses")
data class HorseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val breed: String?,
    val birthDateIso: String?,
    val sex: String?,
    val heightCm: Int?,
    val colour: String?,
    val notes: String?,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
)
