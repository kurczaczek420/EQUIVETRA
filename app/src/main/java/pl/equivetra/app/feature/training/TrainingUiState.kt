package pl.equivetra.app.feature.training

import pl.equivetra.app.domain.model.TrainingSession

data class TrainingUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val sessions: List<TrainingSession> = emptyList(),
    val errorMessage: String? = null
)
