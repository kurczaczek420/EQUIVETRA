package pl.equivetra.app

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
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
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import pl.equivetra.app.domain.model.CareRecord
import pl.equivetra.app.domain.model.HorseProfile
import pl.equivetra.app.feature.horses.HorseViewModel
import pl.equivetra.app.feature.horses.HorseViewModelFactory
import pl.equivetra.app.feature.journal.JournalViewModel
import pl.equivetra.app.feature.journal.JournalViewModelFactory
import pl.equivetra.app.feature.rider.RiderViewModel
import pl.equivetra.app.feature.rider.RiderViewModelFactory
import pl.equivetra.app.feature.training.TrainingViewModel
import pl.equivetra.app.feature.training.TrainingViewModelFactory
import pl.equivetra.app.feature.care.CareViewModel
import pl.equivetra.app.feature.care.CareViewModelFactory
import pl.equivetra.app.feature.care.CareScreen
import pl.equivetra.app.feature.care.CareRecordDialog
import pl.equivetra.app.domain.model.TrainingSession
import pl.equivetra.app.data.repository.ResearchSourceRepository
import pl.equivetra.app.feature.equicourse.EquiCourseStudioScreen
import pl.equivetra.app.data.local.entity.ResearchSourceEntity
import java.net.URI
import java.util.UUID
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val Night = Color(0xFF101513)
private val Panel = Color(0xFF1A2420)
private val Gold = Color(0xFFC6A56A)
private val TextMain = Color(0xFFE7E5DE)
private val Muted = Color(0xFFA8B0A8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as EquiVetraApplication

        lifecycleScope.launch {
            try {
                // Import old horse profiles before the Room-backed screen becomes visible.
                app.container.migrateLegacyHorseProfiles()
                app.container.migrateLegacyActivityEntries()
                app.container.migrateLegacyRiderProfile()
                val horseViewModel = ViewModelProvider(
                    this@MainActivity,
                    HorseViewModelFactory(app.container)
                )[HorseViewModel::class.java]
                val journalViewModel = ViewModelProvider(
                    this@MainActivity,
                    JournalViewModelFactory(app.container)
                )[JournalViewModel::class.java]
                val riderViewModel = ViewModelProvider(
                    this@MainActivity,
                    RiderViewModelFactory(app.container)
                )[RiderViewModel::class.java]
                val trainingViewModel = ViewModelProvider(
                    this@MainActivity,
                    TrainingViewModelFactory(app.container)
                )[TrainingViewModel::class.java]
                val careViewModel = ViewModelProvider(this@MainActivity, CareViewModelFactory(app.container))[CareViewModel::class.java]
                setContent { EquiVetra(this@MainActivity, horseViewModel, journalViewModel, riderViewModel, trainingViewModel, careViewModel, app.container.researchSourceRepository, app.container.arenaLayoutRepository) }
            } catch (error: Exception) {
                setContent {
                    MaterialTheme(colorScheme = darkColorScheme(
                        primary = Gold, background = Night, surface = Panel, onSurface = TextMain
                    )) {
                        Surface(color = Night, modifier = Modifier.fillMaxSize()) {
                            Column(
                                Modifier.fillMaxSize().padding(24.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text("Nie udało się bezpiecznie przygotować lokalnych danych.", color = TextMain)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    error.message ?: "Dane ze starej wersji nie zostały usunięte. Spróbuj ponownie.",
                                    color = Muted
                                )
                                Spacer(Modifier.height(16.dp))
                                Button(onClick = { recreate() }) { Text("Ponów próbę") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EquiVetra(context: Context, horseViewModel: HorseViewModel, journalViewModel: JournalViewModel, riderViewModel: RiderViewModel, trainingViewModel: TrainingViewModel, careViewModel: CareViewModel, researchRepository: ResearchSourceRepository, arenaRepository: pl.equivetra.app.data.repository.ArenaLayoutRepository) {
    val horseState by horseViewModel.uiState.collectAsState()
    val horses = horseState.horses
    val journalState by journalViewModel.uiState.collectAsState()
    val entries = journalState.entries
    val riderState by riderViewModel.uiState.collectAsState()
    val rider = riderState.profile?.displayName.orEmpty()
    val trainingState by trainingViewModel.uiState.collectAsState()
    val careState by careViewModel.uiState.collectAsState()
    val riderId = riderState.profile?.id
    var tab by remember { mutableIntStateOf(0) }
    var addHorse by remember { mutableStateOf(false) }
    var editingHorse by remember { mutableStateOf<HorseProfile?>(null) }
    var addEntry by remember { mutableStateOf(false) }
    var addTraining by remember { mutableStateOf(false) }
    var addCareRecord by remember { mutableStateOf(false) }
    var backupStatus by remember { mutableStateOf<String?>(null) }
    var restoreCandidate by remember { mutableStateOf<Uri?>(null) }
    val backupScope = rememberCoroutineScope()
    val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) backupScope.launch {
            backupStatus = "Przygotowywanie kopii…"
            try {
                withContext(Dispatchers.IO) { (context.applicationContext as EquiVetraApplication).container.exportLocalBackup(uri) }
                backupStatus = "Kopia danych została zapisana. Przechowuj ją w bezpiecznym miejscu."
            } catch (error: Exception) {
                backupStatus = "Nie udało się utworzyć kopii. Oryginalne dane pozostały na urządzeniu."
            }
        }
    }
    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) restoreCandidate = uri
    }
    var editingCareRecord by remember { mutableStateOf<CareRecord?>(null) }

    LaunchedEffect(horses.map { it.id }) {
        trainingViewModel.refresh(horses.map { it.id })
        careViewModel.refresh(horses.map { it.id })
    }
    val upcomingCare = buildCareSchedule(
        records = careState.records,
        now = java.time.Instant.now(),
        zoneId = ZoneId.systemDefault()
    )
    val horseNamesById = remember(horses) { horses.associate { it.id to it.name } }

    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Night, surface = Panel, onSurface = TextMain)) {
        Scaffold(
            containerColor = Night,
            topBar = {
                TopAppBar(title = {
                    Column {
                        Text("EQUIVETRA", color = TextMain, fontWeight = FontWeight.Bold)
                        Text("INTELLIGENT EQUESTRIAN COMPANION", color = Muted, style = MaterialTheme.typography.labelSmall)
                    }
                }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Night))
            },
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    val labels = listOf("Start", "Konie", "Dziennik", "Profil", "Trening", "Opieka", "Plac")
                    val icons = listOf(Icons.Default.Home, Icons.Default.Pets, Icons.Default.MenuBook, Icons.Default.Person, Icons.Default.FitnessCenter, Icons.Default.Favorite, Icons.Default.Map)
                    labels.forEachIndexed { i, label ->
                        NavigationBarItem(
                            selected = tab == i,
                            onClick = { tab = i },
                            icon = { Icon(icons[i], contentDescription = label) },
                            label = { Text(label) }
                        )
                    }
                }
            },
            floatingActionButton = {
                if (tab == 1 || tab == 2 || tab == 4 || tab == 5) FloatingActionButton(
                    onClick = { if (tab == 1) addHorse = true else if (tab == 2) addEntry = true else if (tab == 4) addTraining = true else addCareRecord = true },
                    containerColor = Gold, contentColor = Night
                ) { Icon(Icons.Default.Add, contentDescription = "Dodaj") }
            }
        ) { pad ->
            when (tab) {
                0 -> LazyColumn(
                    Modifier.fillMaxSize().padding(pad).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Text(
                            if (rider.isBlank()) "Witaj w EQUIVETRA" else "Witaj, $rider",
                            color = TextMain, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold
                        )
                    }
                    item { Text("Koń i jeździec. Jeden wspólny obraz treningu.", color = Muted) }
                    item {
                        InfoCard(
                            "RIDER–HORSE INTELLIGENCE",
                            "Analiza pary, nie tylko pojedynczych wyników",
                            "Docelowo system połączy cele jeźdźca z kondycją, historią pracy i dobrostanem konia. Moduł AI nie jest jeszcze podłączony."
                        )
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Metric("Twoje konie", horses.size.toString(), Modifier.weight(1f))
                            Metric("Wpisy", entries.size.toString(), Modifier.weight(1f))
                        }
                    }
                    item { InfoCard("PRIORYTET", "Dobrostan konia", "Aplikacja nie zastępuje weterynarza, trenera ani fizjoterapeuty.") }
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Panel),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("TERMINARZ OPIEKI", color = Gold, style = MaterialTheme.typography.labelMedium)
                                Text("Nadchodzące czynności", color = TextMain, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                                if (careState.isLoading) {
                                    CircularProgressIndicator(color = Gold)
                                } else if (upcomingCare.isEmpty()) {
                                    Text(
                                        "Nie zapisano jeszcze kolejnych terminów. Dodaj je w zakładce Opieka, aby pojawiły się tutaj.",
                                        color = Muted
                                    )
                                } else {
                                    upcomingCare.forEach { item ->
                                        val record = item.record
                                        val due = record.nextDueAtEpochMillis!!
                                        val date = java.time.Instant.ofEpochMilli(due)
                                            .atZone(ZoneId.systemDefault())
                                            .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                record.title,
                                                color = TextMain,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                "${horseNamesById[record.horseId] ?: "Koń niedostępny"} • $date",
                                                color = Muted
                                            )
                                            when (item.status) {
                                                CareDueStatus.OVERDUE -> Text("Termin minął — sprawdź i zaktualizuj wpis.", color = MaterialTheme.colorScheme.error)
                                                CareDueStatus.DUE_TODAY -> Text("Termin przypada dzisiaj.", color = Gold)
                                                CareDueStatus.UPCOMING -> Text("Zaplanowane.", color = Muted)
                                            }
                                        }
                                    }
                                }
                                OutlinedButton(onClick = { tab = 5 }) { Text("Otwórz opiekę") }
                            }
                        }
                    }
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("BEZPIECZEŃSTWO DANYCH", color = Gold, style = MaterialTheme.typography.labelMedium)
                                Text("Kopia zapasowa", color = TextMain, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                                Text("Eksportuj lub odtwórz lokalne profile, treningi, dziennik, opiekę i bibliotekę wiedzy. Plik pozostaje pod Twoją kontrolą.", color = Muted)
                                Button(onClick = { backupLauncher.launch("equivetra-backup.json") }) { Text("Utwórz kopię danych") }
                                OutlinedButton(onClick = { restoreLauncher.launch(arrayOf("application/json", "text/*")) }) { Text("Wybierz kopię do przywrócenia") }
                                backupStatus?.let { Text(it, color = Muted, style = MaterialTheme.typography.bodySmall) }
                            }
                        }
                    }
                    item {
                        ElevatedCard(onClick = { tab = 7 }, colors = CardDefaults.elevatedCardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("EQUICOURSE STUDIO", color = Gold, style = MaterialTheme.typography.labelMedium)
                                Text("Projektuj układ placu", color = TextMain, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                                Text("Rozmieszczaj przeszkody na planie 2D i zapisuj własne układy offline.", color = Muted)
                            }
                        }
                    }
                    item {
                        ElevatedCard(onClick = { tab = 6 }, colors = CardDefaults.elevatedCardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("CENTRUM WIEDZY", color = Gold, style = MaterialTheme.typography.labelMedium)
                                Text("Twoja biblioteka źródeł", color = TextMain, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                                Text("Zapisuj własne materiały i wiarygodne źródła. Biblioteka zaczyna pusta.", color = Muted)
                            }
                        }
                    }
                }
                1 -> Column(Modifier.fillMaxSize().padding(pad).padding(18.dp)) {
                    Text("Profile koni", color = TextMain, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Dane zapisują się lokalnie na tym urządzeniu.", color = Muted)
                    Spacer(Modifier.height(12.dp))
                    if (horseState.isLoading) {
                        CircularProgressIndicator(color = Gold)
                    } else if (horses.isEmpty()) {
                        Text("Nie dodano jeszcze konia. Użyj przycisku +.", color = Muted)
                    }
                    horseState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(horses, key = { it.id }) { horse ->
                            HorseCard(horse, horseState.isSaving, onEdit = { editingHorse = horse }) { horseViewModel.delete(horse.id) }
                        }
                    }
                }
                2 -> Column(Modifier.fillMaxSize().padding(pad).padding(18.dp)) {
                    Text("Dziennik aktywności", color = TextMain, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Treningi, opieka i obserwacje. Dane są przechowywane lokalnie.", color = Muted)
                    Spacer(Modifier.height(12.dp))
                    if (journalState.isLoading) CircularProgressIndicator(color = Gold)
                    if (entries.isEmpty() && !journalState.isLoading) Text("Dziennik jest pusty. Dodaj pierwszy wpis przyciskiem +.", color = Muted)
                    journalState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(entries, key = { it.id }) { entry ->
                            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                                    Text(entry.category + " • " + entry.occurredAtText, color = Gold, fontWeight = FontWeight.SemiBold)
                                    Text(entry.horseName.ifBlank { "Bez wskazanego konia" }, color = TextMain)
                                    if (entry.note.isNotBlank()) Text(entry.note, color = Muted)
                                    TextButton(onClick = { journalViewModel.delete(entry.id) }, enabled = !journalState.isSaving) {
                                        Text("Usuń wpis", color = Gold)
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> RiderProfileScreen(rider, riderState.isSaving, riderState.errorMessage) {
                    riderViewModel.save(it)
                }
                4 -> TrainingScreen(
                    horses = horses.map { it.id to it.name },
                    riderId = riderId,
                    state = trainingState,
                    modifier = Modifier.padding(pad),
                    onDelete = { id -> trainingViewModel.delete(id, horses.map { it.id }) }
                )
                6 -> ResearchLibraryScreen(researchRepository, Modifier.padding(pad))
                7 -> EquiCourseStudioScreen(arenaRepository, Modifier.padding(pad))
                else -> CareScreen(
                    horses = horses.map { it.id to it.name },
                    state = careState,
                    modifier = Modifier.padding(pad),
                    onEdit = { record -> editingCareRecord = record },
                    onDelete = { id -> careViewModel.delete(id, horses.map { it.id }) }
                )
            }
        }

        if (editingHorse != null) HorseDialog(
            initial = editingHorse,
            onDismiss = { editingHorse = null },
            onSave = { name, breed, notes ->
                editingHorse?.let { horseViewModel.update(it.id, name, breed, notes) }
                editingHorse = null
            }
        )
        if (addHorse) HorseDialog(
            onDismiss = { addHorse = false },
            onSave = { name, breed, notes ->
                horseViewModel.create(name, breed, notes)
                addHorse = false
            }
        )
        if (addTraining) TrainingDialog(
            horses = horses.map { it.id to it.name },
            riderId = riderId,
            isSaving = trainingState.isSaving,
            onDismiss = { addTraining = false },
            onSave = { horseId, duration, discipline, intensity, objectives, notes ->
                trainingViewModel.create(horseId, riderId.orEmpty(), duration, discipline, intensity, objectives, notes, horses.map { it.id })
                addTraining = false
            }
        )
        if (editingCareRecord != null) CareRecordDialog(
            horses = horses.map { it.id to it.name },
            isSaving = careState.isSaving,
            initial = editingCareRecord,
            onDismiss = { editingCareRecord = null },
            onSave = { horseId, type, title, provider, nextDue, notes ->
                editingCareRecord?.let { careViewModel.update(it, type, title, provider, nextDue, notes, horses.map { horse -> horse.id }) }
                editingCareRecord = null
            }
        )
        if (addCareRecord) CareRecordDialog(
            horses = horses.map { it.id to it.name },
            isSaving = careState.isSaving,
            onDismiss = { addCareRecord = false },
            onSave = { horseId, type, title, provider, nextDue, notes ->
                careViewModel.create(horseId, type, title, provider, nextDue, notes, horses.map { it.id })
                addCareRecord = false
            }
        )
        if (addEntry) EntryDialog(
            horseNames = horses.map { it.name },
            onDismiss = { addEntry = false }
        ) { horse, type, note ->
            val linkedHorseId = horses.firstOrNull { it.name.equals(horse, ignoreCase = true) }?.id
            journalViewModel.create(linkedHorseId, horse, type, note)
            addEntry = false
        }
        restoreCandidate?.let { source ->
            AlertDialog(
                onDismissRequest = { restoreCandidate = null },
                title = { Text("Zastąpić obecne dane?") },
                text = { Text("Przywrócenie kopii zastąpi wszystkie lokalne profile, konie, treningi, wpisy dziennika, rekordy opieki, źródła wiedzy i układy placów. Operacja jest nieodwracalna bez osobnej kopii obecnych danych. Najpierw upewnij się, że masz aktualny eksport.") },
                confirmButton = {
                    Button(onClick = {
                        restoreCandidate = null
                        backupScope.launch {
                            backupStatus = "Sprawdzanie i przywracanie kopii…"
                            try {
                                val count = withContext(Dispatchers.IO) {
                                    (context.applicationContext as EquiVetraApplication).container.restoreLocalBackup(source)
                                }
                                backupStatus = "Przywrócono $count rekordów. Otwórz ponownie odpowiednie sekcje, aby odświeżyć widoki."
                            } catch (error: Exception) {
                                backupStatus = error.message ?: "Nie udało się przywrócić kopii. Dane nie zostały zmienione."
                            }
                        }
                    }) { Text("Zastąp dane") }
                },
                dismissButton = { TextButton(onClick = { restoreCandidate = null }) { Text("Anuluj") } }
            )
        }
    }
}

@Composable
private fun HorseCard(horse: HorseProfile, isSaving: Boolean, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(horse.name, color = TextMain, fontWeight = FontWeight.Bold)
                horse.breed?.let { Text(it, color = Muted) }
                horse.notes?.let { if (it.isNotBlank()) Text(it, color = Muted) }
            }
            Column {
                TextButton(onClick = onEdit, enabled = !isSaving) { Text("Edytuj", color = Gold) }
                TextButton(onClick = onDelete, enabled = !isSaving) { Text("Usuń", color = Gold) }
            }
        }
    }
}

@Composable
private fun Metric(label: String, value: String, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text(label, color = Muted)
            Text(value, color = Gold, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }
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
private fun RiderProfileScreen(value: String, isSaving: Boolean, errorMessage: String?, onSave: (String) -> Unit) {
    var name by remember(value) { mutableStateOf(value) }
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Profil jeźdźca", color = TextMain, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Zapisz nazwę profilu. Rozbudowa o poziom, cele i historię będzie kolejnym etapem.", color = Muted)
        OutlinedTextField(
            value = name, onValueChange = { name = it },
            label = { Text("Imię lub nazwa profilu") },
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )
        Button(onClick = { onSave(name.trim()) }, enabled = name.isNotBlank() && !isSaving, modifier = Modifier.fillMaxWidth()) { Text(if (isSaving) "Zapisywanie…" else "Zapisz profil") }
        errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Text("Dane są przechowywane lokalnie. Brak jeszcze kont i synchronizacji.", color = Muted)
    }
}

@Composable
private fun HorseDialog(initial: HorseProfile? = null, onDismiss: () -> Unit, onSave: (String, String?, String?) -> Unit) {
    var name by remember(initial?.id) { mutableStateOf(initial?.name.orEmpty()) }
    var breed by remember(initial?.id) { mutableStateOf(initial?.breed.orEmpty()) }
    var notes by remember(initial?.id) { mutableStateOf(initial?.notes.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nowy profil konia" else "Edytuj profil konia") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Imię konia *") }, singleLine = true)
                OutlinedTextField(breed, { breed = it }, label = { Text("Rasa") }, singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("Notatki") }, minLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onSave(name.trim(), breed.trim().ifBlank { null }, notes.trim().ifBlank { null }) },
                enabled = name.isNotBlank()
            ) { Text(if (initial == null) "Zapisz" else "Zapisz zmiany") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } }
    )
}

@Composable
private fun EntryDialog(
    horseNames: List<String>,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var horse by remember { mutableStateOf(horseNames.firstOrNull() ?: "") }
    var type by remember { mutableStateOf("Trening") }
    var note by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nowy wpis") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(horse, { horse = it }, label = { Text("Koń") }, singleLine = true)
                OutlinedTextField(type, { type = it }, label = { Text("Kategoria: trening / zdrowie / pielęgnacja") }, singleLine = true)
                OutlinedTextField(note, { note = it }, label = { Text("Notatka") }, minLines = 3)
            }
        },
        confirmButton = {
            Button(onClick = { onSave(horse.trim(), type.trim().ifBlank { "Wpis" }, note.trim()) }) { Text("Zapisz") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } }
    )
}


@Composable
private fun TrainingScreen(
    horses: List<Pair<String, String>>,
    riderId: String?,
    state: pl.equivetra.app.feature.training.TrainingUiState,
    modifier: Modifier = Modifier,
    onDelete: (String) -> Unit
) {
    val horseNames = remember(horses) { horses.toMap() }
    Column(modifier.fillMaxSize().padding(18.dp)) {
        Text("Treningi", color = TextMain, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Ustrukturyzowany zapis pracy konkretnej pary koń–jeździec.", color = Muted)
        Spacer(Modifier.height(12.dp))
        if (riderId == null) Text("Najpierw utwórz profil jeźdźca w zakładce Profil.", color = Gold)
        if (horses.isEmpty()) Text("Najpierw dodaj konia w zakładce Konie.", color = Gold)
        if (state.isLoading) CircularProgressIndicator(color = Gold)
        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (state.sessions.isEmpty() && !state.isLoading) Text("Brak zapisanych treningów.", color = Muted)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.sessions, key = { it.id }) { session ->
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        val date = session.occurredAt.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
                        Text(date, color = Gold, fontWeight = FontWeight.SemiBold)
                        Text(horseNames[session.horseId] ?: "Koń usunięty lub niedostępny", color = TextMain, fontWeight = FontWeight.Bold)
                        Text(listOfNotNull(session.discipline, session.intensity, session.durationMinutes?.let { "$it min" }).joinToString(" • "), color = Muted)
                        if (session.objectives.isNotEmpty()) Text("Cele: " + session.objectives.joinToString(", "), color = Muted)
                        session.notes?.let { Text(it, color = Muted) }
                        TextButton(onClick = { onDelete(session.id) }, enabled = !state.isSaving) { Text("Usuń trening", color = Gold) }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrainingDialog(
    horses: List<Pair<String, String>>,
    riderId: String?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, Int?, String?, String?, List<String>, String?) -> Unit
) {
    var selectedHorseId by remember(horses) { mutableStateOf(horses.firstOrNull()?.first.orEmpty()) }
    var horseMenu by remember { mutableStateOf(false) }
    var duration by remember { mutableStateOf("") }
    var discipline by remember { mutableStateOf("") }
    var intensity by remember { mutableStateOf("") }
    var objectives by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    val selectedName = horses.firstOrNull { it.first == selectedHorseId }?.second.orEmpty()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nowy trening") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Box {
                    OutlinedButton(onClick = { horseMenu = true }, enabled = horses.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
                        Text(if (selectedName.isBlank()) "Wybierz konia" else selectedName)
                    }
                    DropdownMenu(expanded = horseMenu, onDismissRequest = { horseMenu = false }) {
                        horses.forEach { (id, name) ->
                            DropdownMenuItem(text = { Text(name) }, onClick = { selectedHorseId = id; horseMenu = false })
                        }
                    }
                }
                OutlinedTextField(duration, { duration = it.filter(Char::isDigit).take(3) }, label = { Text("Czas trwania (min)") }, singleLine = true)
                OutlinedTextField(discipline, { discipline = it }, label = { Text("Dyscyplina") }, singleLine = true)
                OutlinedTextField(intensity, { intensity = it }, label = { Text("Intensywność") }, singleLine = true)
                OutlinedTextField(objectives, { objectives = it }, label = { Text("Cele (oddziel przecinkami)") }, singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("Notatki") }, minLines = 2)
                if (riderId == null) Text("Najpierw zapisz profil jeźdźca.", color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedHorseId, duration.toIntOrNull()?.takeIf { it > 0 }, discipline, intensity, objectives.split(",").map(String::trim).filter(String::isNotBlank), notes) },
                enabled = selectedHorseId.isNotBlank() && riderId != null && !isSaving
            ) { Text(if (isSaving) "Zapisywanie…" else "Zapisz trening") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } }
    )
}

@Composable
private fun ResearchLibraryScreen(repository: ResearchSourceRepository, modifier: Modifier = Modifier) {
    var sources by remember { mutableStateOf<List<ResearchSourceEntity>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showAdd by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    suspend fun refresh() {
        isLoading = true
        try { sources = repository.getAll(); error = null }
        catch (e: Exception) { error = "Nie udało się odczytać biblioteki." }
        finally { isLoading = false }
    }
    LaunchedEffect(repository) { refresh() }
    Column(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text("Centrum wiedzy", color = TextMain, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Lokalna biblioteka materiałów i źródeł", color = Muted)
            }
            Button(onClick = { showAdd = true }) { Text("Dodaj") }
        }
        InfoCard("PRYWATNOŚĆ", "Dane pozostają na urządzeniu", "W tej wersji zapisujesz własne źródła. Wyszukiwanie internetowe i synchronizacja zostaną podłączone po wdrożeniu bezpiecznego uwierzytelniania.")
        if (isLoading) CircularProgressIndicator(color = Gold)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (sources.isEmpty() && !isLoading) Text("Biblioteka jest pusta. Dodaj pierwszy materiał, aby rozpocząć własną bazę wiedzy.", color = Muted)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(sources, key = { it.id }) { source ->
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(source.title, color = TextMain, fontWeight = FontWeight.Bold)
                        Text(source.domain ?: source.url, color = Gold, style = MaterialTheme.typography.labelMedium)
                        if (source.summary.isNotBlank()) Text(source.summary, color = Muted)
                        TextButton(onClick = { scope.launch { repository.delete(source.id); refresh() } }) { Text("Usuń z biblioteki", color = Gold) }
                    }
                }
            }
        }
    }
    if (showAdd) ResearchSourceDialog(
        onDismiss = { showAdd = false },
        onSave = { title, url, summary ->
            scope.launch {
                try {
                    val parsed = URI(url)
                    repository.save(ResearchSourceEntity(UUID.randomUUID().toString(), title, url, parsed.host?.removePrefix("www."), summary, System.currentTimeMillis(), System.currentTimeMillis()))
                    refresh()
                    showAdd = false
                } catch (e: Exception) { error = "Nie udało się zapisać źródła. Sprawdź adres HTTPS." }
            }
        }
    )
}

@Composable
private fun ResearchSourceDialog(onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    val validUrl = runCatching { URI(url.trim()) }.getOrNull()?.let { it.scheme == "https" && !it.host.isNullOrBlank() } == true
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Dodaj źródło") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Tytuł materiału *") }, singleLine = true)
                OutlinedTextField(url, { url = it }, label = { Text("Adres HTTPS *") }, singleLine = true)
                OutlinedTextField(summary, { summary = it }, label = { Text("Notatka / streszczenie") }, minLines = 3)
                Text("Zapisywane są wyłącznie materiały dodane świadomie przez Ciebie.", color = Muted, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { Button(onClick = { onSave(title.trim(), url.trim(), summary.trim()) }, enabled = title.isNotBlank() && validUrl) { Text("Zapisz źródło") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } }
    )
}
