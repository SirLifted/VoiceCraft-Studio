package com.voicecraft.studio.data.model

data class SongProject(
    val id: String,
    val title: String,
    val artist: String,
    val genre: MusicGenre,
    val vocalAudioPath: String,
    val beatAudioPath: String? = null,
    val masteredAudioPath: String? = null,
    val coverArtImagePath: String? = null,
    val durationSeconds: Int = 0,
    val createdAtTimestamp: Long = System.currentTimeMillis(),
    val settings: MasteringSettings = MasteringSettings()
)
