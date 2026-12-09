package com.voicecraft.studio.data.repository

import android.content.Context
import android.graphics.Bitmap
import com.voicecraft.studio.data.model.MusicGenre
import com.voicecraft.studio.data.model.SongProject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream

class ProjectRepository(private val context: Context) {

    val recordingsDir = File(context.filesDir, "recordings").apply { mkdirs() }
    val mastersDir = File(context.filesDir, "masters").apply { mkdirs() }
    val coversDir = File(context.filesDir, "covers").apply { mkdirs() }

    private val _projects = MutableStateFlow<List<SongProject>>(emptyList())
    val projects: StateFlow<List<SongProject>> = _projects.asStateFlow()

    private val _currentRecordingFile = MutableStateFlow<File?>(null)
    val currentRecordingFile: StateFlow<File?> = _currentRecordingFile.asStateFlow()

    fun createNewRecordingFile(): File {
        val file = File(recordingsDir, "vocal_${System.currentTimeMillis()}.wav")
        _currentRecordingFile.value = file
        return file
    }

    fun saveCoverArtBitmap(bitmap: Bitmap, songId: String): File {
        val file = File(coversDir, "cover_${songId}.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
        }
        return file
    }

    fun addProject(project: SongProject) {
        _projects.value = listOf(project) + _projects.value
    }

    fun deleteProject(projectId: String) {
        val proj = _projects.value.find { it.id == projectId }
        proj?.let {
            it.masteredAudioPath?.let { path -> File(path).delete() }
            it.coverArtImagePath?.let { path -> File(path).delete() }
        }
        _projects.value = _projects.value.filter { it.id != projectId }
    }
}
