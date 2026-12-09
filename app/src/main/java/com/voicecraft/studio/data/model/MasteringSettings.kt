package com.voicecraft.studio.data.model

data class MasteringSettings(
    // Pitch & AutoTune
    val pitchShiftSemitones: Int = 0, // -12 to +12
    val autoTuneEnabled: Boolean = false,
    val autoTuneKey: String = "C",
    val autoTuneScale: String = "Minor", // Chromatic, Major, Minor, Pentatonic
    val autoTuneSpeed: Float = 0.8f, // 0.0 (subtle) to 1.0 (hard T-Pain)

    // Track Volumes
    val vocalVolume: Float = 1.0f,
    val beatVolume: Float = 0.8f,
    val sfxVolume: Float = 0.5f,

    // 3-Band Equalizer (dB)
    val eqLowGainDb: Float = 0f,   // -12dB to +12dB
    val eqMidGainDb: Float = 0f,   // -12dB to +12dB
    val eqHighGainDb: Float = 1.5f, // crisp high end

    // Studio Reverb
    val reverbEnabled: Boolean = true,
    val reverbMix: Float = 0.25f,     // dry/wet
    val reverbRoomSize: Float = 0.65f, // room scale

    // Studio Delay
    val delayEnabled: Boolean = false,
    val delayMix: Float = 0.20f,
    val delayFeedback: Float = 0.35f,

    // Master Limiter & Normalization
    val limiterEnabled: Boolean = true,
    val limiterCeilingDb: Float = -0.3f, // broadcast standard headroom

    // Max Production Length
    val maxDurationSeconds: Int = 180 // 3 minutes max enforced ceiling
)
