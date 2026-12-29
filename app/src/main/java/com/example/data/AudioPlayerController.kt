package com.example.data

import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

class AudioPlayerController(
    private val scope: CoroutineScope,
    private val onPlaybackError: () -> Unit,
) {
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _playbackState = MutableStateFlow(AudioPlaybackState())
    val playbackState: StateFlow<AudioPlaybackState> = _playbackState.asStateFlow()

    fun playOrToggle(item: MediaItem, file: File) {
        val current = _playbackState.value
        if (current.mediaId == item.id && current.isPrepared) {
            togglePlayPause()
            return
        }
        release()
        if (!file.exists()) {
            onPlaybackError()
            return
        }
        val player = MediaPlayer()
        mediaPlayer = player
        _playbackState.value = AudioPlaybackState(
            mediaId = item.id,
            mediaName = item.name,
            isPrepared = false,
            isPlaying = false,
        )
        runCatching {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            player.setDataSource(file.absolutePath)
            player.setOnPreparedListener { prepared ->
                prepared.start()
                _playbackState.value = AudioPlaybackState(
                    mediaId = item.id,
                    mediaName = item.name,
                    isPrepared = true,
                    isPlaying = true,
                    positionMs = 0,
                    durationMs = prepared.duration.coerceAtLeast(0),
                )
                startProgressPolling()
            }
            player.setOnCompletionListener {
                stopProgressPolling()
                _playbackState.value = _playbackState.value.copy(
                    isPlaying = false,
                    positionMs = _playbackState.value.durationMs,
                )
            }
            player.setOnErrorListener { _, _, _ ->
                release()
                onPlaybackError()
                true
            }
            player.prepareAsync()
        }.onFailure {
            release()
            onPlaybackError()
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer ?: return
        val current = _playbackState.value
        if (!current.isPrepared) return
        if (player.isPlaying) {
            player.pause()
            stopProgressPolling()
            _playbackState.value = current.copy(isPlaying = false)
        } else {
            if (current.durationMs > 0 && current.positionMs >= current.durationMs - 200) {
                player.seekTo(0)
            }
            player.start()
            _playbackState.value = current.copy(isPlaying = true)
            startProgressPolling()
        }
    }

    fun seekTo(positionMs: Int) {
        val player = mediaPlayer ?: return
        val current = _playbackState.value
        if (!current.isPrepared) return
        val clamped = positionMs.coerceIn(0, current.durationMs.coerceAtLeast(0))
        player.seekTo(clamped)
        _playbackState.value = current.copy(positionMs = clamped)
    }

    private fun startProgressPolling() {
        stopProgressPolling()
        progressJob = scope.launch {
            while (isActive) {
                val player = mediaPlayer ?: break
                if (player.isPlaying) {
                    _playbackState.value = _playbackState.value.copy(
                        positionMs = player.currentPosition.coerceAtLeast(0),
                        durationMs = player.duration.coerceAtLeast(0),
                    )
                }
                delay(250L)
            }
        }
    }

    private fun stopProgressPolling() {
        progressJob?.cancel()
        progressJob = null
    }

    fun release() {
        stopProgressPolling()
        runCatching {
            mediaPlayer?.apply {
                if (isPlaying) stop()
                release()
            }
        }
        mediaPlayer = null
        _playbackState.value = AudioPlaybackState()
    }
}
