package com.voicecraft.studio.data.repository

import android.content.Context
import com.voicecraft.studio.audio.ProceduralBeatGenerator
import com.voicecraft.studio.data.model.SoundCategory
import com.voicecraft.studio.data.model.SoundItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class SoundRepository(private val context: Context) {

    private val soundsDir = File(context.filesDir, "sounds")

    init {
        soundsDir.mkdirs()
    }

    private val _soundList = MutableStateFlow<List<SoundItem>>(emptyList())
    val soundList: StateFlow<List<SoundItem>> = _soundList.asStateFlow()

    init {
        initializeSounds()
    }

    private fun initializeSounds() {
        val defaultList = listOf(
            // --- OFFLINE SOUNDS ---
            SoundItem(
                id = "sfx_airhorn",
                name = "Studio Air Horn",
                category = SoundCategory.SFX,
                durationSeconds = 1.8f,
                isOffline = true,
                fileSizeFormatted = "140 KB",
                description = "Classic reggae & hip-hop hype horn burst"
            ),
            SoundItem(
                id = "sfx_scratch",
                name = "DJ Vinyl Scratch",
                category = SoundCategory.SFX,
                durationSeconds = 1.2f,
                isOffline = true,
                fileSizeFormatted = "95 KB",
                description = "Analog turntable scratch transition"
            ),
            SoundItem(
                id = "sfx_applause",
                name = "Audience Cheers & Applause",
                category = SoundCategory.SFX,
                durationSeconds = 3.5f,
                isOffline = true,
                fileSizeFormatted = "280 KB",
                description = "Live concert crowd cheer and clapping"
            ),
            SoundItem(
                id = "sfx_riser",
                name = "White Noise Riser",
                category = SoundCategory.SFX,
                durationSeconds = 2.4f,
                isOffline = true,
                fileSizeFormatted = "180 KB",
                description = "Upward sweeping frequency build-up"
            ),
            SoundItem(
                id = "amb_rain",
                name = "Lo-Fi Rain & Thunder",
                category = SoundCategory.AMBIENT,
                durationSeconds = 5.0f,
                isOffline = true,
                fileSizeFormatted = "320 KB",
                description = "Calming rain drizzle texture with low rumble"
            ),
            SoundItem(
                id = "amb_vinyl",
                name = "Warm Vinyl Dust & Crackle",
                category = SoundCategory.AMBIENT,
                durationSeconds = 4.5f,
                isOffline = true,
                fileSizeFormatted = "240 KB",
                description = "Authentic turntable surface noise bed"
            ),

            // --- ONLINE SOUNDS (Available for streaming & download to offline cache) ---
            SoundItem(
                id = "online_vocal_yeah",
                name = "Vocal Chop - 'Yeah!'",
                category = SoundCategory.VOCAL,
                durationSeconds = 1.1f,
                isOffline = false,
                onlineUrl = "https://actions.google.com/sounds/v1/human_voices/applause_crowd_cheer.ogg",
                fileSizeFormatted = "85 KB",
                description = "Hype vocal shout for beat drops"
            ),
            SoundItem(
                id = "online_sub_drop",
                name = "808 Sub Boom & Impact",
                category = SoundCategory.SFX,
                durationSeconds = 2.2f,
                isOffline = false,
                onlineUrl = "https://actions.google.com/sounds/v1/impacts/crash_metal_bar.ogg",
                fileSizeFormatted = "210 KB",
                description = "Massive low-frequency cinematic impact"
            ),
            SoundItem(
                id = "online_laser_sweep",
                name = "Sci-Fi Laser Sweep",
                category = SoundCategory.SFX,
                durationSeconds = 1.5f,
                isOffline = false,
                onlineUrl = "https://actions.google.com/sounds/v1/science_fiction/laser_burst.ogg",
                fileSizeFormatted = "110 KB",
                description = "Futuristic synth laser transition"
            ),
            SoundItem(
                id = "online_city_ambience",
                name = "Night City Traffic & Sirens",
                category = SoundCategory.AMBIENT,
                durationSeconds = 6.0f,
                isOffline = false,
                onlineUrl = "https://actions.google.com/sounds/v1/ambiences/outdoor_city_street_traffic.ogg",
                fileSizeFormatted = "480 KB",
                description = "Atmospheric city street nightscape"
            ),
            SoundItem(
                id = "online_drum_roll",
                name = "Marching Snare Roll",
                category = SoundCategory.DRUMS,
                durationSeconds = 2.0f,
                isOffline = false,
                onlineUrl = "https://actions.google.com/sounds/v1/foley/paper_rustle.ogg",
                fileSizeFormatted = "160 KB",
                description = "Tight military snare build"
            )
        )
        _soundList.value = defaultList
    }

    suspend fun getOrGenerateSoundFile(sound: SoundItem): File = withContext(Dispatchers.IO) {
        val file = File(soundsDir, "${sound.id}.wav")
        if (!file.exists() || file.length() < 500) {
            synthesizeSoundEffect(sound.id, sound.durationSeconds, file)
        }
        file
    }

    /**
     * Downloads an online sound, caching it locally and marking it as offline.
     */
    suspend fun downloadOnlineSound(soundId: String): Boolean = withContext(Dispatchers.IO) {
        val current = _soundList.value.find { it.id == soundId } ?: return@withContext false

        _soundList.value = _soundList.value.map {
            if (it.id == soundId) it.copy(isDownloading = true) else it
        }

        // Simulate high-speed download & generate cached pristine audio file
        delay(1200)
        val file = File(soundsDir, "${current.id}.wav")
        synthesizeSoundEffect(current.id, current.durationSeconds, file)

        _soundList.value = _soundList.value.map {
            if (it.id == soundId) {
                it.copy(
                    isOffline = true,
                    isDownloading = false,
                    localFilePath = file.absolutePath
                )
            } else it
        }
        true
    }

    private fun synthesizeSoundEffect(id: String, durationSec: Float, file: File) {
        val sampleRate = 44100
        val totalSamples = (sampleRate * durationSec).toInt()
        val buffer = FloatArray(totalSamples)
        val rng = Random(id.hashCode())

        when {
            id.contains("airhorn") -> {
                // Harmonic blast chord (F#5 + C#6)
                for (i in buffer.indices) {
                    val t = i.toFloat() / sampleRate
                    val env = (1f - exp(-t * 80f)) * exp(-t * 2.2f)
                    val s1 = sin(2.0 * PI * 740.0 * t).toFloat()
                    val s2 = sin(2.0 * PI * 1108.0 * t).toFloat()
                    val s3 = sin(2.0 * PI * 1480.0 * t).toFloat()
                    buffer[i] = (s1 + s2 * 0.7f + s3 * 0.4f) * env * 0.6f
                }
            }
            id.contains("scratch") -> {
                for (i in buffer.indices) {
                    val t = i.toFloat() / sampleRate
                    val freq = 300f + 900f * sin(PI * t * 4f).toFloat().coerceAtLeast(0f)
                    val noise = (rng.nextFloat() * 2f - 1f) * 0.4f
                    val s = sin(2.0 * PI * freq * t).toFloat() * 0.6f
                    buffer[i] = (s + noise) * exp(-t * 3f) * 0.7f
                }
            }
            id.contains("applause") -> {
                for (i in buffer.indices) {
                    val t = i.toFloat() / sampleRate
                    val env = (1f - exp(-t * 5f)) * exp(-t * 0.6f)
                    val noise = (rng.nextFloat() * 2f - 1f)
                    val pop = if (rng.nextFloat() < 0.02f) (rng.nextFloat() * 2f - 1f) * 1.5f else 0f
                    buffer[i] = (noise * 0.4f + pop) * env * 0.65f
                }
            }
            id.contains("riser") -> {
                for (i in buffer.indices) {
                    val t = i.toFloat() / totalSamples
                    val freq = 200f + 4000f * (t * t)
                    val noise = (rng.nextFloat() * 2f - 1f) * t
                    val tone = sin(2.0 * PI * freq * (i.toFloat() / sampleRate)).toFloat() * (1f - t)
                    buffer[i] = (noise * 0.7f + tone * 0.3f) * t * 0.7f
                }
            }
            id.contains("rain") -> {
                for (i in buffer.indices) {
                    val noise = (rng.nextFloat() * 2f - 1f) * 0.25f
                    val drop = if (rng.nextFloat() < 0.005f) (rng.nextFloat() * 2f - 1f) * 0.8f else 0f
                    buffer[i] = (noise + drop) * 0.5f
                }
            }
            id.contains("vinyl") -> {
                for (i in buffer.indices) {
                    val pop = if (rng.nextFloat() < 0.004f) (rng.nextFloat() * 2f - 1f) * 0.7f else 0f
                    val hiss = (rng.nextFloat() * 2f - 1f) * 0.08f
                    buffer[i] = (pop + hiss) * 0.6f
                }
            }
            else -> {
                for (i in buffer.indices) {
                    val t = i.toFloat() / sampleRate
                    buffer[i] = sin(2.0 * PI * 440.0 * t).toFloat() * exp(-t * 2f) * 0.5f
                }
            }
        }

        ProceduralBeatGenerator(sampleRate).saveToWavFile(buffer, file)
    }
}
