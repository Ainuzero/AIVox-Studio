package com.aivox.studio.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SynthMathTest {
    @Test fun sixteenGridStepsRepresentFourFourBarsAtTempo() {
        assertEquals(22_050L, SynthMath.framesPerBeat(44_100, 120))
        assertEquals(24_000L, SynthMath.framesPerBeat(48_000, 120))
        assertEquals(48_000L, SynthMath.framesPerBeat(48_000, 60))
    }

    @Test fun midiPitchMapsToEqualTemperedFrequency() {
        assertEquals(440.0, SynthMath.midiFrequency(69), 0.000001)
        assertEquals(880.0, SynthMath.midiFrequency(81), 0.000001)
    }

    @Test fun sineOscillatorHasExpectedPhaseSamples() {
        assertEquals(0.0, SynthMath.oscillator(SynthWaveform.SINE, 0.0), 0.000001)
        assertEquals(1.0, SynthMath.oscillator(SynthWaveform.SINE, Math.PI / 2.0), 0.000001)
    }

    @Test fun panGainsMoveEnergyToRequestedSide() {
        val left = SynthMath.panGains(-1f)
        val right = SynthMath.panGains(1f)
        assertTrue(left.first > left.second)
        assertTrue(right.second > right.first)
    }

    @Test fun envelopeStartsAtZeroAndDecays() {
        assertEquals(0.0, SynthMath.envelope(0.0), 0.000001)
        assertTrue(SynthMath.envelope(0.5) < SynthMath.envelope(0.01))
    }

    @Test fun drumSynthProducesFiniteSamples() {
        for (pitch in listOf(36, 38, 42)) {
            val sample = SynthMath.drum(pitch, 0.01, java.util.Random(1))
            assertTrue(sample.isFinite())
        }
    }
}
