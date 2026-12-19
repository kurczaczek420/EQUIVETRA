package pl.equivetra.app.domain.model
data class CareRecord(
 val id: String, val horseId: String, val recordType: String, val title: String,
 val occurredAtEpochMillis: Long, val provider: String? = null,
 val nextDueAtEpochMillis: Long? = null, val notes: String? = null
)