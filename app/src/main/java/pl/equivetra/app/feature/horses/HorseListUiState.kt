package pl.equivetra.app.feature.horses

import pl.equivetra.app.domain.model.HorseProfile

data class HorseListUiState(
    val isLoading: Boolean = true,
    val horses: List<HorseProfile> = emptyList(),
    val errorMessage: String? = null,
    val isSaving: Boolean = false
)
