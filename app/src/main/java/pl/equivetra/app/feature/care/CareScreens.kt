package pl.equivetra.app.feature.care

import pl.equivetra.app.domain.model.CareRecord

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Gold = Color(0xFFC6A56A)
private val Muted = Color(0xFFA8B0A8)
private val Panel = Color(0xFF1A2420)
private val MainText = Color(0xFFE7E5DE)
private val recordTypes = listOf("Weterynarz", "Szczepienie", "Odrobaczanie", "Kowal", "Stomatolog", "Kondycja i masa ciała", "Pielęgnacja", "Inne")

@Composable
fun CareScreen(horses: List<Pair<String, String>>, state: CareUiState, modifier: Modifier = Modifier, onEdit: (CareRecord) -> Unit, onDelete: (String) -> Unit) {
    val names = remember(horses) { horses.toMap() }
    Column(modifier.fillMaxSize().padding(18.dp)) {
        Text("Zdrowie i opieka", color = MainText, style = MaterialTheme.typography.headlineSmall)
        Text("Historia wizyt, profilaktyki i pielęgnacji przypisana do konkretnego konia.", color = Muted)
        Spacer(Modifier.height(12.dp))
        if (horses.isEmpty()) Text("Najpierw dodaj konia w zakładce Konie.", color = Gold)
        if (state.isLoading) CircularProgressIndicator(color = Gold)
        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (state.records.isEmpty() && !state.isLoading) Text("Brak wpisów. Dodaj pierwszy przyciskiem +.", color = Muted)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.records, key = { it.id }) { record ->
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(record.recordType + " • " + dateText(record.occurredAtEpochMillis), color = Gold)
                        Text(record.title, color = MainText, style = MaterialTheme.typography.titleMedium)
                        Text(names[record.horseId] ?: "Koń niedostępny", color = Muted)
                        record.provider?.let { Text("Specjalista: $it", color = Muted) }
                        record.nextDueAtEpochMillis?.let { Text("Kolejny termin: " + dateText(it), color = Muted) }
                        record.notes?.let { if (it.isNotBlank()) Text(it, color = Muted) }
                        Row {
                            TextButton(onClick = { onEdit(record) }, enabled = !state.isSaving) { Text("Edytuj", color = Gold) }
                            TextButton(onClick = { onDelete(record.id) }, enabled = !state.isSaving) { Text("Usuń", color = Gold) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CareRecordDialog(horses: List<Pair<String, String>>, isSaving: Boolean, initial: CareRecord? = null, onDismiss: () -> Unit,
    onSave: (String, String, String, String?, Long?, String?) -> Unit) {
    var horseId by remember(horses, initial?.id) { mutableStateOf(initial?.horseId ?: horses.firstOrNull()?.first.orEmpty()) }
    var horseMenu by remember { mutableStateOf(false) }
    var type by remember(initial?.id) { mutableStateOf(initial?.recordType ?: recordTypes.first()) }
    var typeMenu by remember { mutableStateOf(false) }
    var title by remember(initial?.id) { mutableStateOf(initial?.title.orEmpty()) }
    var provider by remember(initial?.id) { mutableStateOf(initial?.provider.orEmpty()) }
    var dueText by remember(initial?.id) { mutableStateOf(initial?.nextDueAtEpochMillis?.let(::dateText).orEmpty()) }
    var notes by remember(initial?.id) { mutableStateOf(initial?.notes.orEmpty()) }
    val horseName = horses.firstOrNull { it.first == horseId }?.second.orEmpty()
    val due = dueText.trim().takeIf { it.isNotBlank() }?.let(::parseDate)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nowy wpis opieki" else "Edytuj wpis opieki") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Box {
                    OutlinedButton(onClick = { horseMenu = true }, enabled = horses.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text(horseName.ifBlank { "Wybierz konia" }) }
                    DropdownMenu(expanded = horseMenu, onDismissRequest = { horseMenu = false }) {
                        horses.forEach { (id, name) -> DropdownMenuItem(text = { Text(name) }, onClick = { horseId = id; horseMenu = false }) }
                    }
                }
                Box {
                    OutlinedButton(onClick = { typeMenu = true }, modifier = Modifier.fillMaxWidth()) { Text(type) }
                    DropdownMenu(expanded = typeMenu, onDismissRequest = { typeMenu = false }) {
                        recordTypes.forEach { item -> DropdownMenuItem(text = { Text(item) }, onClick = { type = item; typeMenu = false }) }
                    }
                }
                OutlinedTextField(title, { title = it }, label = { Text("Nazwa / zakres wpisu *") }, singleLine = true)
                OutlinedTextField(provider, { provider = it }, label = { Text("Specjalista / wykonawca") }, singleLine = true)
                OutlinedTextField(dueText, { dueText = it }, label = { Text("Następny termin (DD.MM.RRRR)") }, singleLine = true)
                if (dueText.isNotBlank() && due == null) Text("Nieprawidłowa data. Użyj formatu DD.MM.RRRR.", color = MaterialTheme.colorScheme.error)
                OutlinedTextField(notes, { notes = it }, label = { Text("Notatki") }, minLines = 2)
            }
        },
        confirmButton = {
            Button(onClick = { onSave(horseId, type, title.trim(), provider.trim().ifBlank { null }, due, notes.trim().ifBlank { null }) },
                enabled = horseId.isNotBlank() && title.isNotBlank() && !isSaving && (dueText.isBlank() || due != null)) {
                Text(if (isSaving) "Zapisywanie…" else if (initial == null) "Zapisz wpis" else "Zapisz zmiany")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } }
    )
}

private fun dateText(value: Long): String = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(value))
private fun parseDate(value: String): Long? = runCatching {
    SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).apply { isLenient = false }.parse(value)?.time
}.getOrNull()
