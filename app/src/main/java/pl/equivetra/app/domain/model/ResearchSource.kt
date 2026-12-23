package pl.equivetra.app.domain.model
data class ResearchSource(val id: String, val title: String, val url: String, val snippet: String, val publishedDate: String?, val relevanceScore: Double?, val retrievedAtEpochMillis: Long)
