package com.voicecraft.studio.audio.dsp

import kotlin.math.PI
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * WSOLA (Waveform Similarity Overlap-Add) based Pitch Shifter.
 * Allows shifting pitch by -12 to +12 semitones while maintaining timing.
 */
class PitchShifter(
    private val sampleRate: Int = 44100
) {
    // Window length in samples (~25-30ms)
    private val windowSize = 1024
    private val halfWindow = windowSize / 2
    private val searchRange = 256

    // Hanning window
    private val window = FloatArray(windowSize) { i ->
        (0.5f * (1.0f - kotlin.math.cos(2.0 * PI * i / (windowSize - 1)))).toFloat()
    }

    /**
     * Shifts the pitch of a monophonic or polyphonic PCM audio buffer by the given semitones.
     * @param input Input 16-bit PCM float samples [-1.0f, 1.0f]
     * @param semitones Pitch change in semitones (-12 to +12)
     * @return Pitch-shifted audio buffer of identical length
     */
    fun shiftPitch(input: FloatArray, semitones: Int): FloatArray {
        if (semitones == 0 || input.isEmpty()) {
            return input.copyOf()
        }

        val pitchRatio = 2.0.pow(semitones / 12.0).toFloat()
        val n = input.size
        val output = FloatArray(n)

        // Resample input by pitchRatio (time-stretch)
        val resampledLength = (n / pitchRatio).toInt()
        val resampled = FloatArray(resampledLength)

        for (i in 0 until resampledLength) {
            val srcPos = i * pitchRatio
            val index0 = srcPos.toInt()
            val frac = srcPos - index0
            val index1 = min(index0 + 1, n - 1)
            val s0 = if (index0 < n) input[index0] else 0f
            val s1 = if (index1 < n) input[index1] else 0f
            resampled[i] = s0 + frac * (s1 - s0) // Linear interpolation
        }

        // Time-stretch resampled audio back to original length 'n' using WSOLA (Overlap-Add)
        val hopSize = halfWindow
        val timeRatio = resampledLength.toFloat() / n.toFloat()
        val synthHop = hopSize
        val analysisHop = (synthHop * timeRatio).toInt().coerceAtLeast(1)

        val outputBuffer = FloatArray(n + windowSize)
        val normBuffer = FloatArray(n + windowSize)

        var synthPos = 0
        var anaPos = 0

        while (synthPos < n && anaPos + windowSize < resampledLength) {
            // Find best similarity offset within search range to avoid phase cancellation
            var bestOffset = 0
            if (anaPos > searchRange && synthPos > 0) {
                var maxCorr = -1e9f
                for (offset in -searchRange..searchRange step 4) {
                    val testPos = anaPos + offset
                    if (testPos >= 0 && testPos + halfWindow < resampledLength) {
                        var corr = 0f
                        for (k in 0 until halfWindow step 8) {
                            val a = resampled[testPos + k]
                            val b = outputBuffer[synthPos + k]
                            corr += a * b
                        }
                        if (corr > maxCorr) {
                            maxCorr = corr
                            bestOffset = offset
                        }
                    }
                }
            }

            val actualAnaPos = (anaPos + bestOffset).coerceIn(0, resampledLength - windowSize)

            // Overlap and add windowed frame
            for (k in 0 until windowSize) {
                val outIdx = synthPos + k
                if (outIdx < outputBuffer.size) {
                    val w = window[k]
                    outputBuffer[outIdx] += resampled[actualAnaPos + k] * w
                    normBuffer[outIdx] += w
                }
            }

            synthPos += synthHop
            anaPos += analysisHop
        }

        // Normalize overlapping window gains
        for (i in 0 until n) {
            val norm = normBuffer[i]
            output[i] = if (norm > 0.001f) (outputBuffer[i] / norm) else outputBuffer[i]
        }

        return output
    }
}
