package com.voicecraft.studio.audio

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

/**
 * Universal Audio Player for Instrumentals, Sound Effects, and Mastered Tracks.
 */
class AudioPlayer(private val context: Context) {
    private val tag = "AudioPlayer"
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0)
    val currentPositionMs: StateFlow<Int> = _currentPositionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0)
    val durationMs: StateFlow<Int> = _durationMs.asStateFlow()

    private val _currentPlayingPath = MutableStateFlow<String?>(null)
    val currentPlayingPath: StateFlow<String?> = _currentPlayingPath.asStateFlow()

    fun play(filePath: String, isLooping: Boolean = false, onCompletion: (() -> Unit)? = null) {
        stop()

        try {
            val file = File(filePath)
            val uri = if (file.exists()) Uri.fromFile(file) else Uri.parse(filePath)

            mediaPlayer = MediaPlayer().apply {
                setDataSource(context, uri)
                this.isLooping = isLooping
                prepare()
                start()

                _isPlaying.value = true
                _durationMs.value = duration
                _currentPlayingPath.value = filePath

                setOnCompletionListener {
                    if (!isLooping) {
                        _isPlaying.value = false
                        _currentPositionMs.value = 0
                        stopProgressTracker()
                        onCompletion?.invoke()
                    }
                }
            }

            startProgressTracker()
        } catch (e: Exception) {
            Log.e(tag, "Failed to play audio: $filePath", e)
            _isPlaying.value = false
        }
    }

    fun pause() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                _isPlaying.value = false
            }
        }
    }

    fun resume() {
        mediaPlayer?.let {
            if (!it.isPlaying) {
                it.start()
                _isPlaying.value = true
                startProgressTracker()
            }
        }
    }

    fun seekTo(positionMs: Int) {
        mediaPlayer?.seekTo(positionMs)
        _currentPositionMs.value = positionMs
    }

    fun stop() {
        stopProgressTracker()
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (e: Exception) {
            Log.e(tag, "Error releasing MediaPlayer", e)
        }
        mediaPlayer = null
        _isPlaying.value = false
        _currentPositionMs.value = 0
        _currentPlayingPath.value = null
    }

    private fun startProgressTracker() {
        stopProgressTracker()
        progressJob = scope.launch {
            while (isActive && _isPlaying.value) {
                mediaPlayer?.let {
                    if (it.isPlaying) {
                        _currentPositionMs.value = it.currentPosition
                    }
                }
                delay(100)
            }
        }
    }

    private fun stopProgressTracker() {
        progressJob?.cancel()
        progressJob = null
    }
}
