package pl.equivetra.app.feature.rider

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pl.equivetra.app.domain.model.RiderProfile
import pl.equivetra.app.domain.repository.RiderRepository
import java.time.Instant
import java.util.UUID

class RiderViewModel(private val repository: RiderRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(RiderUiState())
    val uiState: StateFlow<RiderUiState> = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            runCatching { repository.getCurrent() }
                .onSuccess { _uiState.value = RiderUiState(isLoading = false, profile = it) }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Nie udało się odczytać profilu jeźdźca."
                    )
                }
        }
    }

    fun save(displayName: String) {
        val normalized = displayName.trim()
        if (normalized.isEmpty() || _uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
            try {
                val previous = repository.getCurrent()
                val now = Instant.now()
                repository.save(
                    RiderProfile(
                        id = previous?.id ?: UUID.randomUUID().toString(),
                        displayName = normalized,
                        experienceLevel = previous?.experienceLevel,
                        goals = previous?.goals ?: emptyList(),
                        createdAt = previous?.createdAt ?: now,
                        updatedAt = now
                    )
                )
                _uiState.value = RiderUiState(isLoading = false, profile = repository.getCurrent())
            } catch (error: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = error.message ?: "Nie udało się zapisać profilu jeźdźca."
                )
            }
        }
    }
}
