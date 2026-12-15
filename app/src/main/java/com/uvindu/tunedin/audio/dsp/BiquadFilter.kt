package com.uvindu.tunedin.audio.dsp

import com.uvindu.tunedin.domain.model.FilterType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * RBJ Audio EQ Cookbook biquad filter with float64 coefficients and TDF-II processing.
 */
class BiquadFilter {

    private var b0 = 1.0
    private var b1 = 0.0
    private var b2 = 0.0
    private var a1 = 0.0
    private var a2 = 0.0

    // TDF-II state
    private var z1 = 0.0
    private var z2 = 0.0

    private var antiDenormalSign = 1.0

    fun setCoefficients(
        type: FilterType,
        freqHz: Double,
        gainDb: Double,
        q: Double,
        sampleRateHz: Double,
    ) {
        val safeFs = sampleRateHz.coerceAtLeast(8000.0)
        val nyquist = safeFs * 0.49
        val f0 = freqHz.coerceIn(10.0, nyquist)
        val safeQ = q.coerceIn(0.1, 20.0)

        val w0 = 2.0 * PI * f0 / safeFs
        val cosW0 = cos(w0)
        val sinW0 = sin(w0)
        val alpha = sinW0 / (2.0 * safeQ)
        val a = 10.0.pow(gainDb / 40.0)

        var rawB0 = 1.0
        var rawB1 = 0.0
        var rawB2 = 0.0
        var rawA0 = 1.0
        var rawA1 = 0.0
        var rawA2 = 0.0

        when (type) {
            FilterType.PEAK -> {
                rawB0 = 1.0 + alpha * a
                rawB1 = -2.0 * cosW0
                rawB2 = 1.0 - alpha * a
                rawA0 = 1.0 + alpha / a
                rawA1 = -2.0 * cosW0
                rawA2 = 1.0 - alpha / a
            }

            FilterType.LOW_SHELF -> {
                val twoSqrtAAlpha = 2.0 * sqrt(a) * alpha
                rawB0 = a * ((a + 1.0) - (a - 1.0) * cosW0 + twoSqrtAAlpha)
                rawB1 = 2.0 * a * ((a - 1.0) - (a + 1.0) * cosW0)
                rawB2 = a * ((a + 1.0) - (a - 1.0) * cosW0 - twoSqrtAAlpha)
                rawA0 = (a + 1.0) + (a - 1.0) * cosW0 + twoSqrtAAlpha
                rawA1 = -2.0 * ((a - 1.0) + (a + 1.0) * cosW0)
                rawA2 = (a + 1.0) + (a - 1.0) * cosW0 - twoSqrtAAlpha
            }

            FilterType.HIGH_SHELF -> {
                val twoSqrtAAlpha = 2.0 * sqrt(a) * alpha
                rawB0 = a * ((a + 1.0) + (a - 1.0) * cosW0 + twoSqrtAAlpha)
                rawB1 = -2.0 * a * ((a - 1.0) + (a + 1.0) * cosW0)
                rawB2 = a * ((a + 1.0) + (a - 1.0) * cosW0 - twoSqrtAAlpha)
                rawA0 = (a + 1.0) - (a - 1.0) * cosW0 + twoSqrtAAlpha
                rawA1 = 2.0 * ((a - 1.0) - (a + 1.0) * cosW0)
                rawA2 = (a + 1.0) - (a - 1.0) * cosW0 - twoSqrtAAlpha
            }

            FilterType.LOW_PASS -> {
                rawB0 = (1.0 - cosW0) * 0.5
                rawB1 = 1.0 - cosW0
                rawB2 = (1.0 - cosW0) * 0.5
                rawA0 = 1.0 + alpha
                rawA1 = -2.0 * cosW0
                rawA2 = 1.0 - alpha
            }

            FilterType.HIGH_PASS -> {
                rawB0 = (1.0 + cosW0) * 0.5
                rawB1 = -(1.0 + cosW0)
                rawB2 = (1.0 + cosW0) * 0.5
                rawA0 = 1.0 + alpha
                rawA1 = -2.0 * cosW0
                rawA2 = 1.0 - alpha
            }

            FilterType.NOTCH -> {
                rawB0 = 1.0
                rawB1 = -2.0 * cosW0
                rawB2 = 1.0
                rawA0 = 1.0 + alpha
                rawA1 = -2.0 * cosW0
                rawA2 = 1.0 - alpha
            }

            FilterType.ALL_PASS -> {
                rawB0 = 1.0 - alpha
                rawB1 = -2.0 * cosW0
                rawB2 = 1.0 + alpha
                rawA0 = 1.0 + alpha
                rawA1 = -2.0 * cosW0
                rawA2 = 1.0 - alpha
            }
        }

        val invA0 = 1.0 / rawA0
        b0 = rawB0 * invA0
        b1 = rawB1 * invA0
        b2 = rawB2 * invA0
        a1 = rawA1 * invA0
        a2 = rawA2 * invA0
    }

    fun setBypass() {
        b0 = 1.0
        b1 = 0.0
        b2 = 0.0
        a1 = 0.0
        a2 = 0.0
    }

    fun reset() {
        z1 = 0.0
        z2 = 0.0
    }

    fun processSample(input: Double): Double {
        antiDenormalSign = -antiDenormalSign
        val x = input + antiDenormalSign * 1e-24
        val y = b0 * x + z1
        z1 = b1 * x - a1 * y + z2
        z2 = b2 * x - a2 * y
        return y
    }

    /**
     * Analytical magnitude response in dB at [freqHz] for plotting and verification.
     */
    fun magnitudeDb(freqHz: Double, sampleRateHz: Double): Double {
        val w = 2.0 * PI * freqHz / sampleRateHz
        val cosW = cos(w)
        val sinW = sin(w)
        val cos2W = cos(2.0 * w)
        val sin2W = sin(2.0 * w)

        val numRe = b0 + b1 * cosW + b2 * cos2W
        val numIm = -(b1 * sinW + b2 * sin2W)
        val denRe = 1.0 + a1 * cosW + a2 * cos2W
        val denIm = -(a1 * sinW + a2 * sin2W)

        val numMag = hypot(numRe, numIm)
        val denMag = hypot(denRe, denIm).coerceAtLeast(1e-15)
        val mag = (numMag / denMag).coerceAtLeast(1e-12)
        return 20.0 * log10(mag)
    }

    companion object {
        fun dbToLinear(db: Double): Double = 10.0.pow(db / 20.0)
        fun linearToDb(linear: Double): Double = 20.0 * log10(abs(linear).coerceAtLeast(1e-12))
    }
}
