package pl.equivetra.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "research_sources", indices = [Index(value = ["createdAtEpochMillis"])])
data class ResearchSourceEntity(
    @PrimaryKey val id: String,
    val title: String,
    val url: String,
    val domain: String?,
    val summary: String,
    val retrievedAtEpochMillis: Long,
    val createdAtEpochMillis: Long
)
