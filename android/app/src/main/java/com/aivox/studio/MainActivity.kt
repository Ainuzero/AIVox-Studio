package com.aivox.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aivox.studio.audio.AudioPreviewEngine
import com.aivox.studio.project.*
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

private val Bg = Color(0xFF111318)
private val Panel = Color(0xFF1B1F27)
private val Accent = Color(0xFF9290B5)
private val Muted = Color(0xFFA1A7B3)
private val TrackColors = listOf(0xFF7896A8.toInt(), 0xFF8C9B83.toInt(), 0xFF9B8DA8.toInt(), 0xFFB18F78.toInt(), 0xFF6F9B99.toInt())

@Composable
private fun AIVoxApp() {
    val context = LocalContext.current
    val library = remember { ProjectLibrary(File(context.filesDir, "projects")) }
    val engine = remember(context) { AudioPreviewEngine(context) }
    val scope = rememberCoroutineScope()
    val tracks = remember { mutableStateListOf<ProjectTrack>() }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var tempo by remember { mutableIntStateOf(120) }
    var projectId by remember { mutableStateOf<String?>(null) }
    var projectName by remember { mutableStateOf("New Project") }
    var entries by remember { mutableStateOf(emptyList<ProjectLibrary.Entry>()) }
    var playing by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Membuka project…") }
    var libraryOpen by remember { mutableStateOf(false) }
    var newProjectOpen by remember { mutableStateOf(false) }
    var newProjectName by remember { mutableStateOf("New Project") }
    var renameOpen by remember { mutableStateOf(false) }
    var renameName by remember { mutableStateOf("") }
    var trackRenameOpen by remember { mutableStateOf(false) }
    var trackRename by remember { mutableStateOf("") }
    val selected = tracks.firstOrNull { it.id == selectedId } ?: tracks.firstOrNull()

    DisposableEffect(engine) { onDispose { engine.stop() } }

    fun applyProject(entry: ProjectLibrary.Entry, document: ProjectDocument) {
        engine.stop()
        playing = false
        projectId = entry.id
        projectName = document.metadata.name
        tempo = document.metadata.tempoBpm
        tracks.clear()
        tracks.addAll(document.normalizedTracks())
        selectedId = tracks.firstOrNull()?.id
        status = "Project loaded • multitrack"
    }
    fun updateTrack(id: String, update: (ProjectTrack) -> ProjectTrack) {
        val index = tracks.indexOfFirst { it.id == id }
        if (index >= 0) tracks[index] = update(tracks[index])
    }
    fun saveProject() {
        val id = projectId ?: return
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    library.save(ProjectDocument(ProjectMetadata(id, projectName, tempoBpm = tempo), tracks = tracks.toList()))
                    library.list()
                }
            }.onSuccess { entries = it; status = "Saved locally" }
                .onFailure { status = "Save failed" }
        }
    }

    LaunchedEffect(Unit) {
        runCatching {
            withContext(Dispatchers.IO) {
                val list = library.list()
                val entry = list.firstOrNull() ?: library.create("New Project")
                entry to library.open(entry.id)
            }
        }.onSuccess { (entry, document) ->
            applyProject(entry, document)
            entries = withContext(Dispatchers.IO) { library.list() }
        }.onFailure { status = "Project library error" }
    }
    LaunchedEffect(tempo, tracks.toList(), projectId, projectName) {
        val id = projectId ?: return@LaunchedEffect
        if (tracks.isEmpty()) return@LaunchedEffect
        delay(700)
        runCatching {
            withContext(Dispatchers.IO) {
                library.save(ProjectDocument(ProjectMetadata(id, projectName, tempoBpm = tempo), tracks = tracks.toList()))
                library.list()
            }
        }.onSuccess { entries = it; status = "Autosaved • local" }
            .onFailure { status = "Autosave failed" }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, secondary = Color(0xFF78A9A2), background = Bg, surface = Panel)) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            Column(
                Modifier.fillMaxSize().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("AIVOX STUDIO", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(projectName, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("M3 • Multitrack studio", color = Muted, fontSize = 13.sp)

                Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("TEMPO", color = Muted, fontSize = 11.sp)
                            Text("$tempo BPM", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.weight(1f))
                        OutlinedButton(onClick = { tempo = (tempo - 1).coerceAtLeast(20) }) { Text("−") }
                        OutlinedButton(onClick = { tempo = (tempo + 1).coerceAtMost(300) }) { Text("+") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(onClick = { libraryOpen = true }, modifier = Modifier.weight(1f)) { Text("PROJECTS") }
                        Button(onClick = { saveProject() }, modifier = Modifier.weight(1f)) { Text("SAVE") }
                        Button(onClick = {
                            if (playing) {
                                engine.stop(); playing = false; status = "Playback stopped"
                            } else if (TrackMixPolicy.audible(tracks).isEmpty()) {
                                status = "Tambahkan note pada track yang tidak mute"
                            } else runCatching { engine.play(tempo, tracks.toList()) }
                                .onSuccess { playing = true; status = "Multitrack preview playing" }
                                .onFailure { playing = false; status = "Audio start failed" }
                        }, modifier = Modifier.weight(1f)) { Text(if (playing) "STOP" else "PLAY") }
                    }
                    TextButton(onClick = { renameName = projectName; renameOpen = true }) { Text("RENAME PROJECT", color = Muted) }
                }

                Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("TRACKS", color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text("${tracks.size}/${ProjectDocument.MAX_TRACKS}", color = Muted, fontSize = 11.sp)
                    }
                    tracks.forEachIndexed { index, track ->
                        val active = track.id == selected?.id
                        Column(Modifier.fillMaxWidth().background(if (active) Color(0xFF292B36) else Color(0xFF20232B), RoundedCornerShape(12.dp)).padding(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { selectedId = track.id }) {
                                    Text("${index + 1}. ${track.name}", color = Color(track.colorArgb), fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(Modifier.weight(1f))
                                Text("${track.notes.size} notes", color = Muted, fontSize = 10.sp)
                                TextButton(onClick = { selectedId = track.id; trackRename = track.name; trackRenameOpen = true }) { Text("EDIT", color = Muted) }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("VOL", color = Muted, fontSize = 10.sp)
                                Slider(track.volume, { value -> updateTrack(track.id) { it.copy(volume = value) } }, Modifier.weight(1f))
                                Text("${(track.volume * 100).toInt()}%", color = Muted, fontSize = 10.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("PAN", color = Muted, fontSize = 10.sp)
                                Slider(track.pan, { value -> updateTrack(track.id) { it.copy(pan = value) } }, Modifier.weight(1f), valueRange = -1f..1f)
                                TextButton(onClick = { updateTrack(track.id) { it.copy(muted = !it.muted) } }) {
                                    Text(if (track.muted) "MUTED" else "MUTE", color = if (track.muted) Color(0xFFD58D8D) else Muted)
                                }
                                TextButton(onClick = { updateTrack(track.id) { it.copy(solo = !it.solo) } }) {
                                    Text(if (track.solo) "SOLO ON" else "SOLO", color = if (track.solo) Accent else Muted)
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (tracks.size < ProjectDocument.MAX_TRACKS) {
                                    val n = tracks.size + 1
                                    val track = ProjectTrack(
                                        name = "Track $n",
                                        colorArgb = TrackColors[(n - 1) % TrackColors.size],
                                        waveform = TrackWaveform.values()[(n - 1) % TrackWaveform.values().size]
                                    )
                                    tracks.add(track); selectedId = track.id; status = "Track added"
                                }
                            }, enabled = tracks.size < ProjectDocument.MAX_TRACKS, modifier = Modifier.weight(1f)
                        ) { Text("+ ADD TRACK") }
                        OutlinedButton(
                            onClick = {
                                selected?.let { active ->
                                    if (tracks.size > 1) {
                                        tracks.remove(active); selectedId = tracks.firstOrNull()?.id; status = "Track removed"
                                    }
                                }
                            }, enabled = tracks.size > 1, modifier = Modifier.weight(1f)
                        ) { Text("REMOVE SELECTED") }
                    }
                }

                selected?.let { track ->
                    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("PIANO ROLL", color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.weight(1f))
                            Text(track.name, color = Color(track.colorArgb), fontSize = 12.sp)
                        }
                        Text("Tap untuk tambah/hapus • tekan lama untuk memperpanjang note", color = Muted, fontSize = 11.sp)
                        PianoRoll(track.notes, { changed -> updateTrack(track.id) { it.copy(notes = changed) } }, Modifier.fillMaxWidth().height(250.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("BAR 1", color = Muted, fontSize = 10.sp); Text("BAR 2", color = Muted, fontSize = 10.sp)
                            Text("BAR 3", color = Muted, fontSize = 10.sp); Text("BAR 4", color = Muted, fontSize = 10.sp)
                        }
                    }
                }
                Text(status, color = Muted, fontSize = 11.sp)
            }
        }
    }

    if (libraryOpen) AlertDialog(
        onDismissRequest = { libraryOpen = false },
        title = { Text("Projects") },
        text = {
            Column {
                TextButton(onClick = { newProjectName = "New Project"; newProjectOpen = true; libraryOpen = false }) { Text("+ NEW PROJECT") }
                entries.forEach { entry ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = {
                            scope.launch {
                                runCatching { withContext(Dispatchers.IO) { library.open(entry.id) } }
                                    .onSuccess { applyProject(entry, it); libraryOpen = false }
                                    .onFailure { status = "Cannot open project" }
                            }
                        }, modifier = Modifier.weight(1f)) { Text("${entry.name} • ${entry.noteCount} notes") }
                        TextButton(onClick = {
                            scope.launch {
                                runCatching { withContext(Dispatchers.IO) { library.duplicate(entry.id) } }
                                    .onSuccess { entries = withContext(Dispatchers.IO) { library.list() } }
                                    .onFailure { status = "Duplicate failed" }
                            }
                        }) { Text("COPY") }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { libraryOpen = false }) { Text("CLOSE") } }
    )

    if (newProjectOpen) AlertDialog(
        onDismissRequest = { newProjectOpen = false },
        title = { Text("New project") },
        text = { TextField(newProjectName, { newProjectName = it.take(ProjectLibrary.MAX_NAME_LENGTH) }, singleLine = true) },
        confirmButton = {
            TextButton(onClick = {
                scope.launch {
                    runCatching { withContext(Dispatchers.IO) { library.create(newProjectName) } }
                        .onSuccess { applyProject(it, withContext(Dispatchers.IO) { library.open(it.id) }); entries = withContext(Dispatchers.IO) { library.list() } }
                        .onFailure { status = "Project creation failed" }
                }
                newProjectOpen = false
            }) { Text("CREATE") }
        },
        dismissButton = { TextButton(onClick = { newProjectOpen = false }) { Text("CANCEL") } }
    )

    if (renameOpen) AlertDialog(
        onDismissRequest = { renameOpen = false },
        title = { Text("Rename project") },
        text = { TextField(renameName, { renameName = it.take(ProjectLibrary.MAX_NAME_LENGTH) }, singleLine = true) },
        confirmButton = {
            TextButton(onClick = {
                val id = projectId
                if (id != null) scope.launch {
                    runCatching { withContext(Dispatchers.IO) { library.rename(id, renameName) } }
                        .onSuccess { projectName = it.name; entries = withContext(Dispatchers.IO) { library.list() } }
                        .onFailure { status = "Rename failed" }
                }
                renameOpen = false
            }) { Text("SAVE") }
        },
        dismissButton = { TextButton(onClick = { renameOpen = false }) { Text("CANCEL") } }
    )

    if (trackRenameOpen) AlertDialog(
        onDismissRequest = { trackRenameOpen = false },
        title = { Text("Rename track") },
        text = { TextField(trackRename, { trackRename = it.take(ProjectTrack.MAX_NAME_LENGTH) }, singleLine = true) },
        confirmButton = {
            TextButton(onClick = {
                selected?.let { track -> if (trackRename.isNotBlank()) updateTrack(track.id) { it.copy(name = trackRename.trim()) } }
                trackRenameOpen = false
            }) { Text("SAVE") }
        },
        dismissButton = { TextButton(onClick = { trackRenameOpen = false }) { Text("CANCEL") } }
    )
}

@Composable
private fun PianoRoll(notes: List<MidiNote>, onChange: (List<MidiNote>) -> Unit, modifier: Modifier = Modifier) {
    Canvas(modifier.pointerInput(notes) {
        detectTapGestures(
            onTap = { point ->
                val step = (point.x / (size.width / 16f)).toInt().coerceIn(0, 15)
                val row = (point.y / (size.height / 12f)).toInt().coerceIn(0, 11)
                val pitch = 84 - row
                val found = notes.firstOrNull { it.startStep == step && it.pitch == pitch }
                onChange(if (found == null) notes + MidiNote(step, pitch) else notes - found)
            },
            onLongPress = { point ->
                val step = (point.x / (size.width / 16f)).toInt().coerceIn(0, 15)
                val row = (point.y / (size.height / 12f)).toInt().coerceIn(0, 11)
                val pitch = 84 - row
                val index = notes.indexOfFirst { it.startStep == step && it.pitch == pitch }
                val changed = if (index < 0) notes + MidiNote(step, pitch, 2) else notes.toMutableList().also {
                    val old = it[index]; it[index] = old.copy(durationSteps = (old.durationSteps + 1).coerceAtMost(16 - old.startStep))
                }
                onChange(changed)
            }
        )
    }) {
        val cellW = size.width / 16f
        val cellH = size.height / 12f
        drawRect(Color(0xFF12141B))
        for (row in 0..12) drawLine(Color(0xFF343744), Offset(0f, row * cellH), Offset(size.width, row * cellH))
        for (col in 0..16) drawLine(if (col % 4 == 0) Color(0xFF68617F) else Color(0xFF292C37), Offset(col * cellW, 0f), Offset(col * cellW, size.height), strokeWidth = if (col % 4 == 0) 2f else 1f)
        notes.forEach { note ->
            val row = 84 - note.pitch
            if (row in 0..11) drawRect(Accent, Offset(note.startStep * cellW + 2f, row * cellH + 2f), Size(cellW * note.durationSteps - 4f, cellH - 4f))
        }
    }
}
