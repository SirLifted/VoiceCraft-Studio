package com.voicecraft.studio.audio.mixer

import com.voicecraft.studio.audio.dsp.AutoTuneEngine
import com.voicecraft.studio.audio.dsp.DelayEngine
import com.voicecraft.studio.audio.dsp.Equalizer3Band
import com.voicecraft.studio.audio.dsp.MasterLimiter
import com.voicecraft.studio.audio.dsp.PitchShifter
import com.voicecraft.studio.audio.dsp.ReverbEngine
import com.voicecraft.studio.data.model.MasteringSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import kotlin.math.min

/**
 * Multi-track Audio Mixer and Mastering Engine.
 * Combines vocals, instrumentals, and SFX with full pitch shifting, autotune, EQ, reverb, delay,
 * and broadcast-grade peak limiting, strictly capped at 3 minutes max (180 seconds).
 */
class AudioMixer(private val sampleRate: Int = 44100) {

    private val pitchShifter = PitchShifter(sampleRate)
    private val autoTuneEngine = AutoTuneEngine(sampleRate)
    private val equalizer = Equalizer3Band(sampleRate)
    private val reverbEngine = ReverbEngine(sampleRate)
    private val delayEngine = DelayEngine(sampleRate)
    private val masterLimiter = MasterLimiter(sampleRate)

    /**
     * Renders a complete mastered production to an output WAV file.
     */
    suspend fun masterProduction(
        vocalWavFile: File,
        beatWavFile: File?,
        sfxWavFile: File? = null,
        settings: MasteringSettings,
        outputMasterFile: File,
        onProgress: ((Float) -> Unit)? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            onProgress?.invoke(0.1f)

            // 1. Read Vocal Track
            var vocalSamples = readWavSamples(vocalWavFile)
            if (vocalSamples.isEmpty()) return@withContext false

            // Enforce max 3 minutes (180s) limit on vocals
            val maxSamples = sampleRate * settings.maxDurationSeconds
            if (vocalSamples.size > maxSamples) {
                vocalSamples = vocalSamples.copyOfRange(0, maxSamples)
            }

            onProgress?.invoke(0.25f)

            // 2. Pitch Processing on Vocal Track
            if (settings.pitchShiftSemitones != 0) {
                vocalSamples = pitchShifter.shiftPitch(vocalSamples, settings.pitchShiftSemitones)
            }

            if (settings.autoTuneEnabled) {
                vocalSamples = autoTuneEngine.process(
                    vocalSamples,
                    rootKey = settings.autoTuneKey,
                    scaleType = settings.autoTuneScale,
                    speed = settings.autoTuneSpeed
                )
            }

            onProgress?.invoke(0.45f)

            // 3. 3-Band Parametric EQ on Vocals
            equalizer.updateCoefficients(
                lowGainDb = settings.eqLowGainDb,
                midGainDb = settings.eqMidGainDb,
                highGainDb = settings.eqHighGainDb
            )
            for (i in vocalSamples.indices) {
                vocalSamples[i] = equalizer.processSample(vocalSamples[i])
            }

            // 4. Spatial Effects (Reverb & Delay)
            if (settings.delayEnabled && settings.delayMix > 0.01f) {
                vocalSamples = delayEngine.process(
                    vocalSamples,
                    delayTimeMs = 320f,
                    feedback = settings.delayFeedback,
                    mix = settings.delayMix
                )
            }

            if (settings.reverbEnabled && settings.reverbMix > 0.01f) {
                vocalSamples = reverbEngine.process(
                    vocalSamples,
                    roomSize = settings.reverbRoomSize,
                    damp = 0.25f,
                    mix = settings.reverbMix
                )
            }

            onProgress?.invoke(0.65f)

            // 5. Read Beat Track
            val beatSamples = if (beatWavFile != null && beatWavFile.exists()) {
                readWavSamples(beatWavFile)
            } else {
                FloatArray(0)
            }

            // 6. Read SFX Track
            val sfxSamples = if (sfxWavFile != null && sfxWavFile.exists()) {
                readWavSamples(sfxWavFile)
            } else {
                FloatArray(0)
            }

            // 7. Mix Summing with Independent Track Volume Faders
            val mixLength = min(
                maxOf(vocalSamples.size, beatSamples.size, sfxSamples.size),
                maxSamples // Hard ceiling: 180 seconds max
            )
            val mixedTrack = FloatArray(mixLength)

            for (i in 0 until mixLength) {
                val v = if (i < vocalSamples.size) vocalSamples[i] * settings.vocalVolume else 0f
                // Loop beat if vocal is longer than beat
                val b = if (beatSamples.isNotEmpty()) {
                    beatSamples[i % beatSamples.size] * settings.beatVolume
                } else 0f
                val s = if (i < sfxSamples.size) sfxSamples[i] * settings.sfxVolume else 0f

                mixedTrack[i] = v + b + s
            }

            onProgress?.invoke(0.80f)

            // 8. Studio Master Limiter & Normalization
            val masteredSamples = if (settings.limiterEnabled) {
                masterLimiter.process(mixedTrack, ceilingDb = settings.limiterCeilingDb, autoMakeup = true)
            } else {
                mixedTrack
            }

            onProgress?.invoke(0.90f)

            // 9. Write Mastered WAV
            writeWavFile(masteredSamples, outputMasterFile, sampleRate)

            onProgress?.invoke(1.0f)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun readWavSamples(file: File): FloatArray {
        val bytes = file.readBytes()
        if (bytes.size < 44) return FloatArray(0)

        // Find "data" chunk
        var dataOffset = 44
        for (i in 0 until bytes.size - 4) {
            if (bytes[i] == 'd'.code.toByte() &&
                bytes[i + 1] == 'a'.code.toByte() &&
                bytes[i + 2] == 't'.code.toByte() &&
                bytes[i + 3] == 'a'.code.toByte()
            ) {
                dataOffset = i + 8
                break
            }
        }

        val dataSize = bytes.size - dataOffset
        val numSamples = dataSize / 2
        val samples = FloatArray(numSamples)

        var b = dataOffset
        for (i in 0 until numSamples) {
            if (b + 1 >= bytes.size) break
            val low = bytes[b++].toInt() and 0xFF
            val high = bytes[b++].toInt()
            val sampleShort = ((high shl 8) or low).toShort()
            samples[i] = sampleShort / 32768.0f
        }

        return samples
    }

    private fun writeWavFile(samples: FloatArray, file: File, sampleRate: Int) {
        val channels = 1
        val totalAudioLen = samples.size * 2
        val totalDataLen = totalAudioLen + 36
        val byteRate = sampleRate * channels * 2

        file.parentFile?.mkdirs()
        FileOutputStream(file).use { out ->
            out.write("RIFF".toByteArray())
            out.write(intToByteArray(totalDataLen))
            out.write("WAVE".toByteArray())
            out.write("fmt ".toByteArray())
            out.write(intToByteArray(16))
            out.write(shortToByteArray(1)) // PCM
            out.write(shortToByteArray(channels.toShort()))
            out.write(intToByteArray(sampleRate))
            out.write(intToByteArray(byteRate))
            out.write(shortToByteArray((channels * 2).toShort()))
            out.write(shortToByteArray(16))
            out.write("data".toByteArray())
            out.write(intToByteArray(totalAudioLen))

            val buffer = ByteArray(samples.size * 2)
            var bIdx = 0
            for (sample in samples) {
                val clamped = (sample * 32767.0f).coerceIn(-32768f, 32767f).toInt().toShort()
                buffer[bIdx++] = (clamped.toInt() and 0xFF).toByte()
                buffer[bIdx++] = ((clamped.toInt() shr 8) and 0xFF).toByte()
            }
            out.write(buffer)
        }
    }

    private fun intToByteArray(v: Int): ByteArray = byteArrayOf(
        (v and 0xFF).toByte(),
        ((v shr 8) and 0xFF).toByte(),
        ((v shr 16) and 0xFF).toByte(),
        ((v shr 24) and 0xFF).toByte()
    )

    private fun shortToByteArray(v: Short): ByteArray = byteArrayOf(
        (v.toInt() and 0xFF).toByte(),
        ((v.toInt() shr 8) and 0xFF).toByte()
    )
}
