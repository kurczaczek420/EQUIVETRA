package pl.equivetra.app.data.local.entity
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
@Entity(tableName = "care_records", indices = [Index("horseId"), Index("occurredAtEpochMillis"), Index("nextDueAtEpochMillis")])
data class CareRecordEntity(
 @PrimaryKey val id: String, val horseId: String, val recordType: String, val title: String,
 val occurredAtEpochMillis: Long, val provider: String?, val nextDueAtEpochMillis: Long?, val notes: String?
)