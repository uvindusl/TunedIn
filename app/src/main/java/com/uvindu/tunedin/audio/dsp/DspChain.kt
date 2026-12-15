package com.uvindu.tunedin.audio.dsp

import com.uvindu.tunedin.domain.model.DspSettings
import com.uvindu.tunedin.domain.model.EqFilter
import com.uvindu.tunedin.domain.model.FilterChannel
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

data class MeterSnapshot(
    val peakLeft: Float = 0f,
    val peakRight: Float = 0f,
    val rmsLeft: Float = 0f,
    val rmsRight: Float = 0f,
    val gainReductionDb: Float = 0f,
)

/**
 * Real-time stereo DSP pipeline:
 * Preamp (auto-headroom) -> 10-band PEQ (L/R) -> Crossfeed -> Stereo Width -> L/R Trim -> Look-ahead Limiter,
 * with a 10 ms click-free crossfade for bypass A/B.
 */
class DspChain(
    sampleRateHz: Double = 48000.0,
    private val maxBands: Int = 10,
) {
    var sampleRateHz: Double = sampleRateHz
        private set

    private val leftFilters = Array(maxBands) { BiquadFilter() }
    private val rightFilters = Array(maxBands) { BiquadFilter() }

    private var limiter = LookAheadLimiter(sampleRateHz)
    private var crossfeed = CrossfeedProcessor(sampleRateHz)

    private var activeFilters: List<EqFilter> = emptyList()
    private var activePresetPreampDb: Double = 0.0
    private var activeSettings: DspSettings = DspSettings()
    private var preampLinear: Double = 1.0

    // 10 ms click-free bypass crossfade (1.0 = wet/EQ active, 0.0 = dry/bypassed)
    private var wetMix = 1.0
    private var targetWetMix = 1.0
    private var mixStepPerSample = 1.0 / (0.010 * sampleRateHz)

    // Scratch buffers for dry signal during crossfade transitions
    private var dryScratchL = FloatArray(0)
    private var dryScratchR = FloatArray(0)

    @Volatile
    var lastMeter: MeterSnapshot = MeterSnapshot()
        private set

    fun setSampleRate(newSampleRateHz: Double) {
        if (newSampleRateHz == sampleRateHz) return
        sampleRateHz = newSampleRateHz.coerceAtLeast(8000.0)
        limiter = LookAheadLimiter(sampleRateHz)
        crossfeed = CrossfeedProcessor(sampleRateHz)
        mixStepPerSample = 1.0 / (0.010 * sampleRateHz)
        rebuildCoefficients()
    }

    fun updatePreset(filters: List<EqFilter>, presetPreampDb: Double = 0.0) {
        activeFilters = filters.take(maxBands)
        activePresetPreampDb = presetPreampDb
        rebuildCoefficients()
    }

    fun updateSettings(settings: DspSettings) {
        activeSettings = settings
        targetWetMix = if (settings.bypass) 0.0 else 1.0
        recomputePreamp()
    }

    fun reset() {
        leftFilters.forEach { it.reset() }
        rightFilters.forEach { it.reset() }
        limiter.reset()
        crossfeed.reset()
    }

    /**
     * Computes mandatory headroom preamp in dB:
     * preamp = presetPreamp - max(0, maxPositiveFilterGain) - 0.5 dB safety.
     */
    fun computeAutoPreampDb(): Double = computeAutoPreampDb(activeFilters, activePresetPreampDb)

    private fun rebuildCoefficients() {
        for (i in 0 until maxBands) {
            val filter = activeFilters.getOrNull(i)
            if (filter == null || !filter.enabled) {
                leftFilters[i].setBypass()
                rightFilters[i].setBypass()
            } else {
                when (filter.channel) {
                    FilterChannel.BOTH -> {
                        leftFilters[i].setCoefficients(filter.type, filter.freqHz, filter.gainDb, filter.q, sampleRateHz)
                        rightFilters[i].setCoefficients(filter.type, filter.freqHz, filter.gainDb, filter.q, sampleRateHz)
                    }
                    FilterChannel.LEFT -> {
                        leftFilters[i].setCoefficients(filter.type, filter.freqHz, filter.gainDb, filter.q, sampleRateHz)
                        rightFilters[i].setBypass()
                    }
                    FilterChannel.RIGHT -> {
                        leftFilters[i].setBypass()
                        rightFilters[i].setCoefficients(filter.type, filter.freqHz, filter.gainDb, filter.q, sampleRateHz)
                    }
                }
            }
        }
        recomputePreamp()
    }

    private fun recomputePreamp() {
        preampLinear = BiquadFilter.dbToLinear(computeAutoPreampDb())
    }

    fun processBlock(left: FloatArray, right: FloatArray, numFrames: Int) {
        if (numFrames <= 0) return

        val needsDry = wetMix < 1.0 || targetWetMix < 1.0
        if (needsDry) {
            if (dryScratchL.size < numFrames) {
                dryScratchL = FloatArray(numFrames)
                dryScratchR = FloatArray(numFrames)
            }
            left.copyInto(dryScratchL, 0, 0, numFrames)
            right.copyInto(dryScratchR, 0, 0, numFrames)
        }

        // 1. Preamp + 10-band biquad EQ
        val trimL = BiquadFilter.dbToLinear(activeSettings.leftTrimDb.toDouble())
        val trimR = BiquadFilter.dbToLinear(activeSettings.rightTrimDb.toDouble())
        val gainL = preampLinear * trimL
        val gainR = preampLinear * trimR

        for (i in 0 until numFrames) {
            var sampleL = left[i].toDouble() * gainL
            var sampleR = right[i].toDouble() * gainR

            for (band in 0 until maxBands) {
                sampleL = leftFilters[band].processSample(sampleL)
                sampleR = rightFilters[band].processSample(sampleR)
            }

            left[i] = sampleL.toFloat()
            right[i] = sampleR.toFloat()
        }

        // 2. Crossfeed & stereo width
        if (activeSettings.crossfeedEnabled) {
            crossfeed.processBlock(left, right, numFrames)
        }
        StereoWidthProcessor.processBlock(left, right, numFrames, activeSettings.stereoWidth)

        // 3. Look-ahead limiter (-0.3 dBFS ceiling)
        limiter.processBlock(left, right, numFrames)

        // 4. Smooth 10 ms A/B bypass crossfade + metering
        var peakL = 0f
        var peakR = 0f
        var sumSqL = 0.0
        var sumSqR = 0.0

        for (i in 0 until numFrames) {
            if (wetMix != targetWetMix) {
                wetMix = if (wetMix < targetWetMix) {
                    (wetMix + mixStepPerSample).coerceAtMost(targetWetMix)
                } else {
                    (wetMix - mixStepPerSample).coerceAtLeast(targetWetMix)
                }
            }

            if (wetMix < 1.0) {
                val w = wetMix.toFloat()
                val d = 1f - w
                left[i] = left[i] * w + dryScratchL[i] * d
                right[i] = right[i] * w + dryScratchR[i] * d
            }

            val outL = left[i]
            val outR = right[i]
            peakL = max(peakL, abs(outL))
            peakR = max(peakR, abs(outR))
            sumSqL += outL * outL
            sumSqR += outR * outR
        }

        lastMeter = MeterSnapshot(
            peakLeft = peakL,
            peakRight = peakR,
            rmsLeft = sqrt(sumSqL / numFrames).toFloat(),
            rmsRight = sqrt(sumSqR / numFrames).toFloat(),
            gainReductionDb = limiter.lastGainReductionDb.toFloat(),
        )
    }

    companion object {
        fun computeAutoPreampDb(filters: List<EqFilter>, presetPreampDb: Double = 0.0): Double {
            val maxPositiveGain = filters
                .filter { it.enabled && it.gainDb > 0.0 }
                .maxOfOrNull { it.gainDb } ?: 0.0
            return presetPreampDb - maxPositiveGain - 0.5
        }
    }
}
