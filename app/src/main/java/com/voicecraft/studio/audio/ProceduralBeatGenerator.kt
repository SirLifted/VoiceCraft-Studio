package com.voicecraft.studio.audio

import com.voicecraft.studio.data.model.MusicGenre
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural Audio Synthesizer for generating rich multi-genre instrumental backing tracks completely offline.
 */
class ProceduralBeatGenerator(private val sampleRate: Int = 44100) {

    /**
     * Synthesizes an instrumental backing track for the selected genre.
     * @param genre MusicGenre to generate
     * @param durationSeconds Length of generated track (up to 180s / 3 mins max)
     * @return FloatArray of normalized audio samples [-1.0f, 1.0f]
     */
    fun generateBeat(genre: MusicGenre, durationSeconds: Int = 30): FloatArray {
        val totalSamples = sampleRate * durationSeconds.coerceIn(5, 180)
        val buffer = FloatArray(totalSamples)
        val bpm = genre.defaultBpm
        val samplesPerBeat = (sampleRate * 60f / bpm).toInt()
        val samplesPer16th = samplesPerBeat / 4

        when (genre) {
            MusicGenre.HIP_HOP_TRAP -> renderTrapBeat(buffer, samplesPerBeat, samplesPer16th)
            MusicGenre.AFROBEAT -> renderAfrobeat(buffer, samplesPerBeat, samplesPer16th)
            MusicGenre.POP_DANCE -> renderPopDance(buffer, samplesPerBeat, samplesPer16th)
            MusicGenre.RNB_SOUL -> renderRnbSoul(buffer, samplesPerBeat, samplesPer16th)
            MusicGenre.ROCK_ACOUSTIC -> renderRockAcoustic(buffer, samplesPerBeat, samplesPer16th)
            MusicGenre.LO_FI_CHILL -> renderLofiChill(buffer, samplesPerBeat, samplesPer16th)
            MusicGenre.REGGAE -> renderReggae(buffer, samplesPerBeat, samplesPer16th)
            MusicGenre.ELECTRONIC_EDM -> renderEdm(buffer, samplesPerBeat, samplesPer16th)
        }

        // Soft clip to ensure pleasant tone
        for (i in buffer.indices) {
            val x = buffer[i]
            buffer[i] = (x / (1.0f + kotlin.math.abs(x))).coerceIn(-0.95f, 0.95f)
        }

        return buffer
    }

    // --- Drum Synthesizers ---

    private fun add808Kick(buffer: FloatArray, startPos: Int, decaySec: Float = 0.45f, startFreq: Float = 140f, endFreq: Float = 42f, volume: Float = 0.8f) {
        val len = (sampleRate * decaySec).toInt()
        for (i in 0 until len) {
            val idx = startPos + i
            if (idx >= buffer.size) break
            val t = i.toFloat() / sampleRate
            val progress = i.toFloat() / len
            val freq = startFreq + (endFreq - startFreq) * (1.0f - exp(-t * 22f))
            val env = exp(-t * (1.0f / (decaySec * 0.35f)))
            val sample = sin(2.0 * PI * freq * t).toFloat() * env * volume
            buffer[idx] += sample
        }
    }

    private fun addSnare(buffer: FloatArray, startPos: Int, volume: Float = 0.55f, isRim: Boolean = false) {
        val decaySec = if (isRim) 0.08f else 0.22f
        val len = (sampleRate * decaySec).toInt()
        val rng = Random(startPos)
        for (i in 0 until len) {
            val idx = startPos + i
            if (idx >= buffer.size) break
            val t = i.toFloat() / sampleRate
            val env = exp(-t * (if (isRim) 35f else 18f))
            val tone = sin(2.0 * PI * (if (isRim) 380f else 190f) * t).toFloat() * 0.4f
            val noise = (rng.nextFloat() * 2f - 1f) * 0.6f
            buffer[idx] += (tone + noise) * env * volume
        }
    }

    private fun addHiHat(buffer: FloatArray, startPos: Int, volume: Float = 0.35f, open: Boolean = false) {
        val decaySec = if (open) 0.25f else 0.045f
        val len = (sampleRate * decaySec).toInt()
        val rng = Random(startPos)
        for (i in 0 until len) {
            val idx = startPos + i
            if (idx >= buffer.size) break
            val t = i.toFloat() / sampleRate
            val env = exp(-t * (if (open) 12f else 65f))
            // Metallic ring + high frequency noise
            val ring = sin(2.0 * PI * 8500.0 * t).toFloat() * 0.3f
            val noise = (rng.nextFloat() * 2f - 1f) * 0.7f
            buffer[idx] += (ring + noise) * env * volume
        }
    }

    private fun addShaker(buffer: FloatArray, startPos: Int, volume: Float = 0.25f) {
        val len = (sampleRate * 0.06f).toInt()
        val rng = Random(startPos)
        for (i in 0 until len) {
            val idx = startPos + i
            if (idx >= buffer.size) break
            val t = i.toFloat() / len
            val env = sin(PI * t).toFloat()
            val noise = (rng.nextFloat() * 2f - 1f)
            buffer[idx] += noise * env * volume
        }
    }

    private fun addSynthChord(buffer: FloatArray, startPos: Int, freqs: FloatArray, durationSec: Float, volume: Float = 0.3f) {
        val len = (sampleRate * durationSec).toInt()
        for (i in 0 until len) {
            val idx = startPos + i
            if (idx >= buffer.size) break
            val t = i.toFloat() / sampleRate
            val env = (1.0f - exp(-t * 20f)) * exp(-t * (1.5f / durationSec))
            var sum = 0f
            for (f in freqs) {
                sum += sin(2.0 * PI * f * t).toFloat() + 0.3f * sin(4.0 * PI * f * t).toFloat()
            }
            buffer[idx] += (sum / freqs.size) * env * volume
        }
    }

    // --- Genre Pattern Implementations ---

    private fun renderTrapBeat(buffer: FloatArray, spb: Int, sp16: Int) {
        var pos = 0
        var bar = 0
        while (pos + spb * 4 < buffer.size) {
            // Kick on 1 and syncopated 16ths
            add808Kick(buffer, pos, decaySec = 0.6f, volume = 0.85f)
            add808Kick(buffer, pos + spb * 2 + sp16 * 2, decaySec = 0.5f, volume = 0.8f)

            // Trap Snare on beat 3
            addSnare(buffer, pos + spb * 2, volume = 0.7f)

            // Fast rolling hi-hats
            for (step in 0 until 16) {
                val hatPos = pos + step * sp16
                val isRoll = (bar % 2 == 1 && step >= 12)
                if (isRoll) {
                    addHiHat(buffer, hatPos, volume = 0.3f)
                    addHiHat(buffer, hatPos + sp16 / 2, volume = 0.25f)
                } else {
                    addHiHat(buffer, hatPos, volume = if (step % 2 == 0) 0.35f else 0.2f)
                }
            }

            // Dark synth chords (C minor: C4, Eb4, G4 / Ab major: Ab3, C4, Eb4)
            val chord = if (bar % 2 == 0) floatArrayOf(261.6f, 311.1f, 392.0f) else floatArrayOf(207.6f, 261.6f, 311.1f)
            addSynthChord(buffer, pos, chord, 1.8f, volume = 0.3f)

            pos += spb * 4
            bar++
        }
    }

    private fun renderAfrobeat(buffer: FloatArray, spb: Int, sp16: Int) {
        var pos = 0
        var bar = 0
        while (pos + spb * 4 < buffer.size) {
            // Afro log kick pattern
            add808Kick(buffer, pos, decaySec = 0.25f, volume = 0.75f)
            add808Kick(buffer, pos + sp16 * 3, decaySec = 0.2f, volume = 0.65f)
            add808Kick(buffer, pos + spb * 2, decaySec = 0.25f, volume = 0.75f)
            add808Kick(buffer, pos + spb * 3 + sp16 * 2, decaySec = 0.2f, volume = 0.65f)

            // Rimshot on syncopated 16ths
            addSnare(buffer, pos + sp16 * 4, isRim = true, volume = 0.6f)
            addSnare(buffer, pos + sp16 * 10, isRim = true, volume = 0.6f)
            addSnare(buffer, pos + sp16 * 14, isRim = true, volume = 0.5f)

            // Continuous groovy shaker
            for (step in 0 until 16) {
                val accent = (step % 4 == 0 || step % 4 == 3)
                addShaker(buffer, pos + step * sp16, volume = if (accent) 0.35f else 0.18f)
            }

            // Warm marimba/kalimba chords (F Major: F4, A4, C5 / D Minor: D4, F4, A4)
            val chord = if (bar % 2 == 0) floatArrayOf(349.2f, 440.0f, 523.2f) else floatArrayOf(293.6f, 349.2f, 440.0f)
            addSynthChord(buffer, pos + sp16 * 2, chord, 0.4f, volume = 0.28f)
            addSynthChord(buffer, pos + sp16 * 8, chord, 0.4f, volume = 0.28f)

            pos += spb * 4
            bar++
        }
    }

    private fun renderPopDance(buffer: FloatArray, spb: Int, sp16: Int) {
        var pos = 0
        var bar = 0
        while (pos + spb * 4 < buffer.size) {
            // Four-on-the-floor kick
            for (b in 0 until 4) {
                add808Kick(buffer, pos + b * spb, decaySec = 0.28f, volume = 0.8f)
                if (b == 1 || b == 3) {
                    addSnare(buffer, pos + b * spb, volume = 0.65f)
                }
                // Offbeat open hi-hat
                addHiHat(buffer, pos + b * spb + spb / 2, volume = 0.4f, open = true)
            }

            // Upbeat Pop Chords (A Minor: A3, C4, E4 -> F Major: F3, A3, C4)
            val chord = if (bar % 2 == 0) floatArrayOf(220f, 261.6f, 329.6f) else floatArrayOf(174.6f, 220f, 261.6f)
            for (step in 0 until 16 step 2) {
                addSynthChord(buffer, pos + step * sp16, chord, 0.18f, volume = 0.25f)
            }

            pos += spb * 4
            bar++
        }
    }

    private fun renderRnbSoul(buffer: FloatArray, spb: Int, sp16: Int) {
        var pos = 0
        var bar = 0
        while (pos + spb * 4 < buffer.size) {
            // Laid-back kick
            add808Kick(buffer, pos, decaySec = 0.35f, volume = 0.7f)
            add808Kick(buffer, pos + spb + sp16 * 2, decaySec = 0.3f, volume = 0.6f)

            // Warm rimshot on 2 & 4
            addSnare(buffer, pos + spb, isRim = true, volume = 0.55f)
            addSnare(buffer, pos + spb * 3, isRim = true, volume = 0.55f)

            // Smooth hi-hat
            for (step in 0 until 16) {
                addHiHat(buffer, pos + step * sp16, volume = if (step % 2 == 0) 0.25f else 0.12f)
            }

            // Lush Rhodes chords (Ebmaj7: Eb3, G3, Bb3, D4 / Cm7: C3, Eb3, G3, Bb3)
            val chord = if (bar % 2 == 0) floatArrayOf(155.5f, 196.0f, 233.0f, 293.6f) else floatArrayOf(130.8f, 155.5f, 196.0f, 233.0f)
            addSynthChord(buffer, pos, chord, 2.8f, volume = 0.32f)

            pos += spb * 4
            bar++
        }
    }

    private fun renderRockAcoustic(buffer: FloatArray, spb: Int, sp16: Int) {
        var pos = 0
        while (pos + spb * 4 < buffer.size) {
            // Rock kick on 1 and 3+
            add808Kick(buffer, pos, decaySec = 0.25f, volume = 0.75f)
            add808Kick(buffer, pos + spb * 2 + sp16 * 2, decaySec = 0.22f, volume = 0.7f)

            // Punchy snare on 2 & 4
            addSnare(buffer, pos + spb, volume = 0.7f)
            addSnare(buffer, pos + spb * 3, volume = 0.7f)

            // Steady 8th note hi-hat
            for (b in 0 until 8) {
                addHiHat(buffer, pos + b * (spb / 2), volume = 0.3f)
            }

            // Acoustic rhythm guitar chords (G major: G3, B3, D4 / D major: D3, F#3, A3)
            val chord = floatArrayOf(196.0f, 246.9f, 293.6f)
            for (strum in 0 until 4) {
                addSynthChord(buffer, pos + strum * spb, chord, 0.45f, volume = 0.26f)
            }

            pos += spb * 4
        }
    }

    private fun renderLofiChill(buffer: FloatArray, spb: Int, sp16: Int) {
        var pos = 0
        var bar = 0
        val rng = Random(1234)
        while (pos + spb * 4 < buffer.size) {
            // Vinyl crackle bed
            for (k in 0 until spb * 4) {
                if (rng.nextFloat() < 0.003f) {
                    val popIdx = pos + k
                    if (popIdx < buffer.size) buffer[popIdx] += (rng.nextFloat() * 0.15f - 0.075f)
                }
            }

            // Muffled low kick
            add808Kick(buffer, pos, decaySec = 0.3f, startFreq = 95f, endFreq = 40f, volume = 0.65f)
            add808Kick(buffer, pos + spb * 2 + sp16 * 3, decaySec = 0.25f, startFreq = 90f, endFreq = 38f, volume = 0.55f)

            // Dusty snare with reverb feel
            addSnare(buffer, pos + spb, volume = 0.45f)
            addSnare(buffer, pos + spb * 3, volume = 0.45f)

            // Swing hi-hats
            for (step in 0 until 8) {
                val swingOffset = if (step % 2 == 1) (sp16 * 0.3f).toInt() else 0
                addHiHat(buffer, pos + step * (spb / 2) + swingOffset, volume = 0.2f)
            }

            // Jazzy 9th chords (Dm9: D3, F3, A3, C4, E4)
            val chord = if (bar % 2 == 0) floatArrayOf(146.8f, 174.6f, 220.0f, 261.6f, 329.6f) else floatArrayOf(196.0f, 246.9f, 293.6f, 349.2f)
            addSynthChord(buffer, pos, chord, 3.2f, volume = 0.28f)

            pos += spb * 4
            bar++
        }
    }

    private fun renderReggae(buffer: FloatArray, spb: Int, sp16: Int) {
        var pos = 0
        while (pos + spb * 4 < buffer.size) {
            // One-drop kick on beat 3
            add808Kick(buffer, pos + spb * 2, decaySec = 0.3f, volume = 0.8f)
            addSnare(buffer, pos + spb * 2, isRim = true, volume = 0.7f)

            // Offbeat skank chords on beats 2 & 4 (and their ands)
            val chord = floatArrayOf(220.0f, 261.6f, 329.6f) // A minor
            addSynthChord(buffer, pos + spb + sp16 * 2, chord, 0.12f, volume = 0.35f)
            addSynthChord(buffer, pos + spb * 3 + sp16 * 2, chord, 0.12f, volume = 0.35f)

            // Deep roots bass line
            add808Kick(buffer, pos, decaySec = 0.5f, startFreq = 65f, endFreq = 45f, volume = 0.75f)
            add808Kick(buffer, pos + sp16 * 3, decaySec = 0.35f, startFreq = 75f, endFreq = 50f, volume = 0.65f)

            // Shaker pattern
            for (step in 0 until 16) {
                addShaker(buffer, pos + step * sp16, volume = 0.18f)
            }

            pos += spb * 4
        }
    }

    private fun renderEdm(buffer: FloatArray, spb: Int, sp16: Int) {
        var pos = 0
        var bar = 0
        while (pos + spb * 4 < buffer.size) {
            // Hard punchy kick on every quarter note
            for (b in 0 until 4) {
                add808Kick(buffer, pos + b * spb, decaySec = 0.22f, startFreq = 160f, endFreq = 50f, volume = 0.9f)
                if (b == 1 || b == 3) {
                    addSnare(buffer, pos + b * spb, volume = 0.75f)
                }
                addHiHat(buffer, pos + b * spb + spb / 2, volume = 0.35f, open = true)
            }

            // Rapid 16th note synth arpeggio (F minor: F3, Ab3, C4, Eb4)
            val notes = floatArrayOf(174.6f, 207.6f, 261.6f, 311.1f, 349.2f, 415.3f)
            for (step in 0 until 16) {
                val f = notes[(step + bar) % notes.size]
                addSynthChord(buffer, pos + step * sp16, floatArrayOf(f), 0.12f, volume = 0.24f)
            }

            pos += spb * 4
            bar++
        }
    }

    /**
     * Saves generated beat to a 16-bit 44.1kHz Stereo/Mono WAV file.
     */
    fun saveToWavFile(samples: FloatArray, destinationFile: File) {
        val totalAudioLen = samples.size * 2
        val totalDataLen = totalAudioLen + 36
        val channels = 1
        val byteRate = sampleRate * channels * 2

        destinationFile.parentFile?.mkdirs()
        FileOutputStream(destinationFile).use { out ->
            // RIFF header
            out.write("RIFF".toByteArray())
            out.write(intToByteArray(totalDataLen))
            out.write("WAVE".toByteArray())
            out.write("fmt ".toByteArray())
            out.write(intToByteArray(16)) // subchunk1 size
            out.write(shortToByteArray(1))  // AudioFormat 1 = PCM
            out.write(shortToByteArray(channels.toShort()))
            out.write(intToByteArray(sampleRate))
            out.write(intToByteArray(byteRate))
            out.write(shortToByteArray((channels * 2).toShort())) // block align
            out.write(shortToByteArray(16)) // bits per sample
            out.write("data".toByteArray())
            out.write(intToByteArray(totalAudioLen))

            // PCM audio samples
            val byteBuffer = ByteArray(samples.size * 2)
            var bIdx = 0
            for (sample in samples) {
                val clamped = (sample * 32767.0f).coerceIn(-32768f, 32767f).toInt().toShort()
                byteBuffer[bIdx++] = (clamped.toInt() and 0xFF).toByte()
                byteBuffer[bIdx++] = ((clamped.toInt() shr 8) and 0xFF).toByte()
            }
            out.write(byteBuffer)
        }
    }

    private fun intToByteArray(value: Int): ByteArray {
        return byteArrayOf(
            (value and 0xFF).toByte(),
            ((value shr 8) and 0xFF).toByte(),
            ((value shr 16) and 0xFF).toByte(),
            ((value shr 24) and 0xFF).toByte()
        )
    }

    private fun shortToByteArray(value: Short): ByteArray {
        return byteArrayOf(
            (value.toInt() and 0xFF).toByte(),
            ((value.toInt() shr 8) and 0xFF).toByte()
        )
    }
}
