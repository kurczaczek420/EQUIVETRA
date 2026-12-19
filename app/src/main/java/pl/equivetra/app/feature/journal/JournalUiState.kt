package pl.equivetra.app.feature.journal

import pl.equivetra.app.domain.model.ActivityEntry

data class JournalUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val entries: List<ActivityEntry> = emptyList(),
    val errorMessage: String? = null
)
