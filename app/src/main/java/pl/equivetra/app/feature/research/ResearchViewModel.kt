package pl.equivetra.app.feature.research
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import pl.equivetra.app.domain.model.ResearchSource
import pl.equivetra.app.domain.repository.ResearchSourceRepository
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
data class ResearchUiState(val saved: List<ResearchSource> = emptyList(), val results: List<ResearchSource> = emptyList(), val isLoading: Boolean = false, val isSaving: Boolean = false, val error: String? = null, val message: String? = null)
class ResearchViewModel(private val context: Context, private val repository: ResearchSourceRepository) : ViewModel() {
 private val preferences = context.getSharedPreferences("equivetra_research", Context.MODE_PRIVATE)
 private val _uiState = MutableStateFlow(ResearchUiState())
 val uiState: StateFlow<ResearchUiState> = _uiState.asStateFlow()
 val savedServerUrl: String get() = preferences.getString("server_url", "").orEmpty()
 init { refreshSaved() }
 fun saveServerUrl(value: String) {
  val normalized = value.trim().trimEnd('/')
  if (normalized.isNotEmpty() && !normalized.startsWith("https://")) { _uiState.value = _uiState.value.copy(error = "Adres serwera musi używać HTTPS."); return }
  preferences.edit().putString("server_url", normalized).apply()
  _uiState.value = _uiState.value.copy(error = null, message = "Adres serwera zapisany na tym urządzeniu.")
 }
 fun search(query: String, serverUrl: String) {
  val cleanQuery = query.trim()
  val base = serverUrl.trim().trimEnd('/')
  if (cleanQuery.length < 3) { _uiState.value = _uiState.value.copy(error = "Wpisz co najmniej 3 znaki."); return }
  if (!base.startsWith("https://")) { _uiState.value = _uiState.value.copy(error = "Skonfiguruj bezpieczny adres HTTPS serwera EQUIVETRA."); return }
  if (_uiState.value.isLoading) return
  saveServerUrl(base)
  viewModelScope.launch {
   _uiState.value = _uiState.value.copy(isLoading = true, error = null, message = null, results = emptyList())
   try {
    val found = withContext(Dispatchers.IO) {
     val connection = URL("$base/knowledge/search").openConnection() as HttpURLConnection
     connection.requestMethod = "POST"; connection.connectTimeout = 15000; connection.readTimeout = 25000; connection.doOutput = true
     connection.setRequestProperty("Content-Type", "application/json; charset=utf-8"); connection.setRequestProperty("Accept", "application/json")
     try {
      val body = JSONObject().put("query", cleanQuery).put("max_results", 8).toString()
      connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
      val code = connection.responseCode
      val stream = if (code in 200..299) connection.inputStream else connection.errorStream
      val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
      if (code !in 200..299) {
       val detail = runCatching { JSONObject(response).optString("detail") }.getOrNull()
       throw IllegalStateException(detail?.takeIf { it.isNotBlank() } ?: "Serwer zwrócił błąd HTTP $code.")
      }
      val array = JSONObject(response).optJSONArray("results") ?: org.json.JSONArray()
      val now = System.currentTimeMillis()
      (0 until array.length()).mapNotNull { index ->
       val item = array.optJSONObject(index) ?: return@mapNotNull null
       val uri = item.optString("url")
       if (!uri.startsWith("https://")) return@mapNotNull null
       ResearchSource(UUID.randomUUID().toString(), item.optString("title").ifBlank { uri }, uri, item.optString("snippet"),
        item.optString("published_date").takeIf { it.isNotBlank() }, item.optDouble("score").takeIf { !it.isNaN() }, now)
      }
     } finally { connection.disconnect() }
    }
    _uiState.value = _uiState.value.copy(isLoading = false, results = found, message = if (found.isEmpty()) "Brak wyników dla tego zapytania." else "Znaleziono ${found.size} źródeł.")
   } catch (error: Exception) {
    _uiState.value = _uiState.value.copy(isLoading = false, error = error.message ?: "Nie udało się połączyć z serwerem.")
   }
  }
 }
 fun save(source: ResearchSource) {
  if (_uiState.value.isSaving) return
  viewModelScope.launch {
   _uiState.value = _uiState.value.copy(isSaving = true, error = null, message = null)
   runCatching { repository.save(source); repository.getAll() }
    .onSuccess { _uiState.value = _uiState.value.copy(isSaving = false, saved = it, message = "Materiał zapisany w prywatnej bazie urządzenia.") }
    .onFailure { _uiState.value = _uiState.value.copy(isSaving = false, error = "Nie udało się zapisać materiału.") }
  }
 }
 fun delete(id: String) { viewModelScope.launch {
  runCatching { repository.delete(id); repository.getAll() }
   .onSuccess { _uiState.value = _uiState.value.copy(saved = it) }
   .onFailure { _uiState.value = _uiState.value.copy(error = "Nie udało się usunąć materiału.") }
 } }
 fun refreshSaved() { viewModelScope.launch {
  runCatching { repository.getAll() }
   .onSuccess { _uiState.value = _uiState.value.copy(saved = it) }
   .onFailure { _uiState.value = _uiState.value.copy(error = "Nie udało się odczytać biblioteki.") }
 } }
}
class ResearchViewModelFactory(private val context: Context, private val repository: ResearchSourceRepository) : ViewModelProvider.Factory {
 @Suppress("UNCHECKED_CAST")
 override fun <T : ViewModel> create(modelClass: Class<T>): T {
  if (modelClass.isAssignableFrom(ResearchViewModel::class.java)) return ResearchViewModel(context, repository) as T
  throw IllegalArgumentException("Unknown ViewModel class")
 }
}
