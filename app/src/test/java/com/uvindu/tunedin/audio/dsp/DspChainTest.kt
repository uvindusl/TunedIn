package com.uvindu.tunedin.audio.dsp

import com.uvindu.tunedin.domain.model.DspSettings
import com.uvindu.tunedin.domain.model.EqFilter
import com.uvindu.tunedin.domain.model.FilterType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sin

class DspChainTest {

    @Test
    fun `auto preamp accounts for max positive filter gain plus 0_5 dB safety`() {
        val filters = listOf(
            EqFilter(index = 0, type = FilterType.LOW_SHELF, freqHz = 105.0, gainDb = 5.5, q = 0.71),
            EqFilter(index = 1, type = FilterType.PEAK, freqHz = 3000.0, gainDb = -3.0, q = 1.4),
            EqFilter(index = 2, enabled = false, type = FilterType.PEAK, freqHz = 8000.0, gainDb = 9.0, q = 1.0),
        )

        val preamp = DspChain.computeAutoPreampDb(filters, presetPreampDb = -1.0)
        assertEquals(-7.0, preamp, 1e-6)
    }

    @Test
    fun `limiter holds full scale signal with +12 dB boost below ceiling`() {
        val sampleRate = 48000.0
        val chain = DspChain(sampleRateHz = sampleRate)
        chain.updateSettings(DspSettings(bypass = false, crossfeedEnabled = false, stereoWidth = 1.0f))
        chain.updatePreset(
            filters = listOf(
                EqFilter(index = 0, type = FilterType.PEAK, freqHz = 1000.0, gainDb = 12.0, q = 1.0),
            ),
            presetPreampDb = 12.0, // deliberately hot to stress-test the limiter
        )

        val numFrames = 4096
        val left = FloatArray(numFrames) { i -> sin(2.0 * PI * 1000.0 * i / sampleRate).toFloat() }
        val right = left.copyOf()

        chain.processBlock(left, right, numFrames)

        val ceilingLinear = 10.0.pow(-0.3 / 20.0).toFloat() + 1e-5f
        val maxSample = maxOf(left.maxOf { abs(it) }, right.maxOf { abs(it) })
        assertTrue("Expected max sample <= $ceilingLinear, was $maxSample", maxSample <= ceilingLinear)
    }

    @Test
    fun `bypass returns dry signal after crossfade completes`() {
        val sampleRate = 48000.0
        val chain = DspChain(sampleRateHz = sampleRate)
        chain.updatePreset(
            filters = listOf(
                EqFilter(index = 0, type = FilterType.PEAK, freqHz = 1000.0, gainDb = -12.0, q = 1.0),
            ),
        )
        chain.updateSettings(DspSettings(bypass = true, crossfeedEnabled = false))

        // Process 1024 frames (> 10 ms crossfade at 48 kHz = 480 frames)
        val numFrames = 1024
        val left = FloatArray(numFrames) { i -> (0.5 * sin(2.0 * PI * 1000.0 * i / sampleRate)).toFloat() }
        val right = left.copyOf()
        val expectedLast = left.last()

        chain.processBlock(left, right, numFrames)

        assertEquals(expectedLast, left.last(), 1e-4f)
        assertEquals(expectedLast, right.last(), 1e-4f)
    }
}
