package pl.equivetra.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

private val Night = Color(0xFF101513)
private val Panel = Color(0xFF1A2420)
private val Gold = Color(0xFFC6A56A)
private val TextMain = Color(0xFFE7E5DE)
private val Muted = Color(0xFFA8B0A8)

data class Horse(val id: Long, val name: String, val breed: String, val age: String)
data class Entry(val id: Long, val horse: String, val type: String, val note: String, val date: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EquiVetra(this) }
    }
}

private fun readHorses(c: Context): List<Horse> = runCatching {
    val a = JSONArray(c.getSharedPreferences("equivetra", 0).getString("horses", "[]"))
    (0 until a.length()).map { i -> a.getJSONObject(i).let { Horse(it.getLong("id"), it.getString("name"), it.optString("breed"), it.optString("age")) } }
}.getOrDefault(emptyList())

private fun writeHorses(c: Context, list: List<Horse>) {
    val a = JSONArray()
    list.forEach { h -> a.put(JSONObject().put("id", h.id).put("name", h.name).put("breed", h.breed).put("age", h.age)) }
    c.getSharedPreferences("equivetra", 0).edit().putString("horses", a.toString()).apply()
}

private fun readEntries(c: Context): List<Entry> = runCatching {
    val a = JSONArray(c.getSharedPreferences("equivetra", 0).getString("entries", "[]"))
    (0 until a.length()).map { i -> a.getJSONObject(i).let { Entry(it.getLong("id"), it.optString("horse"), it.getString("type"), it.optString("note"), it.optString("date")) } }
}.getOrDefault(emptyList())

private fun writeEntries(c: Context, list: List<Entry>) {
    val a = JSONArray()
    list.forEach { e -> a.put(JSONObject().put("id", e.id).put("horse", e.horse).put("type", e.type).put("note", e.note).put("date", e.date)) }
    c.getSharedPreferences("equivetra", 0).edit().putString("entries", a.toString()).apply()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EquiVetra(context: Context) {
    var horses by remember { mutableStateOf(readHorses(context)) }
    var entries by remember { mutableStateOf(readEntries(context)) }
    var rider by remember { mutableStateOf(context.getSharedPreferences("equivetra", 0).getString("rider", "") ?: "") }
    var tab by remember { mutableIntStateOf(0) }
    var addHorse by remember { mutableStateOf(false) }
    var addEntry by remember { mutableStateOf(false) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Night, surface = Panel, onSurface = TextMain)) {
        Scaffold(
            containerColor = Night,
            topBar = { TopAppBar(title = { Column {
                Text("EQUIVETRA", color = TextMain, fontWeight = FontWeight.Bold)
                Text("INTELLIGENT EQUESTRIAN COMPANION", color = Muted, style = MaterialTheme.typography.labelSmall)
            } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Night)) },
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    val labels = listOf("Start", "Konie", "Dziennik", "Profil")
                    val icons = listOf(Icons.Default.Home, Icons.Default.Pets, Icons.Default.MenuBook, Icons.Default.Person)
                    labels.forEachIndexed { i, label ->
                        NavigationBarItem(selected = tab == i, onClick = { tab = i },
                            icon = { Icon(icons[i], contentDescription = label) }, label = { Text(label) })
                    }
                }
            },
            floatingActionButton = {
                if (tab == 1 || tab == 2) FloatingActionButton(
                    onClick = { if (tab == 1) addHorse = true else addEntry = true },
                    containerColor = Gold, contentColor = Night
                ) { Icon(Icons.Default.Add, contentDescription = "Dodaj") }
            }
        ) { pad ->
            when (tab) {
                0 -> LazyColumn(Modifier.fillMaxSize().padding(pad).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    item { Text(if (rider.isBlank()) "Witaj w EQUIVETRA" else "Witaj, $rider", color = TextMain, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
                    item { Text("Koń i jeździec. Jeden wspólny obraz treningu.", color = Muted) }
                    item { InfoCard("RIDER–HORSE INTELLIGENCE", "Analiza pary, nie tylko pojedynczych wyników", "Docelowo system połączy cele jeźdźca z kondycją, historią pracy i dobrostanem konia. Moduł AI nie jest jeszcze podłączony.") }
                    item { Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Metric("Twoje konie", horses.size.toString(), Modifier.weight(1f))
                        Metric("Wpisy", entries.size.toString(), Modifier.weight(1f))
                    } }
                    item { InfoCard("PRIORYTET", "Dobrostan konia", "Aplikacja nie zastępuje weterynarza, trenera ani fizjoterapeuty.") }
                }
                1 -> Column(Modifier.fillMaxSize().padding(pad).padding(18.dp)) {
                    Text("Profile koni", color = TextMain, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Dane zapisują się lokalnie na tym urządzeniu.", color = Muted)
                    Spacer(Modifier.height(12.dp))
                    if (horses.isEmpty()) Text("Nie dodano jeszcze konia. Użyj przycisku +.", color = Muted)
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(horses, key = { it.id }) { h ->
                            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(Modifier.weight(1f)) {
                                        Text(h.name, color = TextMain, fontWeight = FontWeight.Bold)
                                        Text(listOf(h.breed, h.age).filter { it.isNotBlank() }.joinToString(" • "), color = Muted)
                                    }
                                    TextButton(onClick = { horses = horses.filterNot { it.id == h.id }; writeHorses(context, horses) }) { Text("Usuń", color = Gold) }
                                }
                            }
                        }
                    }
                }
                2 -> Column(Modifier.fillMaxSize().padding(pad).padding(18.dp)) {
                    Text("Dziennik aktywności", color = TextMain, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Treningi, opieka i obserwacje.", color = Muted)
                    Spacer(Modifier.height(12.dp))
                    if (entries.isEmpty()) Text("Dziennik jest pusty. Dodaj pierwszy wpis przyciskiem +.", color = Muted)
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(entries, key = { it.id }) { e ->
                            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                                    Text(e.type + " • " + e.date, color = Gold, fontWeight = FontWeight.SemiBold)
                                    Text(e.horse.ifBlank { "Bez wskazanego konia" }, color = TextMain)
                                    if (e.note.isNotBlank()) Text(e.note, color = Muted)
                                    TextButton(onClick = { entries = entries.filterNot { it.id == e.id }; writeEntries(context, entries) }) { Text("Usuń wpis", color = Gold) }
                                }
                            }
                        }
                    }
                }
                else -> RiderProfileScreen(rider) { rider = it; context.getSharedPreferences("equivetra", 0).edit().putString("rider", it).apply() }
            }
        }
        if (addHorse) HorseDialog({ addHorse = false }) { n, b, a ->
            horses = horses + Horse(System.currentTimeMillis(), n, b, a); writeHorses(context, horses); addHorse = false
        }
        if (addEntry) EntryDialog(horses, { addEntry = false }) { h, t, note ->
            entries = listOf(Entry(System.currentTimeMillis(), h, t, note, java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())) ) + entries
            writeEntries(context, entries); addEntry = false
        }
    }
}

@Composable
private fun Metric(label: String, value: String, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp)) { Text(label, color = Muted); Text(value, color = Gold, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun InfoCard(tag: String, title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(tag, color = Gold, style = MaterialTheme.typography.labelMedium)
            Text(title, color = TextMain, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(body, color = Muted)
        }
    }
}

@Composable
private fun RiderProfileScreen(value: String, onSave: (String) -> Unit) {
    var name by remember(value) { mutableStateOf(value) }
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Profil jeźdźca", color = TextMain, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Zapisz nazwę profilu. Rozbudowa o poziom, cele i historię będzie kolejnym etapem.", color = Muted)
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Imię lub nazwa profilu") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Button(onClick = { onSave(name.trim()) }, modifier = Modifier.fillMaxWidth()) { Text("Zapisz profil") }
        Text("Dane są przechowywane lokalnie. Brak jeszcze kont i synchronizacji.", color = Muted)
    }
}

@Composable
private fun HorseDialog(onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }; var breed by remember { mutableStateOf("") }; var age by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Nowy profil konia") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Imię konia *") }, singleLine = true)
            OutlinedTextField(breed, { breed = it }, label = { Text("Rasa") }, singleLine = true)
            OutlinedTextField(age, { age = it }, label = { Text("Wiek") }, singleLine = true)
        } },
        confirmButton = { Button(onClick = { if (name.isNotBlank()) onSave(name.trim(), breed.trim(), age.trim()) }, enabled = name.isNotBlank()) { Text("Zapisz") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } })
}

@Composable
private fun EntryDialog(horses: List<Horse>, onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var horse by remember { mutableStateOf(horses.firstOrNull()?.name ?: "") }
    var type by remember { mutableStateOf("Trening") }
    var note by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Nowy wpis") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(horse, { horse = it }, label = { Text("Koń") }, singleLine = true)
            OutlinedTextField(type, { type = it }, label = { Text("Kategoria: trening / zdrowie / pielęgnacja") }, singleLine = true)
            OutlinedTextField(note, { note = it }, label = { Text("Notatka") }, minLines = 3)
        } },
        confirmButton = { Button(onClick = { onSave(horse.trim(), type.trim().ifBlank { "Wpis" }, note.trim()) }) { Text("Zapisz") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } })
}
