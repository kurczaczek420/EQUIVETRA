package pl.equivetra.app.feature.rider

import pl.equivetra.app.domain.model.RiderProfile

data class RiderUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val profile: RiderProfile? = null,
    val errorMessage: String? = null
)
