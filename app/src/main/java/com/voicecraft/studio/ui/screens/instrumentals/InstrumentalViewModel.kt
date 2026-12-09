package com.voicecraft.studio.ui.screens.instrumentals

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.voicecraft.studio.audio.AudioPlayer
import com.voicecraft.studio.data.model.Instrumental
import com.voicecraft.studio.data.model.MusicGenre
import com.voicecraft.studio.data.repository.InstrumentalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class InstrumentalViewModel(
    application: Application,
    val instrumentalRepository: InstrumentalRepository
) : AndroidViewModel(application) {

    val audioPlayer = AudioPlayer(application)

    private val _selectedGenreFilter = MutableStateFlow<MusicGenre?>(null)
    val selectedGenreFilter: StateFlow<MusicGenre?> = _selectedGenreFilter.asStateFlow()

    private val _currentPlayingBeatId = MutableStateFlow<String?>(null)
    val currentPlayingBeatId: StateFlow<String?> = _currentPlayingBeatId.asStateFlow()

    val isPlaying = audioPlayer.isPlaying
    val currentPosMs = audioPlayer.currentPositionMs
    val durationMs = audioPlayer.durationMs

    val allInstrumentals = instrumentalRepository.availableInstrumentals

    fun setGenreFilter(genre: MusicGenre?) {
        _selectedGenreFilter.value = genre
    }

    fun togglePlayBeat(instrumental: Instrumental) {
        if (_currentPlayingBeatId.value == instrumental.id && isPlaying.value) {
            audioPlayer.pause()
        } else if (_currentPlayingBeatId.value == instrumental.id && !isPlaying.value) {
            audioPlayer.resume()
        } else {
            viewModelScope.launch {
                val file = instrumentalRepository.getOrGenerateBeatFile(instrumental, durationSeconds = 30)
                _currentPlayingBeatId.value = instrumental.id
                audioPlayer.play(file.absolutePath, isLooping = true)
            }
        }
    }

    fun stop() {
        audioPlayer.stop()
        _currentPlayingBeatId.value = null
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.stop()
    }
}
