package com.uvindu.tunedin.audio.dsp

import com.uvindu.tunedin.domain.model.FilterType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.log10
import kotlin.math.sin
import kotlin.math.sqrt

class BiquadFilterTest {

    private val sampleRate = 48000.0

    @Test
    fun `peak filter steady-state sine gain matches target within 0_1 dB`() {
        val filter = BiquadFilter().apply {
            setCoefficients(FilterType.PEAK, freqHz = 1000.0, gainDb = 6.0, q = 1.41, sampleRateHz = sampleRate)
        }

        val measuredDb = measureSineGainDb(filter, freqHz = 1000.0)
        assertEquals(6.0, measuredDb, 0.1)
        assertEquals(6.0, filter.magnitudeDb(1000.0, sampleRate), 0.01)
    }

    @Test
    fun `low shelf boosts lows and leaves highs flat`() {
        val filter = BiquadFilter().apply {
            setCoefficients(FilterType.LOW_SHELF, freqHz = 120.0, gainDb = 5.0, q = 0.707, sampleRateHz = sampleRate)
        }

        assertEquals(5.0, filter.magnitudeDb(20.0, sampleRate), 0.15)
        assertEquals(0.0, filter.magnitudeDb(10000.0, sampleRate), 0.05)
    }

    @Test
    fun `high shelf cuts highs and leaves lows flat`() {
        val filter = BiquadFilter().apply {
            setCoefficients(FilterType.HIGH_SHELF, freqHz = 8000.0, gainDb = -4.0, q = 0.707, sampleRateHz = sampleRate)
        }

        assertEquals(0.0, filter.magnitudeDb(100.0, sampleRate), 0.05)
        assertTrue(filter.magnitudeDb(16000.0, sampleRate) < -3.5)
    }

    @Test
    fun `notch attenuates center frequency and allPass preserves unity magnitude`() {
        val notch = BiquadFilter().apply {
            setCoefficients(FilterType.NOTCH, freqHz = 6000.0, gainDb = 0.0, q = 4.0, sampleRateHz = sampleRate)
        }
        assertTrue(notch.magnitudeDb(6000.0, sampleRate) < -40.0)
        assertEquals(0.0, notch.magnitudeDb(1000.0, sampleRate), 0.1)

        val allPass = BiquadFilter().apply {
            setCoefficients(FilterType.ALL_PASS, freqHz = 1000.0, gainDb = 0.0, q = 0.707, sampleRateHz = sampleRate)
        }
        assertEquals(0.0, allPass.magnitudeDb(1000.0, sampleRate), 0.01)
        assertEquals(0.0, allPass.magnitudeDb(200.0, sampleRate), 0.01)
    }

    private fun measureSineGainDb(filter: BiquadFilter, freqHz: Double): Double {
        val warmupSamples = 24000
        val measureSamples = 24000
        var sumSqIn = 0.0
        var sumSqOut = 0.0

        for (n in 0 until (warmupSamples + measureSamples)) {
            val x = 0.25 * sin(2.0 * PI * freqHz * n / sampleRate)
            val y = filter.processSample(x)
            if (n >= warmupSamples) {
                sumSqIn += x * x
                sumSqOut += y * y
            }
        }
        val rmsIn = sqrt(sumSqIn / measureSamples)
        val rmsOut = sqrt(sumSqOut / measureSamples)
        return 20.0 * log10(rmsOut / rmsIn)
    }
}
