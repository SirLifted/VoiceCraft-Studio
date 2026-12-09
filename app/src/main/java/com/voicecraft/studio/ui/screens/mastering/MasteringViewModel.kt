package com.voicecraft.studio.ui.screens.mastering

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.voicecraft.studio.audio.AudioPlayer
import com.voicecraft.studio.audio.mixer.AudioMixer
import com.voicecraft.studio.data.model.Instrumental
import com.voicecraft.studio.data.model.MasteringSettings
import com.voicecraft.studio.data.model.MusicGenre
import com.voicecraft.studio.data.model.SongProject
import com.voicecraft.studio.data.repository.InstrumentalRepository
import com.voicecraft.studio.data.repository.ProjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class MasteringViewModel(
    application: Application,
    val projectRepository: ProjectRepository,
    val instrumentalRepository: InstrumentalRepository
) : AndroidViewModel(application) {

    val audioPlayer = AudioPlayer(application)
    private val audioMixer = AudioMixer(44100)

    private val _settings = MutableStateFlow(MasteringSettings())
    val settings: StateFlow<MasteringSettings> = _settings.asStateFlow()

    private val _currentVocalPath = MutableStateFlow<String?>(null)
    val currentVocalPath: StateFlow<String?> = _currentVocalPath.asStateFlow()

    private val _selectedInstrumental = MutableStateFlow<Instrumental?>(null)
    val selectedInstrumental: StateFlow<Instrumental?> = _selectedInstrumental.asStateFlow()

    private val _isRendering = MutableStateFlow(false)
    val isRendering: StateFlow<Boolean> = _isRendering.asStateFlow()

    private val _renderProgress = MutableStateFlow(0f)
    val renderProgress: StateFlow<Float> = _renderProgress.asStateFlow()

    private val _lastMasteredProject = MutableStateFlow<SongProject?>(null)
    val lastMasteredProject: StateFlow<SongProject?> = _lastMasteredProject.asStateFlow()

    val isPlayingMaster = audioPlayer.isPlaying
    val masterProgressMs = audioPlayer.currentPositionMs
    val masterDurationMs = audioPlayer.durationMs

    val musicalKeys = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
    val musicalScales = listOf("Minor", "Major", "Pentatonic", "Chromatic")

    fun loadVocalTrack(path: String, beatId: String? = null) {
        _currentVocalPath.value = path
        if (beatId != null) {
            val beat = instrumentalRepository.availableInstrumentals.find { it.id == beatId }
            _selectedInstrumental.value = beat
        } else if (_selectedInstrumental.value == null) {
            _selectedInstrumental.value = instrumentalRepository.availableInstrumentals.firstOrNull()
        }
    }

    fun setPitchShiftSemitones(semitones: Int) {
        _settings.value = _settings.value.copy(pitchShiftSemitones = semitones)
    }

    fun toggleAutoTune() {
        _settings.value = _settings.value.copy(autoTuneEnabled = !_settings.value.autoTuneEnabled)
    }

    fun setAutoTuneKey(key: String) {
        _settings.value = _settings.value.copy(autoTuneKey = key)
    }

    fun setAutoTuneScale(scale: String) {
        _settings.value = _settings.value.copy(autoTuneScale = scale)
    }

    fun setAutoTuneSpeed(speed: Float) {
        _settings.value = _settings.value.copy(autoTuneSpeed = speed)
    }

    fun setVocalVolume(vol: Float) {
        _settings.value = _settings.value.copy(vocalVolume = vol)
    }

    fun setBeatVolume(vol: Float) {
        _settings.value = _settings.value.copy(beatVolume = vol)
    }

    fun setEqLow(db: Float) {
        _settings.value = _settings.value.copy(eqLowGainDb = db)
    }

    fun setEqMid(db: Float) {
        _settings.value = _settings.value.copy(eqMidGainDb = db)
    }

    fun setEqHigh(db: Float) {
        _settings.value = _settings.value.copy(eqHighGainDb = db)
    }

    fun setReverbMix(mix: Float) {
        _settings.value = _settings.value.copy(reverbMix = mix, reverbEnabled = mix > 0.01f)
    }

    fun setReverbRoomSize(size: Float) {
        _settings.value = _settings.value.copy(reverbRoomSize = size)
    }

    fun setDelayMix(mix: Float) {
        _settings.value = _settings.value.copy(delayMix = mix, delayEnabled = mix > 0.01f)
    }

    fun selectInstrumental(instrumental: Instrumental?) {
        _selectedInstrumental.value = instrumental
    }

    fun masterAndExport(
        title: String = "Mastered Release",
        artist: String = "VoiceCraft Artist",
        onFinished: ((SongProject) -> Unit)? = null
    ) {
        val vocalPath = _currentVocalPath.value ?: return
        val vocalFile = File(vocalPath)
        if (!vocalFile.exists()) return

        _isRendering.value = true
        _renderProgress.value = 0.05f

        viewModelScope.launch {
            val beat = _selectedInstrumental.value
            val beatFile = beat?.let { instrumentalRepository.getFullMasterBeatFile(it, durationSeconds = 180) }

            val masterOutputFile = File(
                projectRepository.mastersDir,
                "master_${System.currentTimeMillis()}.wav"
            )

            val success = audioMixer.masterProduction(
                vocalWavFile = vocalFile,
                beatWavFile = beatFile,
                settings = _settings.value,
                outputMasterFile = masterOutputFile,
                onProgress = { progress ->
                    _renderProgress.value = progress
                }
            )

            _isRendering.value = false

            if (success) {
                val project = SongProject(
                    id = "proj_${System.currentTimeMillis()}",
                    title = title,
                    artist = artist,
                    genre = beat?.genre ?: MusicGenre.HIP_HOP_TRAP,
                    vocalAudioPath = vocalPath,
                    beatAudioPath = beatFile?.absolutePath,
                    masteredAudioPath = masterOutputFile.absolutePath,
                    durationSeconds = 180,
                    settings = _settings.value
                )
                projectRepository.addProject(project)
                _lastMasteredProject.value = project
                onFinished?.invoke(project)
            }
        }
    }

    fun playMasteredAudio() {
        val path = _lastMasteredProject.value?.masteredAudioPath ?: return
        audioPlayer.play(path)
    }

    fun stopMasterPlayback() {
        audioPlayer.stop()
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.stop()
    }
}
