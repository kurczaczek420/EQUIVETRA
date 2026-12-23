package pl.equivetra.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import pl.equivetra.app.domain.model.ArenaObstacle

@Entity(
    tableName = "arena_layouts",
    indices = [Index("name"), Index("updatedAtEpochMillis")]
)
data class ArenaLayoutEntity(
    @PrimaryKey val id: String,
    val name: String,
    val widthCm: Int,
    val lengthCm: Int,
    val obstacles: List<ArenaObstacle>,
    val updatedAtEpochMillis: Long
)
