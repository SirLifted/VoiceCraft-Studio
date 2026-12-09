package com.voicecraft.studio.ui.screens.recorder

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.voicecraft.studio.audio.AudioPlayer
import com.voicecraft.studio.audio.VoiceRecorder
import com.voicecraft.studio.data.model.Instrumental
import com.voicecraft.studio.data.repository.InstrumentalRepository
import com.voicecraft.studio.data.repository.ProjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class RecorderViewModel(
    application: Application,
    val projectRepository: ProjectRepository,
    val instrumentalRepository: InstrumentalRepository
) : AndroidViewModel(application) {

    val voiceRecorder = VoiceRecorder(application)
    val audioPlayer = AudioPlayer(application)

    val isRecording = voiceRecorder.isRecording
    val isPaused = voiceRecorder.isPaused
    val currentAmplitude = voiceRecorder.currentAmplitude
    val elapsedSeconds = voiceRecorder.elapsedSeconds

    private val _isNoiseReductionEnabled = MutableStateFlow(true)
    val isNoiseReductionEnabled: StateFlow<Boolean> = _isNoiseReductionEnabled.asStateFlow()

    private val _selectedInstrumental = MutableStateFlow<Instrumental?>(null)
    val selectedInstrumental: StateFlow<Instrumental?> = _selectedInstrumental.asStateFlow()

    private val _lastRecordedFile = MutableStateFlow<File?>(null)
    val lastRecordedFile: StateFlow<File?> = _lastRecordedFile.asStateFlow()

    val isPlayingPreview = audioPlayer.isPlaying

    init {
        voiceRecorder.isNoiseReductionEnabled = true
    }

    fun toggleNoiseReduction() {
        val newState = !_isNoiseReductionEnabled.value
        _isNoiseReductionEnabled.value = newState
        voiceRecorder.isNoiseReductionEnabled = newState
    }

    fun selectInstrumental(instrumental: Instrumental?) {
        _selectedInstrumental.value = instrumental
    }

    fun startRecording() {
        val targetFile = projectRepository.createNewRecordingFile()
        val beat = _selectedInstrumental.value

        viewModelScope.launch {
            // If an instrumental is selected, start beat playback synchronized with recording
            if (beat != null) {
                val beatFile = instrumentalRepository.getOrGenerateBeatFile(beat, durationSeconds = 180)
                audioPlayer.play(beatFile.absolutePath, isLooping = true)
            }

            voiceRecorder.startRecording(targetFile) {
                // Triggered if 3-minute hard ceiling is hit
                audioPlayer.stop()
                val recorded = voiceRecorder.stopRecording()
                _lastRecordedFile.value = recorded
            }
        }
    }

    fun pauseRecording() {
        voiceRecorder.pauseRecording()
        audioPlayer.pause()
    }

    fun resumeRecording() {
        voiceRecorder.resumeRecording()
        audioPlayer.resume()
    }

    fun stopRecording() {
        audioPlayer.stop()
        val file = voiceRecorder.stopRecording()
        _lastRecordedFile.value = file
    }

    fun cancelRecording() {
        audioPlayer.stop()
        voiceRecorder.cancelRecording()
        _lastRecordedFile.value = null
    }

    fun playPreview() {
        val file = _lastRecordedFile.value ?: return
        audioPlayer.play(file.absolutePath)
    }

    fun stopPreview() {
        audioPlayer.stop()
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.stop()
        voiceRecorder.cancelRecording()
    }
}
