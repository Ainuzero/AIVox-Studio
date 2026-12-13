package com.aivox.studio.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import com.aivox.studio.project.ProjectTrack
import com.aivox.studio.project.TrackWaveform
import kotlin.math.PI
import kotlin.math.tanh

/**
 * Streaming multitrack preview. Track mute/solo, gain, pan and oscillator voice
 * are evaluated in one render pass; the UI never creates one AudioTrack per channel.
 */
class AudioPreviewEngine(context: Context) {
    private val audioManager = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    @Volatile private var running = false
    @Volatile private var worker: Thread? = null
    @Volatile private var track: AudioTrack? = null

    @Synchronized
    fun play(tempoBpm: Int, tracks: List<ProjectTrack>) {
        stop()
        require(tempoBpm in 20..300)
        val mixTracks = com.aivox.studio.project.TrackMixPolicy.audible(tracks)
        if (mixTracks.isEmpty()) return

        val sampleRate = audioManager.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)
            ?.toIntOrNull()?.takeIf { it in 8_000..192_000 } ?: 48_000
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
        check(audio.state == AudioTrack.STATE_INITIALIZED) { "AudioTrack initialization failed" }
        track = audio
        running = true
        audio.play()

        val immutableTracks = mixTracks.map { channel ->
            channel.copy(notes = channel.notes.toList())
        }
        val stepFrames = SynthMath.framesPerBeat(sampleRate, tempoBpm)
        val loopFrames = stepFrames * 16L
        worker = Thread({
            val blockFrames = 256
            val pcm = ShortArray(blockFrames * 2)
            var absoluteFrame = 0L
            try {
                while (running) {
                    for (frame in 0 until blockFrames) {
                        val loopFrame = absoluteFrame % loopFrames
                        val step = (loopFrame / stepFrames).toInt()
                        val frameInStep = loopFrame % stepFrames
                        var left = 0.0
                        var right = 0.0
                        for (channel in immutableTracks) {
                            val gains = SynthMath.panGains(channel.pan)
                            val channelGain = channel.volume.toDouble() * 0.18
                            for (note in channel.notes) {
                                if (step < note.startStep || step >= note.startStep + note.durationSteps) continue
                                val noteFrame = (step - note.startStep) * stepFrames + frameInStep
                                val time = noteFrame.toDouble() / sampleRate
                                val duration = note.durationSteps * stepFrames.toDouble() / sampleRate
                                val envelope = SynthMath.envelope(time, decay = (duration * 0.7).coerceAtLeast(0.05))
                                val phase = 2.0 * PI * SynthMath.midiFrequency(note.pitch) * time
                                val waveform = when (channel.waveform) {
                                    TrackWaveform.SINE -> SynthWaveform.SINE
                                    TrackWaveform.SQUARE -> SynthWaveform.SQUARE
                                    TrackWaveform.SAW -> SynthWaveform.SAW
                                    TrackWaveform.TRIANGLE -> SynthWaveform.TRIANGLE
                                }
                                val sample = SynthMath.oscillator(waveform, phase) *
                                    envelope * (note.velocity / 127.0) * channelGain
                                left += sample * gains.first
                                right += sample * gains.second
                            }
                        }
                        pcm[frame * 2] = (tanh(left) * 32767.0).toInt().coerceIn(-32768, 32767).toShort()
                        pcm[frame * 2 + 1] = (tanh(right) * 32767.0).toInt().coerceIn(-32768, 32767).toShort()
                        absoluteFrame++
                    }
                    var offset = 0
                    while (offset < pcm.size && running) {
                        val written = audio.write(pcm, offset, pcm.size - offset, AudioTrack.WRITE_BLOCKING)
                        if (written < 0) error("AudioTrack write failed: $written")
                        if (written == 0) Thread.yield() else offset += written
                    }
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
        }, "AIVox-MultitrackAudio").apply { priority = Thread.NORM_PRIORITY }.also { it.start() }
    }

    @Synchronized
    fun stop() {
        running = false
        val audio = track
        runCatching { audio?.pause() }
        val activeWorker = worker
        activeWorker?.interrupt()
        activeWorker?.join(1_000)
        if (activeWorker?.isAlive == true) return
        worker = null
        if (track === audio && audio != null) {
            runCatching { audio.flush() }
            runCatching { audio.release() }
            track = null
        }
    }
}
