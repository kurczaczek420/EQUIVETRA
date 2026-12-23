package pl.equivetra.app.feature.research
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import pl.equivetra.app.domain.model.ResearchSource
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
private val ResearchGold = Color(0xFFC6A56A)
private val ResearchPanel = Color(0xFF1A2420)
private val ResearchText = Color(0xFFE7E5DE)
private val ResearchMuted = Color(0xFFA8B0A8)
@Composable
fun ResearchScreen(state: ResearchUiState, initialServerUrl: String, onSaveServer: (String) -> Unit, onSearch: (String, String) -> Unit, onSave: (ResearchSource) -> Unit, onDelete: (String) -> Unit, modifier: Modifier = Modifier) {
 var server by remember { mutableStateOf(initialServerUrl) }
 var query by remember { mutableStateOf("") }
 var showSaved by remember { mutableStateOf(false) }
 Column(modifier.fillMaxSize().padding(16.dp)) {
  Text("Centrum wiedzy", color = ResearchText, style = MaterialTheme.typography.headlineSmall)
  Text("Research internetowy i prywatna biblioteka źródeł.", color = ResearchMuted)
  Spacer(Modifier.height(10.dp))
  OutlinedTextField(server, { server = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Adres API EQUIVETRA (HTTPS)") }, singleLine = true)
  OutlinedButton(onClick = { onSaveServer(server) }, modifier = Modifier.fillMaxWidth()) { Text("Zapisz adres serwera") }
  OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Czego szukasz?") }, placeholder = { Text("np. regeneracja koni sportowych") }, minLines = 2)
  Button(onClick = { onSearch(query, server) }, enabled = !state.isLoading && query.trim().length >= 3, modifier = Modifier.fillMaxWidth()) {
   if (state.isLoading) { CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp); Spacer(Modifier.width(8.dp)) }
   Text(if (state.isLoading) "Wyszukiwanie…" else "Szukaj w internecie")
  }
  state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
  state.message?.let { Text(it, color = ResearchGold) }
  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
   FilterChip(selected = !showSaved, onClick = { showSaved = false }, label = { Text("Wyniki (${state.results.size})") })
   FilterChip(selected = showSaved, onClick = { showSaved = true }, label = { Text("Moja biblioteka (${state.saved.size})") })
  }
  val sources = if (showSaved) state.saved else state.results
  LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
   items(sources, key = { it.id }) { source ->
    ResearchSourceCard(source, showSaved || state.saved.any { it.url == source.url }, { onSave(source) }, { onDelete(source.id) })
   }
  }
  if (showSaved && state.saved.isEmpty()) Text("Twoja biblioteka jest pusta. Zapisane źródła będą dostępne offline.", color = ResearchMuted)
  if (!showSaved && state.results.isEmpty() && !state.isLoading) Text("Wyniki pojawią się po skonfigurowaniu serwera API i dostawcy wyszukiwania.", color = ResearchMuted)
  Text("Źródła wymagają krytycznej oceny. Materiały nie są diagnozą ani indywidualną poradą weterynaryjną.", color = ResearchMuted, style = MaterialTheme.typography.labelSmall)
 }
}
@Composable
private fun ResearchSourceCard(source: ResearchSource, saved: Boolean, onSave: () -> Unit, onDelete: () -> Unit) {
 val uriHandler = LocalUriHandler.current
 Card(colors = CardDefaults.cardColors(containerColor = ResearchPanel), shape = RoundedCornerShape(14.dp)) {
  Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
   Text(source.title, color = ResearchText, style = MaterialTheme.typography.titleMedium)
   Text(source.url, color = ResearchGold, style = MaterialTheme.typography.labelSmall)
   source.publishedDate?.let { Text("Publikacja: $it", color = ResearchMuted, style = MaterialTheme.typography.labelSmall) }
   Text(source.snippet, color = ResearchMuted, style = MaterialTheme.typography.bodyMedium)
   Text("Pobrano: " + SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(source.retrievedAtEpochMillis)), color = ResearchMuted, style = MaterialTheme.typography.labelSmall)
   Row {
    TextButton(onClick = { runCatching { uriHandler.openUri(source.url) } }) { Text("Otwórz źródło", color = ResearchGold) }
    if (!saved) TextButton(onClick = onSave) { Text("Zapisz", color = ResearchGold) } else TextButton(onClick = onDelete) { Text("Usuń", color = ResearchGold) }
   }
  }
 }
}
