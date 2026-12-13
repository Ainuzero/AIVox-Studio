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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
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
import com.aivox.studio.project.ProjectFileStore
import com.aivox.studio.project.ProjectMetadata
import java.io.File
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AIVoxApp() }
    }
}

private val Background = Color(0xFF111318)
private val Panel = Color(0xFF1B1F27)
private val Accent = Color(0xFF8585A8)
private val Muted = Color(0xFFA1A7B3)

@Composable
private fun AIVoxApp() {
    var tempo by remember { mutableStateOf(120) }
    var isPlaying by remember { mutableStateOf(false) }
    val notes = remember { mutableStateListOf<MidiNote>() }
    var saveMessage by remember { mutableStateOf("Project belum disimpan") }
    val context = LocalContext.current
    val projectFile = remember { File(context.filesDir, "projects/untitled.aivx") }
    val projectStore = remember { ProjectFileStore() }
    val audioEngine = remember { AudioPreviewEngine() }
    DisposableEffect(audioEngine) {
        onDispose { audioEngine.stop() }
    }

    LaunchedEffect(Unit) {
        if (projectFile.exists()) {
            runCatching { projectStore.load(projectFile) }
                .onSuccess { document ->
                    tempo = document.metadata.tempoBpm
                    notes.clear()
                    notes.addAll(document.notes)
                    saveMessage = "Project berhasil dibuka"
                }
                .onFailure { saveMessage = "Project tidak dapat dibaca" }
        }
    }

    // Debounced autosave: rapid note edits are grouped into one disk write.
    LaunchedEffect(tempo, notes.toList()) {
        delay(700)
        runCatching {
            projectStore.save(
                projectFile,
                ProjectDocument(
                    metadata = ProjectMetadata(
                        projectId = "local-project",
                        name = "New Project",
                        tempoBpm = tempo
                    ),
                    notes = notes.toList()
                )
            )
        }.onSuccess { saveMessage = "Autosaved • tersimpan di perangkat" }
            .onFailure { saveMessage = "Autosave gagal" }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Accent,
        secondary = Color(0xFF6D9E98),
        background = Background,
        surface = Panel
    )) {
        Surface(modifier = Modifier.fillMaxSize(), color = Background) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Background)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("AIVOX STUDIO", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("New Project", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Text("M1 • Piano roll prototype", color = Muted, fontSize = 13.sp)
                }

                Column(
                    modifier = Modifier.fillMaxWidth()
                        .background(Panel, RoundedCornerShape(16.dp)).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("TEMPO", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("${tempo} BPM", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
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
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                runCatching {
                                    projectStore.save(
                                        projectFile,
                                        ProjectDocument(
                                            metadata = ProjectMetadata("local-project", "New Project", tempoBpm = tempo),
                                            notes = notes.toList()
                                        )
                                    )
                                }.onSuccess { saveMessage = "Project berhasil disimpan" }
                                    .onFailure { saveMessage = "Gagal menyimpan project" }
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
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF252A34)),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text(if (isPlaying) "STOP" else "PLAY") }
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
                    Text("Tap a cell to add or remove a note", color = Muted, fontSize = 12.sp)
                    PianoRoll(notes = notes, modifier = Modifier.fillMaxWidth().height(230.dp))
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
                    Text("01  •  Instrument  •  MIDI", color = Color(0xFF6D9E98), fontSize = 13.sp)
                    Text("Audio engine not connected yet", color = Muted, fontSize = 11.sp)
                }

                Text(
                    if (isPlaying) "Audio preview • sine instrument • $saveMessage" else saveMessage,
                    color = Muted,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun PianoRoll(notes: MutableList<MidiNote>, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures { point ->
                val stepWidth = size.width / 16f
                val rowHeight = size.height / 12f
                val step = (point.x / stepWidth).toInt().coerceIn(0, 15)
                val row = (point.y / rowHeight).toInt().coerceIn(0, 11)
                val pitch = 84 - row
                val existing = notes.firstOrNull { it.startStep == step && it.pitch == pitch }
                if (existing == null) notes.add(MidiNote(startStep = step, pitch = pitch))
                else notes.remove(existing)
            }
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
                    size = Size(cellWidth - 4f, cellHeight - 4f)
                )
            }
        }
    }
}
