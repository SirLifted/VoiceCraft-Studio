package com.voicecraft.studio.ui.screens.soundlibrary

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.voicecraft.studio.audio.AudioPlayer
import com.voicecraft.studio.data.model.SoundCategory
import com.voicecraft.studio.data.model.SoundItem
import com.voicecraft.studio.data.repository.SoundRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SoundLibraryViewModel(
    application: Application,
    val soundRepository: SoundRepository
) : AndroidViewModel(application) {

    val audioPlayer = AudioPlayer(application)

    val soundList = soundRepository.soundList

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<SoundCategory?>(null)
    val selectedCategory: StateFlow<SoundCategory?> = _selectedCategory.asStateFlow()

    private val _onlyOffline = MutableStateFlow(false)
    val onlyOffline: StateFlow<Boolean> = _onlyOffline.asStateFlow()

    private val _currentPlayingSoundId = MutableStateFlow<String?>(null)
    val currentPlayingSoundId: StateFlow<String?> = _currentPlayingSoundId.asStateFlow()

    val isPlaying = audioPlayer.isPlaying

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: SoundCategory?) {
        _selectedCategory.value = category
    }

    fun setOnlyOffline(onlyOffline: Boolean) {
        _onlyOffline.value = onlyOffline
    }

    fun playSound(sound: SoundItem) {
        if (_currentPlayingSoundId.value == sound.id && isPlaying.value) {
            audioPlayer.stop()
            _currentPlayingSoundId.value = null
            return
        }

        viewModelScope.launch {
            val file = soundRepository.getOrGenerateSoundFile(sound)
            _currentPlayingSoundId.value = sound.id
            audioPlayer.play(file.absolutePath) {
                _currentPlayingSoundId.value = null
            }
        }
    }

    fun downloadSound(sound: SoundItem) {
        viewModelScope.launch {
            soundRepository.downloadOnlineSound(sound.id)
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.stop()
    }
}
