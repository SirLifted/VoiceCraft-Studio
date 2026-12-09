package com.voicecraft.studio.ui.screens.coverstudio

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.voicecraft.studio.data.model.CoverArtData
import com.voicecraft.studio.data.model.CoverArtFont
import com.voicecraft.studio.data.model.CoverTexture
import com.voicecraft.studio.data.repository.ProjectRepository
import com.voicecraft.studio.ui.components.renderCoverArtToBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class CoverStudioViewModel(
    application: Application,
    val projectRepository: ProjectRepository
) : AndroidViewModel(application) {

    private val _coverData = MutableStateFlow(CoverArtData())
    val coverData: StateFlow<CoverArtData> = _coverData.asStateFlow()

    private val _lastExportedFile = MutableStateFlow<File?>(null)
    val lastExportedFile: StateFlow<File?> = _lastExportedFile.asStateFlow()

    val gradientPresets: List<Pair<String, List<Color>>> = listOf(
        "Cyberpunk" to listOf(Color(0xFF0A0E2A), Color(0xFF5E35B1), Color(0xFF00E5FF)),
        "Midnight Trap" to listOf(Color(0xFF12002B), Color(0xFF311B92), Color(0xFF7C4DFF)),
        "Afro Sunset" to listOf(Color(0xFF260801), Color(0xFFBF360C), Color(0xFFFFD600)),
        "Golden Hour" to listOf(Color(0xFF1C1300), Color(0xFFE65100), Color(0xFFFFD700)),
        "Retro Neon" to listOf(Color(0xFF880E4F), Color(0xFFC2185B), Color(0xFF00E5FF)),
        "Dark Monolith" to listOf(Color(0xFF0D0F14), Color(0xFF1E2430), Color(0xFF2B3648))
    )

    fun updateTitle(title: String) {
        _coverData.value = _coverData.value.copy(title = title)
    }

    fun updateArtist(artist: String) {
        _coverData.value = _coverData.value.copy(artist = artist)
    }

    fun updateGenreText(genre: String) {
        _coverData.value = _coverData.value.copy(genreText = genre)
    }

    fun setGradient(colors: List<Color>) {
        _coverData.value = _coverData.value.copy(gradientColors = colors, solidColor = null)
    }

    fun setFont(font: CoverArtFont) {
        _coverData.value = _coverData.value.copy(font = font)
    }

    fun setTexture(texture: CoverTexture) {
        _coverData.value = _coverData.value.copy(texture = texture)
    }

    fun toggleParentalAdvisory() {
        _coverData.value = _coverData.value.copy(
            showParentalAdvisory = !_coverData.value.showParentalAdvisory
        )
    }

    fun toggleHiResAudio() {
        _coverData.value = _coverData.value.copy(
            showHiResAudio = !_coverData.value.showHiResAudio
        )
    }

    fun toggleWaveformSticker() {
        _coverData.value = _coverData.value.copy(
            showWaveformSticker = !_coverData.value.showWaveformSticker
        )
    }

    fun setAccentColor(color: Color) {
        _coverData.value = _coverData.value.copy(accentColor = color)
    }

    fun exportCoverArt(onComplete: ((File) -> Unit)? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            val bitmap = renderCoverArtToBitmap(_coverData.value, sizePx = 1000)
            val file = projectRepository.saveCoverArtBitmap(bitmap, "release_${System.currentTimeMillis()}")
            _lastExportedFile.value = file
            onComplete?.invoke(file)
        }
    }
}
