package pl.equivetra.app.data.local.entity
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
@Entity(tableName = "research_sources", indices = [Index(value = ["url"], unique = true), Index("retrievedAtEpochMillis")])
data class ResearchSourceEntity(@PrimaryKey val id: String, val title: String, val url: String, val snippet: String, val publishedDate: String?, val relevanceScore: Double?, val retrievedAtEpochMillis: Long)
