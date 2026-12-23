package pl.equivetra.app.data.local.entity
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
@Entity(tableName = "knowledge_sources", indices = [Index("authorityTier"), Index("reviewedAtEpochMillis")])
data class KnowledgeSourceEntity(
 @PrimaryKey val id: String, val title: String, val url: String, val publisher: String,
 val sourceType: String, val publicationDate: String?, val reviewedAtEpochMillis: Long,
 val accessedAtEpochMillis: Long, val language: String, val authorityTier: String, val scopeNotes: String
)
