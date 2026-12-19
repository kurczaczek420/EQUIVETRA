package pl.equivetra.app.feature.training

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pl.equivetra.app.domain.model.TrainingSession
import pl.equivetra.app.domain.repository.TrainingRepository
import java.time.Instant
import java.util.UUID

class TrainingViewModel(private val repository: TrainingRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(TrainingUiState())
    val uiState: StateFlow<TrainingUiState> = _uiState.asStateFlow()

    fun refresh(horseIds: List<String>) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            runCatching { horseIds.distinct().flatMap { repository.getForHorse(it) }.sortedByDescending { it.occurredAt } }
                .onSuccess { _uiState.value = _uiState.value.copy(isLoading = false, sessions = it) }
                .onFailure {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = "Nie udało się odczytać treningów.")
                }
        }
    }

    fun create(
        horseId: String,
        riderId: String,
        durationMinutes: Int?,
        discipline: String?,
        intensity: String?,
        objectives: List<String>,
        notes: String?
    ) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
            try {
                repository.save(
                    TrainingSession(
                        id = UUID.randomUUID().toString(),
                        horseId = horseId,
                        riderId = riderId,
                        occurredAt = Instant.now(),
                        durationMinutes = durationMinutes,
                        discipline = discipline?.trim()?.ifBlank { null },
                        intensity = intensity?.trim()?.ifBlank { null },
                        objectives = objectives.map(String::trim).filter(String::isNotBlank),
                        notes = notes?.trim()?.ifBlank { null }
                    )
                )
                _uiState.value = TrainingUiState(
                    sessions = _uiState.value.sessions + repository.getForHorse(horseId)
                        .filter { it.id !in _uiState.value.sessions.map(TrainingSession::id) }
                )
                refreshAfterSave()
            } catch (error: Exception) {
                _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = error.message ?: "Nie udało się zapisać treningu.")
            }
        }
    }

    private fun refreshAfterSave() {
        // The screen triggers a full refresh after observing the saved state.
        _uiState.value = _uiState.value.copy(isSaving = false)
    }

    fun delete(id: String, horseIds: List<String>) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
            try {
                repository.delete(id)
                refresh(horseIds)
            } catch (error: Exception) {
                _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = error.message ?: "Nie udało się usunąć treningu.")
            }
        }
    }
}
