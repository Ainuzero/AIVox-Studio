package com.aivox.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.aivox.studio.audio.AudioPreviewEngine
import com.aivox.studio.project.MidiNote
import com.aivox.studio.project.ProjectDocument
import com.aivox.studio.project.ProjectLibrary
import com.aivox.studio.project.ProjectMetadata
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AIVoxApp() }
    }
}

private val Background = Color(0xFF111318)
private val Panel = Color(0xFF1B1F27)
private val Accent = Color(0xFF9290B5)
private val Muted = Color(0xFFA1A7B3)
private val Teal = Color(0xFF78A9A2)

@Composable
private fun AIVoxApp() {
    var tempo by remember { mutableStateOf(120) }
    var isPlaying by remember { mutableStateOf(false) }
    val notes = remember { mutableStateListOf<MidiNote>() }
    var saveMessage by remember { mutableStateOf("Membuka pustaka proyek…") }
    var currentProjectId by remember { mutableStateOf<String?>(null) }
    var currentProjectName by remember { mutableStateOf("New Project") }
    var projectEntries by remember { mutableStateOf(emptyList<ProjectLibrary.Entry>()) }
    var showLibrary by remember { mutableStateOf(false) }
    var showRename by remember { mutableStateOf(false) }
    var renameValue by remember { mutableStateOf("") }
    var showNewProject by remember { mutableStateOf(false) }
    var newProjectValue by remember { mutableStateOf("New Project") }
    val context = LocalContext.current
    val library = remember { ProjectLibrary(File(context.filesDir, "projects")) }
    val audioEngine = remember(context) { AudioPreviewEngine(context) }
    val scope = rememberCoroutineScope()

    DisposableEffect(audioEngine) {
        onDispose { audioEngine.stop() }
    }

    fun applyDocument(entry: ProjectLibrary.Entry, document: ProjectDocument) {
        audioEngine.stop()
        isPlaying = false
        currentProjectId = entry.id
        currentProjectName = document.metadata.name
        tempo = document.metadata.tempoBpm
        notes.clear()
        notes.addAll(document.notes)
        saveMessage = "Project dibuka • tersimpan lokal"
    }

    LaunchedEffect(Unit) {
        runCatching {
            withContext(Dispatchers.IO) {
                val entries = library.list()
                val entry = entries.firstOrNull() ?: library.create("New Project")
                entry to library.open(entry.id)
            }
        }.onSuccess { (entry, document) ->
            applyDocument(entry, document)
            projectEntries = withContext(Dispatchers.IO) { library.list() }
        }.onFailure {
            saveMessage = "Gagal membuka pustaka proyek"
        }
    }

    LaunchedEffect(tempo, notes.toList(), currentProjectId, currentProjectName) {
        val id = currentProjectId ?: return@LaunchedEffect
        delay(650)
        runCatching {
            withContext(Dispatchers.IO) {
                library.save(
                    ProjectDocument(
                        metadata = ProjectMetadata(id, currentProjectName, tempoBpm = tempo),
                        notes = notes.toList()
                    )
                )
                library.list()
            }
        }.onSuccess {
            projectEntries = it
            saveMessage = "Autosaved • tersimpan di perangkat"
        }.onFailure {
            saveMessage = "Autosave gagal • periksa ruang penyimpanan"
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Accent,
        secondary = Teal,
        background = Background,
        surface = Panel
    )) {
        Surface(modifier = Modifier.fillMaxSize(), color = Background) {
            Column(
                modifier = Modifier.fillMaxSize().background(Background)
                    .statusBarsPadding().navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("AIVOX STUDIO", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(currentProjectName, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Text("M2 • Piano roll & audio preview", color = Muted, fontSize = 13.sp)
                }

                Column(
                    modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("TEMPO", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("$tempo BPM", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = { tempo = (tempo - 1).coerceAtLeast(20) },
                            modifier = Modifier.width(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF252A34)),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("−", fontSize = 20.sp) }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = { tempo = (tempo + 1).coerceAtMost(300) },
                            modifier = Modifier.width(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF252A34)),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("+", fontSize = 20.sp) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { showLibrary = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF252A34)),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("PROJECTS") }
                        Button(
                            onClick = {
                                val id = currentProjectId
                                if (id != null) scope.launch {
                                    runCatching {
                                        withContext(Dispatchers.IO) {
                                            library.save(ProjectDocument(ProjectMetadata(id, currentProjectName, tempoBpm = tempo), notes.toList()))
                                            library.list()
                                        }
                                    }.onSuccess { projectEntries = it; saveMessage = "Project berhasil disimpan" }
                                        .onFailure { saveMessage = "Gagal menyimpan project" }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("SAVE") }
                        Button(
                            onClick = {
                                if (isPlaying) {
                                    audioEngine.stop()
                                    isPlaying = false
                                    saveMessage = "Playback dihentikan"
                                } else if (notes.isEmpty()) {
                                    saveMessage = "Tambahkan note sebelum PLAY"
                                } else {
                                    runCatching { audioEngine.play(tempo, notes.toList()) }
                                        .onSuccess { isPlaying = true; saveMessage = "Audio preview aktif" }
                                        .onFailure { isPlaying = false; saveMessage = "Audio tidak dapat dimulai" }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF343448)),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text(if (isPlaying) "STOP" else "PLAY") }
                    }
                    TextButton(onClick = { renameValue = currentProjectName; showRename = true }) {
                        Text("RENAME PROJECT", color = Muted)
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("PIANO ROLL", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(Modifier.weight(1f))
                        Text("${notes.size} notes", color = Accent, fontSize = 12.sp)
                    }
                    Text("Tap untuk tambah/hapus • tekan lama untuk panjangkan note", color = Muted, fontSize = 11.sp)
                    PianoRoll(notes = notes, modifier = Modifier.fillMaxWidth().height(250.dp))
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("BAR 1", color = Muted, fontSize = 10.sp)
                        Text("BAR 2", color = Muted, fontSize = 10.sp)
                        Text("BAR 3", color = Muted, fontSize = 10.sp)
                        Text("BAR 4", color = Muted, fontSize = 10.sp)
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("TRACKS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("01  •  Instrument  •  MIDI", color = Teal, fontSize = 13.sp)
                    Text("Sine preview • 44.1/48 kHz device route", color = Muted, fontSize = 11.sp)
                }
                Text(saveMessage, color = Muted, fontSize = 11.sp)
            }
        }
    }

    if (showLibrary) {
        AlertDialog(
            onDismissRequest = { showLibrary = false },
            title = { Text("Your projects") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { newProjectValue = "New Project"; showNewProject = true; showLibrary = false }) {
                        Text("+ NEW PROJECT")
                    }
                    if (projectEntries.isEmpty()) Text("Belum ada project", color = Muted)
                    projectEntries.forEach { entry ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = {
                                    scope.launch {
                                        runCatching { withContext(Dispatchers.IO) { library.open(entry.id) } }
                                            .onSuccess { applyDocument(entry, it); showLibrary = false }
                                            .onFailure { saveMessage = "Project tidak bisa dibuka" }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("${entry.name}\n${entry.tempoBpm} BPM • ${entry.noteCount} notes")
                            }
                            TextButton(onClick = {
                                scope.launch {
                                    runCatching {
                                        withContext(Dispatchers.IO) { library.duplicate(entry.id) }
                                    }.onSuccess {
                                        projectEntries = withContext(Dispatchers.IO) { library.list() }
                                        saveMessage = "Project berhasil diduplikasi"
                                    }.onFailure { saveMessage = "Gagal menduplikasi project" }
                                }
                            }) { Text("COPY") }
                            TextButton(onClick = {
                                scope.launch {
                                    val removed = runCatching { withContext(Dispatchers.IO) { library.delete(entry.id) } }.getOrDefault(false)
                                    projectEntries = withContext(Dispatchers.IO) { library.list() }
                                    if (currentProjectId == entry.id && removed) {
                                        val next = projectEntries.firstOrNull()
                                        if (next != null) {
                                            val document = withContext(Dispatchers.IO) { library.open(next.id) }
                                            applyDocument(next, document)
                                        } else {
                                            val created = withContext(Dispatchers.IO) { library.create("New Project") }
                                            applyDocument(created, withContext(Dispatchers.IO) { library.open(created.id) })
                                            projectEntries = withContext(Dispatchers.IO) { library.list() }
                                        }
                                    }
                                }
                            }) { Text("DEL") }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLibrary = false }) { Text("CLOSE") } }
        )
    }

    if (showNewProject) {
        AlertDialog(
            onDismissRequest = { showNewProject = false },
            title = { Text("Create project") },
            text = { TextField(value = newProjectValue, onValueChange = { newProjectValue = it.take(ProjectLibrary.MAX_NAME_LENGTH) }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        runCatching {
                            withContext(Dispatchers.IO) { library.create(newProjectValue) }
                        }.onSuccess { entry ->
                            applyDocument(entry, withContext(Dispatchers.IO) { library.open(entry.id) })
                            projectEntries = withContext(Dispatchers.IO) { library.list() }
                            saveMessage = "Project baru dibuat"
                        }.onFailure { saveMessage = "Nama project tidak valid" }
                    }
                    showNewProject = false
                }) { Text("CREATE") }
            },
            dismissButton = { TextButton(onClick = { showNewProject = false }) { Text("CANCEL") } }
        )
    }

    if (showRename) {
        AlertDialog(
            onDismissRequest = { showRename = false },
            title = { Text("Rename project") },
            text = { TextField(value = renameValue, onValueChange = { renameValue = it.take(ProjectLibrary.MAX_NAME_LENGTH) }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    val id = currentProjectId
                    if (id != null) scope.launch {
                        runCatching { withContext(Dispatchers.IO) { library.rename(id, renameValue) } }
                            .onSuccess {
                                currentProjectName = it.name
                                projectEntries = withContext(Dispatchers.IO) { library.list() }
                                saveMessage = "Project renamed"
                            }.onFailure { saveMessage = "Nama project tidak valid" }
                    }
                    showRename = false
                }) { Text("SAVE") }
            },
            dismissButton = { TextButton(onClick = { showRename = false }) { Text("CANCEL") } }
        )
    }
}

@Composable
private fun PianoRoll(notes: MutableList<MidiNote>, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier.pointerInput(notes) {
            detectTapGestures(
                onTap = { point ->
                    val stepWidth = size.width / 16f
                    val rowHeight = size.height / 12f
                    val step = (point.x / stepWidth).toInt().coerceIn(0, 15)
                    val row = (point.y / rowHeight).toInt().coerceIn(0, 11)
                    val pitch = 84 - row
                    val existing = notes.firstOrNull { it.startStep == step && it.pitch == pitch }
                    if (existing == null) notes.add(MidiNote(startStep = step, pitch = pitch))
                    else notes.remove(existing)
                },
                onLongPress = { point ->
                    val step = (point.x / (size.width / 16f)).toInt().coerceIn(0, 15)
                    val row = (point.y / (size.height / 12f)).toInt().coerceIn(0, 11)
                    val pitch = 84 - row
                    val index = notes.indexOfFirst { it.startStep == step && it.pitch == pitch }
                    if (index >= 0) {
                        val old = notes[index]
                        notes[index] = old.copy(durationSteps = (old.durationSteps + 1).coerceAtMost(16 - old.startStep))
                    } else {
                        notes.add(MidiNote(startStep = step, pitch = pitch, durationSteps = 2))
                    }
                }
            )
        }
    ) {
        val cellWidth = size.width / 16f
        val cellHeight = size.height / 12f
        drawRect(color = Color(0xFF12141B))
        for (row in 0..12) {
            val y = row * cellHeight
            drawLine(Color(0xFF343744), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        }
        for (column in 0..16) {
            val x = column * cellWidth
            val color = if (column % 4 == 0) Color(0xFF68617F) else Color(0xFF292C37)
            drawLine(color, Offset(x, 0f), Offset(x, size.height), strokeWidth = if (column % 4 == 0) 2f else 1f)
        }
        notes.forEach { note ->
            val row = 84 - note.pitch
            if (row in 0..11) {
                drawRect(
                    color = Accent,
                    topLeft = Offset(note.startStep * cellWidth + 2f, row * cellHeight + 2f),
                    size = Size(cellWidth * note.durationSteps - 4f, cellHeight - 4f)
                )
            }
        }
    }
}
