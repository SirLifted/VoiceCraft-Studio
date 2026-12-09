package com.voicecraft.studio.audio.dsp

/**
 * Studio Feedback Delay / Echo unit with low-pass damping.
 */
class DelayEngine(private val sampleRate: Int = 44100) {

    fun process(
        samples: FloatArray,
        delayTimeMs: Float = 350f,
        feedback: Float = 0.35f,
        mix: Float = 0.2f
    ): FloatArray {
        if (mix <= 0.001f || samples.isEmpty()) return samples

        val delaySamples = (sampleRate * (delayTimeMs / 1000f)).toInt().coerceIn(1, sampleRate * 2)
        val delayBuffer = FloatArray(delaySamples)
        var bufferIdx = 0
        var filterStore = 0f
        val damp = 0.3f

        val output = FloatArray(samples.size)
        val dry = 1.0f - mix
        val wet = mix

        for (i in samples.indices) {
            val input = samples[i]
            val delayedSample = delayBuffer[bufferIdx]

            // Low-pass filter the feedback to mimic analog tape/bucket-brigade decay
            filterStore = (delayedSample * (1f - damp)) + (filterStore * damp)
            delayBuffer[bufferIdx] = input + (filterStore * feedback.coerceIn(0f, 0.85f))

            output[i] = (dry * input) + (wet * delayedSample)

            if (++bufferIdx >= delaySamples) bufferIdx = 0
        }

        return output
    }
}
