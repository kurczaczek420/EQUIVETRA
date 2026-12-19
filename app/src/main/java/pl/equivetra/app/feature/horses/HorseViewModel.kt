package pl.equivetra.app.feature.horses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pl.equivetra.app.domain.usecase.CreateHorseProfile
import pl.equivetra.app.domain.usecase.GetHorseProfiles

class HorseViewModel(
    private val getHorseProfiles: GetHorseProfiles,
    private val createHorseProfile: CreateHorseProfile
) : ViewModel() {
    private val _uiState = MutableStateFlow(HorseListUiState())
    val uiState: StateFlow<HorseListUiState> = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            runCatching { getHorseProfiles() }
                .onSuccess { _uiState.value = HorseListUiState(isLoading = false, horses = it) }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Nie udało się odczytać profili koni."
                    )
                }
        }
    }

    fun create(name: String, breed: String?, notes: String?) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
            runCatching { createHorseProfile(name, breed, notes) }
                .onSuccess { refresh() }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = it.message ?: "Nie udało się zapisać profilu."
                    )
                }
            _uiState.value = _uiState.value.copy(isSaving = false)
        }
    }
}
