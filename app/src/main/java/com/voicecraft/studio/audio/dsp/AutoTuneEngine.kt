package com.voicecraft.studio.audio.dsp

import kotlin.math.abs
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Real-time and offline Auto-Tune engine.
 * Detects fundamental vocal pitch via autocorrelation and quantizes to target musical scales.
 */
class AutoTuneEngine(
    private val sampleRate: Int = 44100
) {
    private val pitchShifter = PitchShifter(sampleRate)

    // Musical note offsets relative to C (0 = C, 1 = C#, 2 = D, etc.)
    private val noteNames = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")

    // Scale interval patterns in semitones
    private val majorScale = setOf(0, 2, 4, 5, 7, 9, 11)
    private val minorScale = setOf(0, 2, 3, 5, 7, 8, 10)
    private val pentatonicScale = setOf(0, 2, 4, 7, 9)
    private val chromaticScale = (0..11).toSet()

    /**
     * Pitch correction on an entire audio buffer.
     */
    fun process(
        samples: FloatArray,
        rootKey: String = "C",
        scaleType: String = "Minor",
        speed: Float = 0.8f // 0.0 (natural) to 1.0 (hard T-Pain)
    ): FloatArray {
        if (samples.isEmpty()) return samples

        val rootOffset = noteNames.indexOf(rootKey).coerceAtLeast(0)
        val baseScale = when (scaleType) {
            "Major" -> majorScale
            "Pentatonic" -> pentatonicScale
            "Chromatic" -> chromaticScale
            else -> minorScale
        }
        val targetScaleNotes = baseScale.map { (it + rootOffset) % 12 }.toSet()

        val frameSize = 2048
        val hopSize = 1024
        val output = samples.copyOf()

        var pos = 0
        while (pos + frameSize <= samples.size) {
            val frame = FloatArray(frameSize) { i -> samples[pos + i] }

            // Pitch detection (F0 in Hz)
            val detectedPitchHz = detectPitch(frame)
            if (detectedPitchHz > 65.0f && detectedPitchHz < 1200.0f) { // Vocal range (C2 to D6)
                val midiNote = 69.0f + 12.0f * (log2(detectedPitchHz / 440.0f))
                val nearestMidi = midiNote.roundToInt()
                val noteInOctave = ((nearestMidi % 12) + 12) % 12

                // Find closest allowed note in target scale
                val targetNoteInOctave = targetScaleNotes.minByOrNull { scaleNote ->
                    val diff = abs(noteInOctave - scaleNote)
                    minOf(diff, 12 - diff)
                } ?: noteInOctave

                val semitoneDiff = (targetNoteInOctave - noteInOctave).let {
                    if (it > 6) it - 12 else if (it < -6) it + 12 else it
                }

                // Apply speed weighting
                val effectiveShift = (semitoneDiff * speed).roundToInt()
                if (effectiveShift != 0) {
                    val shiftedFrame = pitchShifter.shiftPitch(frame, effectiveShift)
                    for (i in 0 until frameSize) {
                        output[pos + i] = shiftedFrame[i]
                    }
                }
            }

            pos += hopSize
        }

        return output
    }

    /**
     * Autocorrelation-based pitch detector for vocal fundamentals.
     */
    private fun detectPitch(frame: FloatArray): Float {
        val minLag = sampleRate / 1000 // ~1000 Hz upper bound
        val maxLag = sampleRate / 70   // ~70 Hz lower bound

        var maxCorr = 0f
        var bestLag = -1

        // Energy of zero lag
        var energy0 = 0f
        for (i in 0 until frame.size) {
            energy0 += frame[i] * frame[i]
        }
        if (energy0 < 0.005f) return 0f // Silence / background noise

        for (lag in minLag until minOf(maxLag, frame.size / 2)) {
            var corr = 0f
            val limit = frame.size - lag
            for (i in 0 until limit step 2) {
                corr += frame[i] * frame[i + lag]
            }

            val normalizedCorr = corr / energy0
            if (normalizedCorr > maxCorr && normalizedCorr > 0.45f) {
                maxCorr = normalizedCorr
                bestLag = lag
            }
        }

        return if (bestLag > 0) sampleRate.toFloat() / bestLag.toFloat() else 0f
    }
}
