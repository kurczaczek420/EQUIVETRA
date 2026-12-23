package pl.equivetra.app.feature.horses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pl.equivetra.app.domain.usecase.CreateHorseProfile
import pl.equivetra.app.domain.usecase.DeleteHorseProfile
import pl.equivetra.app.domain.usecase.GetHorseProfiles
import pl.equivetra.app.domain.usecase.UpdateHorseProfile

class HorseViewModel(
    private val getHorseProfiles: GetHorseProfiles,
    private val createHorseProfile: CreateHorseProfile,
    private val deleteHorseProfile: DeleteHorseProfile,
    private val updateHorseProfile: UpdateHorseProfile
) : ViewModel() {
    private val _uiState = MutableStateFlow(HorseListUiState())
    val uiState: StateFlow<HorseListUiState> = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            runCatching { getHorseProfiles() }
                .onSuccess { horses ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        horses = horses,
                        errorMessage = null
                    )
                }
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
            try {
                createHorseProfile(name, breed, notes)
                val horses = getHorseProfiles()
                _uiState.value = HorseListUiState(isLoading = false, horses = horses)
            } catch (error: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = error.message ?: "Nie udało się zapisać profilu."
                )
            }
        }
    }

    fun update(id: String, name: String, breed: String?, notes: String?) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
            try {
                updateHorseProfile(id, name, breed, notes)
                _uiState.value = HorseListUiState(isLoading = false, horses = getHorseProfiles())
            } catch (error: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = error.message ?: "Nie udało się zaktualizować profilu."
                )
            }
        }
    }

    fun delete(id: String) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
            try {
                deleteHorseProfile(id)
                val horses = getHorseProfiles()
                _uiState.value = HorseListUiState(isLoading = false, horses = horses)
            } catch (error: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = error.message ?: "Nie udało się usunąć profilu."
                )
            }
        }
    }
}
