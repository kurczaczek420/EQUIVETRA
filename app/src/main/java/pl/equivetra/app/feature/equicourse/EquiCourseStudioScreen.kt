package pl.equivetra.app.feature.equicourse

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import pl.equivetra.app.data.repository.ArenaLayoutRepository
import pl.equivetra.app.domain.model.ArenaLayout
import pl.equivetra.app.domain.model.ArenaObstacle
import pl.equivetra.app.domain.model.ArenaLayoutValidator
import pl.equivetra.app.domain.model.ObstacleKind
import java.util.UUID
import kotlin.math.hypot
import kotlin.math.roundToInt

private val StudioBg = Color(0xFF101513)
private val StudioGold = Color(0xFFC6A56A)
private val StudioText = Color(0xFFE7E5DE)
private val StudioMuted = Color(0xFFA8B0A8)
private val ArenaSurface = Color(0xFF263B31)

/** Offline-first 2D arena editor. It creates no sample plans or horse/rider records. */
@Composable
fun EquiCourseStudioScreen(repository: ArenaLayoutRepository, modifier: Modifier = Modifier) {
    var name by remember { mutableStateOf("Nowy układ") }
    var widthText by remember { mutableStateOf("20") }
    var lengthText by remember { mutableStateOf("40") }
    val obstacles = remember { mutableStateListOf<ArenaObstacle>() }
    val savedLayouts = remember { mutableStateListOf<ArenaLayout>() }
    val undo = remember { mutableStateListOf<List<ArenaObstacle>>() }
    val redo = remember { mutableStateListOf<List<ArenaObstacle>>() }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var draftId by remember { mutableStateOf(UUID.randomUUID().toString()) }
    var snapToGrid by remember { mutableStateOf(true) }
    var measureMode by remember { mutableStateOf(false) }
    var measureStart by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var measurement by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    fun rememberUndo() {
        undo.add(obstacles.toList())
        if (undo.size > 40) undo.removeAt(0)
        redo.clear()
    }
    fun replaceItems(items: List<ArenaObstacle>) {
        obstacles.clear()
        obstacles.addAll(items)
    }
    fun addObstacle(kind: ObstacleKind) {
        rememberUndo()
        val dimensions = when (kind) {
            ObstacleKind.GROUND_POLE -> 300 to 12
            ObstacleKind.CAVALETTI -> 300 to 45
            ObstacleKind.CONE, ObstacleKind.DRESSAGE_MARKER -> 35 to 35
            ObstacleKind.OXER, ObstacleKind.COMBINATION -> 180 to 100
            else -> 100 to 40
        }
        val item = ArenaObstacle(
            id = UUID.randomUUID().toString(),
            kind = kind,
            centerXRatio = 0.5,
            centerYRatio = 0.5,
            rotationDegrees = 0.0,
            widthCm = dimensions.first,
            depthCm = dimensions.second,
            label = kind.name.lowercase().replace('_', ' ')
        )
        obstacles.add(item)
        selectedId = item.id
        status = "Dodano element. Przeciągnij go na właściwe miejsce."
    }
    fun loadLayout(layout: ArenaLayout) {
        name = layout.name
        widthText = (layout.widthCm / 100.0).toString().removeSuffix(".0")
        lengthText = (layout.lengthCm / 100.0).toString().removeSuffix(".0")
        replaceItems(layout.obstacles)
        editingId = layout.id
        selectedId = null
        undo.clear()
        redo.clear()
        measureStart = null
        measurement = null
        status = "Wczytano układ do edycji."
    }

    LaunchedEffect(repository) {
        try {
            savedLayouts.clear()
            savedLayouts.addAll(repository.getAll())
        } catch (_: Exception) {
            status = "Nie udało się odczytać lokalnych układów."
        } finally {
            isLoading = false
        }
    }

    val widthCm = (widthText.toDoubleOrNull()?.times(100.0) ?: 0.0).roundToInt()
    val lengthCm = (lengthText.toDoubleOrNull()?.times(100.0) ?: 0.0).roundToInt()
    val current = ArenaLayout(editingId ?: draftId, name, widthCm, lengthCm, obstacles.toList())
    val validation = ArenaLayoutValidator.validate(current)
    val selected = obstacles.firstOrNull { it.id == selectedId }

    Column(
        modifier.fillMaxSize().background(StudioBg).verticalScroll(rememberScrollState()).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Text("EquiCourse Studio", color = StudioText, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Edytor placu 2D • zapis w Room • działa offline", color = StudioMuted)
        OutlinedTextField(
            value = name, onValueChange = { name = it }, label = { Text("Nazwa układu") },
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = widthText, onValueChange = { widthText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }.replace(',', '.').take(6) },
                label = { Text("Szerokość (m)") }, modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true
            )
            OutlinedTextField(
                value = lengthText, onValueChange = { lengthText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }.replace(',', '.').take(6) },
                label = { Text("Długość (m)") }, modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true
            )
        }
        Text("Biblioteka przeszkód", color = StudioGold, style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf(ObstacleKind.GROUND_POLE, ObstacleKind.CAVALETTI, ObstacleKind.CROSS_RAIL, ObstacleKind.VERTICAL).forEach { kind ->
                OutlinedButton(onClick = { addObstacle(kind) }, contentPadding = PaddingValues(horizontal = 7.dp, vertical = 4.dp)) {
                    Text(when (kind) {
                        ObstacleKind.GROUND_POLE -> "Drąg"
                        ObstacleKind.CAVALETTI -> "Cavaletti"
                        ObstacleKind.CROSS_RAIL -> "Koperta"
                        else -> "Pion"
                    }, maxLines = 1)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { addObstacle(ObstacleKind.OXER) }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) { Text("Oxer") }
            OutlinedButton(onClick = { addObstacle(ObstacleKind.CONE) }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) { Text("Pachołek") }
            OutlinedButton(
                onClick = {
                    if (undo.isNotEmpty()) {
                        redo.add(obstacles.toList())
                        replaceItems(undo.removeAt(undo.lastIndex))
                        selectedId = null
                    }
                }, enabled = undo.isNotEmpty(), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) { Text("Cofnij") }
            OutlinedButton(
                onClick = {
                    if (redo.isNotEmpty()) {
                        undo.add(obstacles.toList())
                        replaceItems(redo.removeAt(redo.lastIndex))
                    }
                }, enabled = redo.isNotEmpty(), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) { Text("Ponów") }
        }
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Checkbox(checked = snapToGrid, onCheckedChange = { snapToGrid = it })
            Text("Przyciągaj do siatki co 1 m", color = StudioMuted)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = {
                measureMode = !measureMode
                measureStart = null
                measurement = null
            }) { Text(if (measureMode) "Zakończ pomiar" else "Mierz odległość", color = StudioGold) }
        }
        Canvas(
            modifier = Modifier.fillMaxWidth()
                .heightIn(max = 340.dp)
                .aspectRatio((widthCm.toFloat() / lengthCm.coerceAtLeast(1)).coerceIn(0.25f, 4f))
                .background(ArenaSurface, RoundedCornerShape(12.dp))
                .pointerInput(measureMode, widthCm, lengthCm) {
                    detectTapGestures { point ->
                        val xRatio = (point.x / size.width).toDouble()
                        val yRatio = (point.y / size.height).toDouble()
                        if (measureMode) {
                            val first = measureStart
                            if (first == null) {
                                measureStart = xRatio to yRatio
                                measurement = "Wybierz drugi punkt na planszy."
                            } else {
                                val dx = (xRatio - first.first) * widthCm
                                val dy = (yRatio - first.second) * lengthCm
                                val meters = hypot(dx, dy) / 100.0
                                measurement = "Odległość: " + String.format(java.util.Locale("pl", "PL"), "%.2f m", meters)
                                measureStart = null
                            }
                        } else {
                            val hit = obstacles.minByOrNull {
                                hypot(it.centerXRatio * size.width - point.x, it.centerYRatio * size.height - point.y)
                            }
                            selectedId = hit?.takeIf {
                                hypot(it.centerXRatio * size.width - point.x, it.centerYRatio * size.height - point.y) < 48.0
                            }?.id
                        }
                    }
                }
                .pointerInput(measureMode, snapToGrid, widthCm, lengthCm) {
                    detectDragGestures(
                        onDragStart = { point ->
                            if (!measureMode) {
                                val hit = obstacles.minByOrNull {
                                    hypot(it.centerXRatio * size.width - point.x, it.centerYRatio * size.height - point.y)
                                }
                                selectedId = hit?.takeIf {
                                    hypot(it.centerXRatio * size.width - point.x, it.centerYRatio * size.height - point.y) < 56.0
                                }?.id
                                if (selectedId != null) rememberUndo()
                            }
                        },
                        onDrag = { change, amount ->
                            change.consume()
                            val id = selectedId ?: return@detectDragGestures
                            val index = obstacles.indexOfFirst { it.id == id }
                            if (index >= 0 && size.width > 0 && size.height > 0) {
                                val old = obstacles[index]
                                var x = old.centerXRatio + amount.x / size.width
                                var y = old.centerYRatio + amount.y / size.height
                                if (snapToGrid && widthCm > 0 && lengthCm > 0) {
                                    x = ((x * widthCm / 100.0).roundToInt() * 100.0 / widthCm)
                                    y = ((y * lengthCm / 100.0).roundToInt() * 100.0 / lengthCm)
                                }
                                val radians = Math.toRadians(old.rotationDegrees)
                                val halfWidth = (kotlin.math.abs(kotlin.math.cos(radians)) * old.widthCm +
                                    kotlin.math.abs(kotlin.math.sin(radians)) * old.depthCm) / 2.0
                                val halfDepth = (kotlin.math.abs(kotlin.math.sin(radians)) * old.widthCm +
                                    kotlin.math.abs(kotlin.math.cos(radians)) * old.depthCm) / 2.0
                                val minX = (halfWidth / widthCm).coerceAtMost(0.5)
                                val minY = (halfDepth / lengthCm).coerceAtMost(0.5)
                                obstacles[index] = old.copy(
                                    centerXRatio = x.coerceIn(minX, 1.0 - minX),
                                    centerYRatio = y.coerceIn(minY, 1.0 - minY)
                                )
                            }
                        }
                    )
                }
        ) {
            for (i in 0..10) {
                val x = size.width * i / 10f
                val y = size.height * i / 10f
                drawLine(Color(0x557F9A88), Offset(x, 0f), Offset(x, size.height), 1f)
                drawLine(Color(0x557F9A88), Offset(0f, y), Offset(size.width, y), 1f)
            }
            obstacles.forEach { item ->
                val center = Offset((item.centerXRatio * size.width).toFloat(), (item.centerYRatio * size.height).toFloat())
                val obstacleWidth = (item.widthCm.toFloat() / widthCm.coerceAtLeast(1) * size.width).coerceIn(8f, size.width * 0.45f)
                val obstacleDepth = (item.depthCm.toFloat() / lengthCm.coerceAtLeast(1) * size.height).coerceIn(6f, size.height * 0.3f)
                rotate(item.rotationDegrees.toFloat(), center) {
                    drawRect(
                        color = if (item.id == selectedId) StudioGold else Color(0xFFE8E1CF),
                        topLeft = Offset(center.x - obstacleWidth / 2f, center.y - obstacleDepth / 2f),
                        size = androidx.compose.ui.geometry.Size(obstacleWidth, obstacleDepth)
                    )
                }
                if (item.id == selectedId) {
                    drawCircle(StudioGold, radius = 13f, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
                    val radians = Math.toRadians(item.rotationDegrees)
                    val arrowEnd = Offset(center.x + (kotlin.math.cos(radians) * 32).toFloat(), center.y + (kotlin.math.sin(radians) * 32).toFloat())
                    drawLine(StudioGold, center, arrowEnd, strokeWidth = 3f)
                }
            }
            measureStart?.let { point ->
                drawCircle(Color(0xFFFFD98A), 8f, Offset((point.first * size.width).toFloat(), (point.second * size.height).toFloat()))
            }
        }
        Text(
            if (measureMode) "Tryb pomiaru: wskaż dwa punkty na placu." else "Dotknij przeszkodę, aby ją wybrać. Strzałka pokazuje orientację elementu.",
            color = StudioMuted, style = MaterialTheme.typography.bodySmall
        )
        measurement?.let { Text(it, color = StudioGold, fontWeight = FontWeight.SemiBold) }
        if (selected != null) {
            Text("Wybrano: " + selected.label, color = StudioGold, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    val index = obstacles.indexOfFirst { it.id == selected.id }
                    if (index >= 0) {
                        rememberUndo()
                        obstacles[index] = selected.copy(rotationDegrees = (selected.rotationDegrees + 15.0) % 360.0)
                    }
                }, modifier = Modifier.weight(1f)) { Text("Obróć 15°") }
                OutlinedButton(onClick = {
                    rememberUndo()
                    obstacles.removeAll { it.id == selected.id }
                    selectedId = null
                }, modifier = Modifier.weight(1f)) { Text("Usuń") }
            }
            Text("Szerokość: " + selected.widthCm + " cm", color = StudioMuted)
            Slider(
                value = selected.widthCm.toFloat().coerceIn(50f, 800f),
                onValueChange = { value ->
                    rememberUndo()
                    val index = obstacles.indexOfFirst { it.id == selected.id }
                    if (index >= 0) obstacles[index] = selected.copy(widthCm = value.roundToInt())
                },
                valueRange = 50f..800f
            )
            Text("Głębokość: " + selected.depthCm + " cm", color = StudioMuted)
            Slider(
                value = selected.depthCm.toFloat().coerceIn(10f, 500f),
                onValueChange = { value ->
                    rememberUndo()
                    val index = obstacles.indexOfFirst { it.id == selected.id }
                    if (index >= 0) obstacles[index] = selected.copy(depthCm = value.roundToInt())
                },
                valueRange = 10f..500f
            )
        }
        Button(
            onClick = {
                scope.launch {
                    try {
                        repository.save(current)
                        savedLayouts.clear()
                        savedLayouts.addAll(repository.getAll())
                        editingId = current.id
                        status = "Układ zapisany lokalnie."
                    } catch (error: Exception) {
                        status = error.message ?: "Nie udało się zapisać układu."
                    }
                }
            },
            enabled = validation.valid && name.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (editingId == null) "Zapisz układ" else "Zapisz zmiany") }
        OutlinedButton(
            onClick = {
                name = "Nowy układ"
                widthText = "20"
                lengthText = "40"
                replaceItems(emptyList())
                editingId = null
                draftId = UUID.randomUUID().toString()
                selectedId = null
                undo.clear()
                redo.clear()
                status = "Nowy, pusty plan."
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Nowy pusty układ") }
        if (!validation.valid) Text(validation.errors.firstOrNull().orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        status?.let { Text(it, color = StudioMuted, style = MaterialTheme.typography.bodySmall) }
        Text("Zapisane układy", color = StudioText, fontWeight = FontWeight.SemiBold)
        if (isLoading) CircularProgressIndicator()
        if (!isLoading && savedLayouts.isEmpty()) Text("Nie zapisano jeszcze żadnego układu.", color = StudioMuted)
        savedLayouts.forEach { layout ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { loadLayout(layout) }, modifier = Modifier.weight(1f)) {
                    Text(layout.name + " • " + layout.obstacles.size + " elementów", color = StudioGold)
                }
                TextButton(onClick = {
                    scope.launch {
                        repository.delete(layout.id)
                        savedLayouts.removeAll { it.id == layout.id }
                        if (editingId == layout.id) editingId = null
                        status = "Usunięto zapisany układ."
                    }
                }) { Text("Usuń", color = StudioMuted) }
            }
        }
    }
}
