package pl.equivetra.app.data.local.entity
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
@Entity(tableName = "knowledge_rules", indices = [Index("domain"), Index("reviewState")])
data class KnowledgeRuleEntity(
 @PrimaryKey val id: String, val title: String, val domain: String, val discipline: String?,
 val goalTags: List<String>, val horseFactors: List<String>, val riderFactors: List<String>,
 val environmentFactors: List<String>, val contraindicationTags: List<String>, val guidance: String,
 val sourceIds: List<String>, val confidenceScore: Double, val reviewState: String, val updatedAtEpochMillis: Long
)
