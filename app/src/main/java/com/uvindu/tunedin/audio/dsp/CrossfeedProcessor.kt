package com.uvindu.tunedin.audio.dsp

import com.uvindu.tunedin.domain.model.FilterType
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Bauer / bs2b-inspired stereo crossfeed: blends L->R and R->L with 0.3 ms ITD and 700 Hz low-pass.
 */
class CrossfeedProcessor(
    sampleRateHz: Double = 48000.0,
    private val mix: Double = 0.30,
    itdMs: Double = 0.3,
    cutoffHz: Double = 700.0,
) {
    private val delaySamples = max(1, ((itdMs / 1000.0) * sampleRateHz).roundToInt())
    private var delayL = DoubleArray(delaySamples)
    private var delayR = DoubleArray(delaySamples)
    private var idx = 0

    private val lpL = BiquadFilter().apply {
        setCoefficients(FilterType.LOW_PASS, cutoffHz, 0.0, 0.707, sampleRateHz)
    }
    private val lpR = BiquadFilter().apply {
        setCoefficients(FilterType.LOW_PASS, cutoffHz, 0.0, 0.707, sampleRateHz)
    }

    fun reset() {
        delayL.fill(0.0)
        delayR.fill(0.0)
        idx = 0
        lpL.reset()
        lpR.reset()
    }

    fun processBlock(left: FloatArray, right: FloatArray, numFrames: Int) {
        val dry = 1.0 - mix * 0.5
        val cross = mix

        for (i in 0 until numFrames) {
            val inL = left[i].toDouble()
            val inR = right[i].toDouble()

            val delayedL = delayL[idx]
            val delayedR = delayR[idx]
            delayL[idx] = inL
            delayR[idx] = inR
            idx = (idx + 1) % delaySamples

            val crossFromR = lpR.processSample(delayedR) * cross
            val crossFromL = lpL.processSample(delayedL) * cross

            left[i] = (inL * dry + crossFromR).toFloat()
            right[i] = (inR * dry + crossFromL).toFloat()
        }
    }
}

/**
 * Mid/Side stereo width processor (0.0 = mono, 1.0 = untouched, 2.0 = wide).
 */
object StereoWidthProcessor {
    fun processBlock(left: FloatArray, right: FloatArray, numFrames: Int, width: Float) {
        val w = width.coerceIn(0.0f, 2.0f)
        if (w == 1.0f) return

        for (i in 0 until numFrames) {
            val l = left[i]
            val r = right[i]
            val mid = 0.5f * (l + r)
            val side = 0.5f * (l - r) * w
            left[i] = mid + side
            right[i] = mid - side
        }
    }
}
