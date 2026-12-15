package com.uvindu.tunedin.audio.dsp

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Stereo look-ahead peak limiter: 1.5 ms look-ahead, -0.3 dBFS ceiling, 50 ms release, 3 dB soft knee.
 */
class LookAheadLimiter(
    sampleRateHz: Double = 48000.0,
    ceilingDb: Double = -0.3,
    lookAheadMs: Double = 1.5,
    releaseMs: Double = 50.0,
    private val kneeDb: Double = 3.0,
) {
    private val ceilingLinear = 10.0.pow(ceilingDb / 20.0)
    private val thresholdDb = ceilingDb
    private val delaySamples = max(1, ((lookAheadMs / 1000.0) * sampleRateHz).roundToInt())
    private val releaseCoeff = exp(-1.0 / ((releaseMs / 1000.0) * sampleRateHz).coerceAtLeast(1.0))

    private var delayL = DoubleArray(delaySamples)
    private var delayR = DoubleArray(delaySamples)
    private var writeIndex = 0
    private var envelopeGain = 1.0

    var lastGainReductionDb: Double = 0.0
        private set

    fun reset() {
        delayL.fill(0.0)
        delayR.fill(0.0)
        writeIndex = 0
        envelopeGain = 1.0
        lastGainReductionDb = 0.0
    }

    fun processBlock(left: FloatArray, right: FloatArray, numFrames: Int) {
        var maxGrDb = 0.0
        val halfKnee = kneeDb * 0.5

        for (i in 0 until numFrames) {
            val inL = left[i].toDouble()
            val inR = right[i].toDouble()

            val delayedL = delayL[writeIndex]
            val delayedR = delayR[writeIndex]
            delayL[writeIndex] = inL
            delayR[writeIndex] = inR
            writeIndex = (writeIndex + 1) % delaySamples

            val peak = max(abs(inL), abs(inR))
            val peakDb = 20.0 * log10(peak.coerceAtLeast(1e-12))

            val targetGainDb = when {
                peakDb <= thresholdDb - halfKnee -> 0.0
                peakDb >= thresholdDb + halfKnee -> thresholdDb - peakDb
                else -> {
                    val over = peakDb - (thresholdDb - halfKnee)
                    -(over * over) / (2.0 * kneeDb)
                }
            }
            val targetGain = 10.0.pow(targetGainDb / 20.0)

            envelopeGain = if (targetGain < envelopeGain) {
                targetGain
            } else {
                envelopeGain * releaseCoeff + targetGain * (1.0 - releaseCoeff)
            }

            // Hard safety clamp on delayed sample to guarantee ceiling is never exceeded
            val outL = (delayedL * envelopeGain).coerceIn(-ceilingLinear, ceilingLinear)
            val outR = (delayedR * envelopeGain).coerceIn(-ceilingLinear, ceilingLinear)

            left[i] = outL.toFloat()
            right[i] = outR.toFloat()

            val grDb = -20.0 * log10(envelopeGain.coerceAtLeast(1e-12))
            if (grDb > maxGrDb) maxGrDb = grDb
        }

        lastGainReductionDb = maxGrDb
    }
}
