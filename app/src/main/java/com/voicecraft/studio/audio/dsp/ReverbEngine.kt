package com.voicecraft.studio.audio.dsp

/**
 * Studio Reverb Engine based on the classic Freeverb / Schroeder reverberator.
 * Implements 8 parallel comb filters and 4 series allpass filters for rich spatial decay.
 */
class ReverbEngine(private val sampleRate: Int = 44100) {

    // Delay lengths for comb and allpass filters at 44.1kHz
    private val combTunings = intArrayOf(1116, 1188, 1277, 1356, 1422, 1491, 1557, 1617)
    private val allpassTunings = intArrayOf(556, 441, 341, 225)

    private class CombFilter(size: Int) {
        val buffer = FloatArray(size)
        var bufferIndex = 0
        var filterStore = 0f

        fun process(input: Float, feedback: Float, damp: Float): Float {
            val output = buffer[bufferIndex]
            filterStore = (output * (1f - damp)) + (filterStore * damp)
            buffer[bufferIndex] = input + (filterStore * feedback)
            if (++bufferIndex >= buffer.size) bufferIndex = 0
            return output
        }
    }

    private class AllpassFilter(size: Int) {
        val buffer = FloatArray(size)
        var bufferIndex = 0
        val feedback = 0.5f

        fun process(input: Float): Float {
            val bufOut = buffer[bufferIndex]
            val output = -input + bufOut
            buffer[bufferIndex] = input + (bufOut * feedback)
            if (++bufferIndex >= buffer.size) bufferIndex = 0
            return output
        }
    }

    private val combFilters = combTunings.map { CombFilter(it) }
    private val allpassFilters = allpassTunings.map { AllpassFilter(it) }

    fun process(samples: FloatArray, roomSize: Float = 0.7f, damp: Float = 0.2f, mix: Float = 0.25f): FloatArray {
        if (mix <= 0.001f || samples.isEmpty()) return samples

        val output = FloatArray(samples.size)
        val feedback = (0.7f + 0.28f * roomSize).coerceIn(0f, 0.98f)
        val wet = mix
        val dry = 1.0f - mix

        for (i in samples.indices) {
            val input = samples[i]
            var combSum = 0f

            for (comb in combFilters) {
                combSum += comb.process(input, feedback, damp)
            }

            var allpassOut = combSum * 0.125f // scale by 1/8
            for (ap in allpassFilters) {
                allpassOut = ap.process(allpassOut)
            }

            output[i] = (dry * input) + (wet * allpassOut)
        }

        return output
    }
}
