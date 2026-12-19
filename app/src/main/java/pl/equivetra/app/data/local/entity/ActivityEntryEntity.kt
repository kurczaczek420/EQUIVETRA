package pl.equivetra.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** A journal record keeps the horse name snapshot even if its horse profile is later deleted. */
@Entity(tableName = "activity_entries", indices = [Index("horseId"), Index("occurredAtText")])
data class ActivityEntryEntity(
    @PrimaryKey val id: String,
    val horseId: String?,
    val horseName: String,
    val category: String,
    val note: String,
    /** Stored as entered/imported (ISO date for new records); no guessed timestamps. */
    val occurredAtText: String
)
