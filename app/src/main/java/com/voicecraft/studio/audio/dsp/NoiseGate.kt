package com.voicecraft.studio.audio.dsp

import kotlin.math.abs
import kotlin.math.exp

/**
 * High-performance Noise Gate with smooth attack/release envelope follower
 * and 80Hz Low-Cut (High-Pass) rumble filter for studio-quality vocal clarity.
 */
class NoiseGate(
    var threshold: Float = 0.015f, // ~ -36 dB threshold
    var attackTimeMs: Float = 5.0f,
    var releaseTimeMs: Float = 100.0f,
    private val sampleRate: Int = 44100
) {
    private var gain: Float = 1.0f
    private val attackAlpha: Float = exp(-1.0f / (sampleRate * (attackTimeMs / 1000.0f)))
    private val releaseAlpha: Float = exp(-1.0f / (sampleRate * (releaseTimeMs / 1000.0f)))

    // 80Hz 2nd-order High-Pass filter state for sub-rumble elimination
    private var hpX1 = 0f
    private var hpX2 = 0f
    private var hpY1 = 0f
    private var hpY2 = 0f

    // Precomputed 80Hz biquad HP coefficients at 44.1kHz
    private val b0 = 0.99195f
    private val b1 = -1.98390f
    private val b2 = 0.99195f
    private val a1 = -1.98384f
    private val a2 = 0.98396f

    fun processSample(input: Float, enableLowCut: Boolean = true): Float {
        // Apply 80Hz high-pass filter first to strip sub-rumble before gating
        val filtered = if (enableLowCut) {
            val y = b0 * input + b1 * hpX1 + b2 * hpX2 - a1 * hpY1 - a2 * hpY2
            hpX2 = hpX1
            hpX1 = input
            hpY2 = hpY1
            hpY1 = y
            y
        } else {
            input
        }

        val absVal = abs(filtered)
        val targetGain = if (absVal > threshold) 1.0f else 0.0f

        gain = if (targetGain > gain) {
            attackAlpha * gain + (1.0f - attackAlpha) * targetGain
        } else {
            releaseAlpha * gain + (1.0f - releaseAlpha) * targetGain
        }

        return filtered * gain
    }

    fun processBuffer(buffer: ShortArray, count: Int, enableLowCut: Boolean = true) {
        for (i in 0 until count) {
            val sampleNorm = buffer[i] / 32768.0f
            val processed = processSample(sampleNorm, enableLowCut)
            val clamped = (processed * 32767.0f).coerceIn(-32768f, 32767f)
            buffer[i] = clamped.toInt().toShort()
        }
    }

    fun reset() {
        gain = 1.0f
        hpX1 = 0f
        hpX2 = 0f
        hpY1 = 0f
        hpY2 = 0f
    }
}
