package com.voicecraft.studio.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.AutomaticGainControl
import android.media.audiofx.NoiseSuppressor
import android.util.Log
import com.voicecraft.studio.audio.dsp.NoiseGate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.math.max

/**
 * High-fidelity Voice Recorder with Hardware & Software Noise Reduction,
 * live waveform amplitude stream, and strict 180-second (3 mins max) limit.
 */
class VoiceRecorder(
    private val context: Context,
    private val sampleRate: Int = 44100
) {
    private val tag = "VoiceRecorder"
    private var audioRecord: AudioRecord? = null
    private var noiseSuppressor: NoiseSuppressor? = null
    private var echoCanceler: AcousticEchoCanceler? = null
    private var gainControl: AutomaticGainControl? = null

    private val softwareNoiseGate = NoiseGate(threshold = 0.012f, sampleRate = sampleRate)

    private var recordingJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _currentAmplitude = MutableStateFlow(0f)
    val currentAmplitude: StateFlow<Float> = _currentAmplitude.asStateFlow()

    private val _elapsedSeconds = MutableStateFlow(0)
    val elapsedSeconds: StateFlow<Int> = _elapsedSeconds.asStateFlow()

    private var currentPcmFile: File? = null
    private var currentOutputFile: File? = null

    var isNoiseReductionEnabled: Boolean = true
        set(value) {
            field = value
            noiseSuppressor?.enabled = value
        }

    val isHardwareNoiseSuppressionSupported: Boolean
        get() = NoiseSuppressor.isAvailable()

    @SuppressLint("MissingPermission")
    fun startRecording(outputWavFile: File, onDurationReached: (() -> Unit)? = null): Boolean {
        if (_isRecording.value) return false

        val channelConfig = AudioFormat.CHANNEL_IN_MONO
        val audioFormat = AudioFormat.ENCODING_PCM_16BIT
        val bufferSize = max(
            AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat),
            4096
        )

        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                sampleRate,
                channelConfig,
                audioFormat,
                bufferSize
            )

            if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
                Log.e(tag, "AudioRecord failed to initialize")
                audioRecord?.release()
                audioRecord = null
                return false
            }

            val sessionId = audioRecord?.audioSessionId ?: 0
            if (sessionId != 0 && NoiseSuppressor.isAvailable()) {
                noiseSuppressor = NoiseSuppressor.create(sessionId)?.apply {
                    enabled = isNoiseReductionEnabled
                }
            }
            if (sessionId != 0 && AcousticEchoCanceler.isAvailable()) {
                echoCanceler = AcousticEchoCanceler.create(sessionId)?.apply {
                    enabled = true
                }
            }
            if (sessionId != 0 && AutomaticGainControl.isAvailable()) {
                gainControl = AutomaticGainControl.create(sessionId)?.apply {
                    enabled = true
                }
            }

            currentOutputFile = outputWavFile
            val pcmFile = File(context.cacheDir, "temp_recording_${System.currentTimeMillis()}.pcm")
            currentPcmFile = pcmFile

            audioRecord?.startRecording()
            _isRecording.value = true
            _isPaused.value = false
            _elapsedSeconds.value = 0
            softwareNoiseGate.reset()

            recordingJob = scope.launch {
                val shortBuffer = ShortArray(bufferSize / 2)
                val byteBuffer = ByteArray(bufferSize)
                var totalSamplesRecorded = 0L

                FileOutputStream(pcmFile).use { fos ->
                    while (isActive && _isRecording.value) {
                        if (_isPaused.value) {
                            Thread.sleep(50)
                            continue
                        }

                        val readShorts = audioRecord?.read(shortBuffer, 0, shortBuffer.size) ?: 0
                        if (readShorts > 0) {
                            // Apply software noise reduction gate & rumble filter if enabled
                            if (isNoiseReductionEnabled) {
                                softwareNoiseGate.processBuffer(shortBuffer, readShorts, enableLowCut = true)
                            }

                            // Calculate peak amplitude for live visualizer
                            var maxAmp = 0
                            var bIdx = 0
                            for (i in 0 until readShorts) {
                                val s = shortBuffer[i]
                                val a = abs(s.toInt())
                                if (a > maxAmp) maxAmp = a

                                byteBuffer[bIdx++] = (s.toInt() and 0xFF).toByte()
                                byteBuffer[bIdx++] = ((s.toInt() shr 8) and 0xFF).toByte()
                            }
                            _currentAmplitude.value = (maxAmp / 32768f).coerceIn(0f, 1f)

                            fos.write(byteBuffer, 0, readShorts * 2)
                            totalSamplesRecorded += readShorts

                            val seconds = (totalSamplesRecorded / sampleRate).toInt()
                            _elapsedSeconds.value = seconds

                            // Strict 3 mins (180 seconds) ceiling
                            if (seconds >= 180) {
                                stopRecording()
                                onDurationReached?.invoke()
                                break
                            }
                        }
                    }
                }
            }
            return true
        } catch (e: Exception) {
            Log.e(tag, "Error starting audio recording", e)
            cleanup()
            return false
        }
    }

    fun pauseRecording() {
        if (_isRecording.value) {
            _isPaused.value = true
        }
    }

    fun resumeRecording() {
        if (_isRecording.value) {
            _isPaused.value = false
        }
    }

    fun stopRecording(): File? {
        if (!_isRecording.value) return null
        _isRecording.value = false
        _isPaused.value = false
        _currentAmplitude.value = 0f

        recordingJob?.cancel()
        recordingJob = null

        try {
            audioRecord?.stop()
        } catch (e: Exception) {
            Log.e(tag, "Error stopping AudioRecord", e)
        }
        cleanup()

        val pcm = currentPcmFile
        val targetWav = currentOutputFile
        if (pcm != null && targetWav != null && pcm.exists() && pcm.length() > 0) {
            convertPcmToWav(pcm, targetWav, sampleRate, 1)
            pcm.delete()
            return targetWav
        }
        return null
    }

    fun cancelRecording() {
        _isRecording.value = false
        _isPaused.value = false
        _currentAmplitude.value = 0f
        recordingJob?.cancel()
        try {
            audioRecord?.stop()
        } catch (_: Exception) {}
        cleanup()
        currentPcmFile?.delete()
    }

    private fun cleanup() {
        try {
            noiseSuppressor?.release()
            echoCanceler?.release()
            gainControl?.release()
            audioRecord?.release()
        } catch (e: Exception) {
            Log.e(tag, "Cleanup error", e)
        }
        noiseSuppressor = null
        echoCanceler = null
        gainControl = null
        audioRecord = null
    }

    private fun convertPcmToWav(pcmFile: File, wavFile: File, sampleRate: Int, channels: Int) {
        val pcmData = pcmFile.readBytes()
        val totalAudioLen = pcmData.size
        val totalDataLen = totalAudioLen + 36
        val byteRate = sampleRate * channels * 2

        wavFile.parentFile?.mkdirs()
        FileOutputStream(wavFile).use { out ->
            out.write("RIFF".toByteArray())
            out.write(intToBytes(totalDataLen))
            out.write("WAVE".toByteArray())
            out.write("fmt ".toByteArray())
            out.write(intToBytes(16))
            out.write(shortToBytes(1)) // PCM format
            out.write(shortToBytes(channels.toShort()))
            out.write(intToBytes(sampleRate))
            out.write(intToBytes(byteRate))
            out.write(shortToBytes((channels * 2).toShort()))
            out.write(shortToBytes(16))
            out.write("data".toByteArray())
            out.write(intToBytes(totalAudioLen))
            out.write(pcmData)
        }
    }

    private fun intToBytes(v: Int): ByteArray = byteArrayOf(
        (v and 0xFF).toByte(),
        ((v shr 8) and 0xFF).toByte(),
        ((v shr 16) and 0xFF).toByte(),
        ((v shr 24) and 0xFF).toByte()
    )

    private fun shortToBytes(v: Short): ByteArray = byteArrayOf(
        (v.toInt() and 0xFF).toByte(),
        ((v.toInt() shr 8) and 0xFF).toByte()
    )
}
