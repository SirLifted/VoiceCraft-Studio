package com.voicecraft.studio.data.model

import androidx.compose.ui.graphics.Color

enum class CoverArtFont(val displayName: String) {
    MODERN_BOLD("Modern Bold"),
    ELEGANT_SERIF("Elegant Serif"),
    URBAN_STREET("Urban Street"),
    CYBER_MONO("Cyber Monospace")
}

enum class CoverTexture(val displayName: String) {
    CLEAN("Clean"),
    VINYL_GROOVE("Vinyl Grooves"),
    FILM_GRAIN("Film Grain"),
    LIGHT_FLARE("Stage Flare")
}

data class CoverArtData(
    val title: String = "Untitled Master",
    val artist: String = "VoiceCraft Artist",
    val subtitle: String = "Produced with VoiceCraft Studio",
    val genreText: String = "Hip-Hop",
    val font: CoverArtFont = CoverArtFont.MODERN_BOLD,
    val textColor: Color = Color.White,
    val accentColor: Color = Color(0xFF00E5FF),
    val gradientColors: List<Color> = listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364)),
    val solidColor: Color? = null,
    val customImageUri: String? = null,
    val texture: CoverTexture = CoverTexture.VINYL_GROOVE,
    val showParentalAdvisory: Boolean = true,
    val showHiResAudio: Boolean = true,
    val showWaveformSticker: Boolean = true,
    val showVinylSticker: Boolean = false,
    val titleSizeSp: Float = 32f,
    val artistSizeSp: Float = 18f
)
