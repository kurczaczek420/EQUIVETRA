package pl.equivetra.app.feature.care
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pl.equivetra.app.domain.model.CareRecord
import pl.equivetra.app.domain.repository.CareRecordRepository
import java.util.UUID
class CareViewModel(private val repository: CareRecordRepository) : ViewModel() {
 private val _uiState = MutableStateFlow(CareUiState())
 val uiState: StateFlow<CareUiState> = _uiState.asStateFlow()
 fun refresh(horseIds: List<String>) { viewModelScope.launch {
  _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
  runCatching { horseIds.distinct().flatMap { repository.getForHorse(it) }.sortedByDescending { it.occurredAtEpochMillis } }
   .onSuccess { _uiState.value = _uiState.value.copy(isLoading = false, records = it) }
   .onFailure { _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = "Nie udało się odczytać historii opieki.") }
 } }
 fun create(horseId: String, type: String, title: String, provider: String?, nextDue: Long?, notes: String?, horseIds: List<String>) {
  if (_uiState.value.isSaving || horseId.isBlank() || title.isBlank()) return
  viewModelScope.launch {
   _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
   try {
    repository.save(CareRecord(UUID.randomUUID().toString(), horseId, type, title.trim(), System.currentTimeMillis(), provider?.trim()?.ifBlank { null }, nextDue, notes?.trim()?.ifBlank { null }))
    val all = horseIds.distinct().flatMap { repository.getForHorse(it) }.sortedByDescending { it.occurredAtEpochMillis }
    _uiState.value = CareUiState(records = all)
   } catch (e: Exception) { _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = "Nie udało się zapisać wpisu.") }
  }
 }
 fun update(record: CareRecord, type: String, title: String, provider: String?, nextDue: Long?, notes: String?, horseIds: List<String>) {
  if (_uiState.value.isSaving || title.isBlank()) return
  viewModelScope.launch {
   _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
   try {
    repository.save(record.copy(recordType = type, title = title.trim(), provider = provider?.trim()?.ifBlank { null }, nextDueAtEpochMillis = nextDue, notes = notes?.trim()?.ifBlank { null }))
    val all = horseIds.distinct().flatMap { repository.getForHorse(it) }.sortedByDescending { it.occurredAtEpochMillis }
    _uiState.value = CareUiState(records = all)
   } catch (e: Exception) { _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = "Nie udało się zaktualizować wpisu.") }
  }
 }
 fun delete(id: String, horseIds: List<String>) { if (_uiState.value.isSaving) return
  viewModelScope.launch {
   _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
   try { repository.delete(id); refresh(horseIds) }
   catch (e: Exception) { _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = "Nie udało się usunąć wpisu.") }
  }
 }
}