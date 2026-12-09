package com.voicecraft.studio.data.repository

import android.content.Context
import com.voicecraft.studio.audio.ProceduralBeatGenerator
import com.voicecraft.studio.data.model.Instrumental
import com.voicecraft.studio.data.model.MusicGenre
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class InstrumentalRepository(private val context: Context) {

    private val beatGenerator = ProceduralBeatGenerator(44100)
    private val beatsDir = File(context.filesDir, "instrumentals")

    init {
        beatsDir.mkdirs()
    }

    val availableInstrumentals: List<Instrumental> = listOf(
        Instrumental(
            id = "hiphop_1",
            title = "Midnight Trap 808",
            genre = MusicGenre.HIP_HOP_TRAP,
            bpm = 140,
            musicalKey = "C Minor",
            description = "Sub heavy 808 slides, rattling hi-hats, and punchy trap clap"
        ),
        Instrumental(
            id = "afrobeat_1",
            title = "Lagos Groove & Log Drums",
            genre = MusicGenre.AFROBEAT,
            bpm = 105,
            musicalKey = "F Major",
            description = "Syncopated afro percussion, bouncy log drums, and bright marimba vibes"
        ),
        Instrumental(
            id = "pop_1",
            title = "Neon Club Anthem",
            genre = MusicGenre.POP_DANCE,
            bpm = 124,
            musicalKey = "A Minor",
            description = "Four-on-the-floor driving kick, bright synth chords, and high energy"
        ),
        Instrumental(
            id = "rnb_1",
            title = "Velvet Midnight Soul",
            genre = MusicGenre.RNB_SOUL,
            bpm = 85,
            musicalKey = "Eb Major",
            description = "Smooth Rhodes electric piano, silky bassline, and laid-back groove"
        ),
        Instrumental(
            id = "rock_1",
            title = "Acoustic Sunset Drive",
            genre = MusicGenre.ROCK_ACOUSTIC,
            bpm = 110,
            musicalKey = "G Major",
            description = "Driving acoustic guitar strums, lively room drums, and rock feel"
        ),
        Instrumental(
            id = "lofi_1",
            title = "Rainy Window Coffee",
            genre = MusicGenre.LO_FI_CHILL,
            bpm = 78,
            musicalKey = "D Minor",
            description = "Warm vinyl crackle, nostalgic jazz keys, and relaxed boom-bap drums"
        ),
        Instrumental(
            id = "reggae_1",
            title = "Kingston Island Riddim",
            genre = MusicGenre.REGGAE,
            bpm = 96,
            musicalKey = "A Minor",
            description = "Authentic offbeat skank guitar, deep sub-bass line, and one-drop groove"
        ),
        Instrumental(
            id = "edm_1",
            title = "Cyberpulse Festival Drop",
            genre = MusicGenre.ELECTRONIC_EDM,
            bpm = 128,
            musicalKey = "F Minor",
            description = "Pulsating synth arpeggios, build-up energy, and euphoric drops"
        )
    )

    /**
     * Ensures an instrumental WAV file exists on disk, synthesizing it if not already cached.
     */
    suspend fun getOrGenerateBeatFile(instrumental: Instrumental, durationSeconds: Int = 30): File = withContext(Dispatchers.IO) {
        val file = File(beatsDir, "${instrumental.id}.wav")
        if (!file.exists() || file.length() < 1000) {
            val samples = beatGenerator.generateBeat(instrumental.genre, durationSeconds)
            beatGenerator.saveToWavFile(samples, file)
        }
        file
    }

    suspend fun getFullMasterBeatFile(instrumental: Instrumental, durationSeconds: Int = 180): File = withContext(Dispatchers.IO) {
        val file = File(beatsDir, "${instrumental.id}_full.wav")
        if (!file.exists() || file.length() < 1000) {
            val samples = beatGenerator.generateBeat(instrumental.genre, durationSeconds)
            beatGenerator.saveToWavFile(samples, file)
        }
        file
    }
}
