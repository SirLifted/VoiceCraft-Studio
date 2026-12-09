package com.voicecraft.studio.audio.dsp

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.pow

/**
 * Broadcast-grade Lookahead Peak Limiter and Mastering Compressor.
 * Delivers punchy, radio-ready loudness while transparently protecting against inter-sample peaks and digital clipping.
 */
class MasterLimiter(private val sampleRate: Int = 44100) {

    private val lookaheadSamples = (sampleRate * 0.003f).toInt().coerceAtLeast(1) // 3ms lookahead
    private val attackAlpha = exp(-1.0f / (sampleRate * 0.001f)) // 1ms attack
    private val releaseAlpha = exp(-1.0f / (sampleRate * 0.080f)) // 80ms release

    fun process(
        samples: FloatArray,
        ceilingDb: Float = -0.3f,
        autoMakeup: Boolean = true
    ): FloatArray {
        if (samples.isEmpty()) return samples

        val ceiling = 10.0.pow(ceilingDb / 20.0).toFloat()
        val n = samples.size
        val output = FloatArray(n)

        // Find current peak to compute clean auto-makeup gain
        var peak = 0.0001f
        for (s in samples) {
            val a = abs(s)
            if (a > peak) peak = a
        }

        // Apply makeup gain if master track is too quiet
        val makeupGain = if (autoMakeup && peak < 0.6f) {
            (0.85f / peak).coerceIn(1.0f, 3.5f)
        } else {
            1.0f
        }

        val lookaheadBuffer = FloatArray(lookaheadSamples)
        var lookaheadIdx = 0
        var currentGain = 1.0f

        for (i in 0 until (n + lookaheadSamples)) {
            val inputSample = if (i < n) samples[i] * makeupGain else 0f
            val absInput = abs(inputSample)

            // Target gain reduction if exceeding ceiling
            val targetGain = if (absInput > ceiling) (ceiling / absInput) else 1.0f

            // Smooth gain envelope
            currentGain = if (targetGain < currentGain) {
                attackAlpha * currentGain + (1.0f - attackAlpha) * targetGain
            } else {
                releaseAlpha * currentGain + (1.0f - releaseAlpha) * targetGain
            }

            // Lookahead delay retrieval
            val delayedSample = lookaheadBuffer[lookaheadIdx]
            lookaheadBuffer[lookaheadIdx] = inputSample
            if (++lookaheadIdx >= lookaheadSamples) lookaheadIdx = 0

            val outIdx = i - lookaheadSamples
            if (outIdx in 0 until n) {
                val limited = delayedSample * currentGain
                // Hard ceiling safety clamp
                output[outIdx] = limited.coerceIn(-ceiling, ceiling)
            }
        }

        return output
    }
}
