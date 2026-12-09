package com.voicecraft.studio.data.model

import androidx.compose.ui.graphics.Color

enum class MusicGenre(
    val title: String,
    val defaultBpm: Int,
    val defaultKey: String,
    val description: String,
    val gradientColors: List<Color>
) {
    HIP_HOP_TRAP(
        title = "Hip-Hop / Trap",
        defaultBpm = 140,
        defaultKey = "C Minor",
        description = "Hard-hitting 808 subs, rapid hi-hat rolls, and punchy claps",
        gradientColors = listOf(Color(0xFF1E0533), Color(0xFF6200EA), Color(0xFF00E5FF))
    ),
    AFROBEAT(
        title = "Afrobeat",
        defaultBpm = 105,
        defaultKey = "F Major",
        description = "Groovy syncopated shakers, rich log-drums, and vibrant brass vibes",
        gradientColors = listOf(Color(0xFF3E2723), Color(0xFFFF6D00), Color(0xFFFFD600))
    ),
    POP_DANCE(
        title = "Pop / Dance",
        defaultBpm = 124,
        defaultKey = "A Minor",
        description = "Upbeat four-on-the-floor kick, catchy synth chords, and bright energy",
        gradientColors = listOf(Color(0xFF880E4F), Color(0xFFFF4081), Color(0xFF00E5FF))
    ),
    RNB_SOUL(
        title = "R&B / Soul",
        defaultBpm = 85,
        defaultKey = "Eb Major",
        description = "Smooth electric piano chords, silky basslines, and laid-back groove",
        gradientColors = listOf(Color(0xFF1A237E), Color(0xFF3949AB), Color(0xFF7C4DFF))
    ),
    ROCK_ACOUSTIC(
        title = "Rock / Acoustic",
        defaultBpm = 110,
        defaultKey = "G Major",
        description = "Driving acoustic strums, punchy room drums, and melodic bass",
        gradientColors = listOf(Color(0xFF263238), Color(0xFF455A64), Color(0xFFFF9100))
    ),
    LO_FI_CHILL(
        title = "Lo-Fi Chill",
        defaultBpm = 78,
        defaultKey = "D Minor",
        description = "Warm vinyl crackle, mellow jazz chords, and relaxed dusty drums",
        gradientColors = listOf(Color(0xFF212121), Color(0xFF5D4037), Color(0xFFBCAAA4))
    ),
    REGGAE(
        title = "Reggae / Dancehall",
        defaultBpm = 96,
        defaultKey = "A Minor",
        description = "Classic offbeat guitar skank, deep sub-bass, and riddim groove",
        gradientColors = listOf(Color(0xFF1B5E20), Color(0xFFFFD600), Color(0xFFD50000))
    ),
    ELECTRONIC_EDM(
        title = "Electronic / EDM",
        defaultBpm = 128,
        defaultKey = "F Minor",
        description = "Pulsating synth arps, building risers, and euphoric festival drops",
        gradientColors = listOf(Color(0xFF004D40), Color(0xFF00B0FF), Color(0xFFD500F9))
    )
}
