package pl.equivetra.app.domain.model

data class ActivityEntry(
    val id: String,
    val horseId: String?,
    val horseName: String,
    val category: String,
    val note: String,
    val occurredAtText: String
)
