package pl.equivetra.app.feature.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pl.equivetra.app.domain.model.ActivityEntry
import pl.equivetra.app.domain.repository.ActivityEntryRepository
import java.time.LocalDate
import java.util.UUID

class JournalViewModel(private val repository: ActivityEntryRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(JournalUiState())
    val uiState: StateFlow<JournalUiState> = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            runCatching { repository.getAll() }
                .onSuccess { _uiState.value = _uiState.value.copy(isLoading = false, entries = it) }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Nie udało się odczytać dziennika."
                    )
                }
        }
    }

    fun create(horseId: String?, horseName: String, category: String, note: String) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
            try {
                repository.save(
                    ActivityEntry(
                        id = UUID.randomUUID().toString(),
                        horseId = horseId,
                        horseName = horseName.trim(),
                        category = category.trim().ifBlank { "Wpis" },
                        note = note.trim(),
                        occurredAtText = LocalDate.now().toString()
                    )
                )
                _uiState.value = JournalUiState(isLoading = false, entries = repository.getAll())
            } catch (error: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = error.message ?: "Nie udało się zapisać wpisu."
                )
            }
        }
    }

    fun delete(id: String) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
            try {
                repository.delete(id)
                _uiState.value = JournalUiState(isLoading = false, entries = repository.getAll())
            } catch (error: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = error.message ?: "Nie udało się usunąć wpisu."
                )
            }
        }
    }
}
