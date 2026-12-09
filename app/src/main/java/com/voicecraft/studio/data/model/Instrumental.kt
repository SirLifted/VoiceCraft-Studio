package com.voicecraft.studio.data.model

data class Instrumental(
    val id: String,
    val title: String,
    val genre: MusicGenre,
    val bpm: Int,
    val musicalKey: String,
    val durationSeconds: Int = 180, // Default 3 mins
    val localFilePath: String? = null,
    val isSynthesized: Boolean = true,
    val description: String = ""
)
