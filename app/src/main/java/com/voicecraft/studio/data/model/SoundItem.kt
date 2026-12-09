package com.voicecraft.studio.data.model

enum class SoundCategory(val displayName: String) {
    SFX("Sound Effects"),
    AMBIENT("Ambience & FX"),
    VOCAL("Vocal Chops"),
    DRUMS("Drum Hits & Loops")
}

data class SoundItem(
    val id: String,
    val name: String,
    val category: SoundCategory,
    val durationSeconds: Float,
    val isOffline: Boolean,
    val localFilePath: String? = null,
    val onlineUrl: String? = null,
    val isDownloading: Boolean = false,
    val fileSizeFormatted: String = "120 KB",
    val description: String = ""
)
