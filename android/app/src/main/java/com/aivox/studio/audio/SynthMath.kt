package com.aivox.studio.audio

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sin

/**
 * Oscillator, envelope, pan and synthesized drum primitives adapted from MixForge.
 * Copyright (c) 2026 Rustys90. Licensed under the MIT License.
 * Source: https://github.com/Rustys90/mixforge
 * Adaptation: package and API names aligned with AIVox; no AudioTrack engine code copied.
 */
enum class SynthWaveform { SINE, SQUARE, SAW, TRIANGLE }

object SynthMath {
    const val SAMPLE_RATE = 44100

    fun framesPerBeat(sampleRate: Int, tempoBpm: Int): Long {
        require(sampleRate in 8_000..192_000)
        require(tempoBpm in 20..300)
        return (sampleRate * 60.0 / tempoBpm).toLong().coerceAtLeast(1)
    }

    fun midiFrequency(pitch: Int): Double {
        require(pitch in 0..127)
        return 440.0 * 2.0.pow((pitch - 69) / 12.0)
    }

    fun dbToLinear(db: Double): Double = 10.0.pow(db / 20.0)

    fun oscillator(waveform: SynthWaveform, phase: Double): Double = when (waveform) {
        SynthWaveform.SINE -> sin(phase)
        SynthWaveform.SQUARE -> if (sin(phase) >= 0) 0.7 else -0.7
        SynthWaveform.SAW -> {
            val p = phase / (2.0 * PI)
            2.0 * (p - floor(p)) - 1.0
        }
        SynthWaveform.TRIANGLE -> {
            val p = phase / (2.0 * PI)
            4.0 * abs(p - floor(p + 0.5)) - 1.0
        }
    }

    fun envelope(t: Double, attack: Double = 0.005, decay: Double = 0.25): Double {
        if (t < 0) return 0.0
        val a = if (t < attack) t / attack else 1.0
        return a * exp(-(t - attack).coerceAtLeast(0.0) / decay)
    }

    fun panGains(pan: Float): Pair<Double, Double> {
        val p = pan.coerceIn(-1f, 1f)
        val angle = (p + 1.0) * PI / 4.0
        return Pair(cos(angle), sin(angle))
    }

    fun drum(pitch: Int, t: Double, random: java.util.Random): Double {
        if (t < 0) return 0.0
        return when (pitch) {
            36 -> {
                val frequency = 150.0 * exp(-t * 30.0) + 45.0
                sin(2.0 * PI * frequency * t) * exp(-t * 12.0)
            }
            38 -> {
                val noise = (random.nextDouble() * 2.0 - 1.0) * exp(-t * 25.0)
                val body = sin(2.0 * PI * 200.0 * t) * exp(-t * 18.0) * 0.6
                (noise * 0.5 + body) * 0.8
            }
            else -> (random.nextDouble() * 2.0 - 1.0) * exp(-t * 60.0) * 0.5
        }
    }
}
