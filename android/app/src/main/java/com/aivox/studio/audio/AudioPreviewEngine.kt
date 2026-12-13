package com.aivox.studio.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.AudioFormat
import android.media.AudioTrack
import com.aivox.studio.project.MidiNote
import kotlin.math.PI
import kotlin.math.tanh

/**
 * Small streaming preview backend for the M1 single-instrument piano roll.
 * Uses AIVox's MIT-credited SynthMath primitives; this is not yet the final
 * multitrack/low-latency engine. Oboe evaluation remains a separate milestone.
 */
class AudioPreviewEngine(context: Context) {
    private val audioManager = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    @Volatile private var running = false
    @Volatile private var worker: Thread? = null
    @Volatile private var track: AudioTrack? = null

    @Synchronized
    fun play(tempoBpm: Int, notes: List<MidiNote>) {
        stop()
        if (notes.isEmpty()) return
        require(tempoBpm in 20..300)
        val sampleRate = audioManager.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)?.toIntOrNull()?.takeIf { it in 8_000..192_000 } ?: 48_000
        val minBytes = AudioTrack.getMinBufferSize(
            sampleRate, AudioFormat.CHANNEL_OUT_STEREO, AudioFormat.ENCODING_PCM_16BIT
        )
        require(minBytes > 0) { "Audio output is not supported on this device" }
        val audio = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            .setAudioFormat(AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(sampleRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO).build())
            .setBufferSizeInBytes((minBytes * 2).coerceAtLeast(8192))
            .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        track = audio
        running = true
        audio.play()
        val immutableNotes = notes.toList()
        // One grid step is one quarter-note beat; 16 steps form four 4/4 bars.
        val stepFrames = (sampleRate * 60.0 / tempoBpm).toLong().coerceAtLeast(1)
        val loopFrames = stepFrames * 16L
        worker = Thread({
            val blockFrames = 256
            val pcm = ShortArray(blockFrames * 2)
            var absoluteFrame = 0L
            try {
                while (running) {
                    for (frame in 0 until blockFrames) {
                        val loopFrame = absoluteFrame % loopFrames
                        val step = loopFrame / stepFrames
                        val frameInStep = loopFrame % stepFrames
                        var mixed = 0.0
                        for (note in immutableNotes) {
                            val noteStart = note.startStep.toLong()
                            val noteEnd = noteStart + note.durationSteps
                            if (step >= noteStart && step < noteEnd) {
                                val noteFrame = (step - noteStart) * stepFrames + frameInStep
                                val t = noteFrame.toDouble() / sampleRate
                                val duration = note.durationSteps * stepFrames.toDouble() / sampleRate
                                val envelope = SynthMath.envelope(t, decay = (duration * 0.7).coerceAtLeast(0.05))
                                val phase = 2.0 * PI * SynthMath.midiFrequency(note.pitch) * t
                                mixed += SynthMath.oscillator(SynthWaveform.SINE, phase) * envelope * (note.velocity / 127.0) * 0.22
                            }
                        }
                        val sample = (tanh(mixed) * 32767.0).toInt().coerceIn(-32768, 32767).toShort()
                        pcm[frame * 2] = sample
                        pcm[frame * 2 + 1] = sample
                        absoluteFrame++
                    }
                    val written = audio.write(pcm, 0, pcm.size, AudioTrack.WRITE_BLOCKING)
                    if (written < 0) error("AudioTrack write failed: $written")
                }
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
            } catch (_: Exception) {
                // The UI owns the status message; release resources safely below.
            } finally {
                runCatching { audio.pause() }
                runCatching { audio.flush() }
                runCatching { audio.release() }
                if (track === audio) track = null
            }
        }, "AIVox-AudioPreview").apply { priority = Thread.NORM_PRIORITY }.also { it.start() }
    }

    @Synchronized
    fun stop() {
        running = false
        val audio = track
        runCatching { audio?.pause() }
        val activeWorker = worker
        activeWorker?.interrupt()
        activeWorker?.join(1_000)
        if (activeWorker?.isAlive == true) {
            // The writer still owns AudioTrack; its finally block releases it.
            return
        }
        worker = null
        if (track === audio && audio != null) {
            runCatching { audio.flush() }
            runCatching { audio.release() }
            track = null
        }
    }
}
