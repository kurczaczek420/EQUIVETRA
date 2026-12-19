package pl.equivetra.app.feature.care
import pl.equivetra.app.domain.model.CareRecord
data class CareUiState(val isLoading: Boolean = false, val isSaving: Boolean = false, val records: List<CareRecord> = emptyList(), val errorMessage: String? = null)