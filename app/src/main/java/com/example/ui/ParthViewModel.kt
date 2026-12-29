package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AudioPlaybackState
import com.example.data.AudioPlayerController
import com.example.data.LanguageMode
import com.example.data.MediaItem
import com.example.data.ParthContent
import com.example.data.ParthRepository
import com.example.data.ParthTab
import com.example.data.PracticeItem
import com.example.data.VedaCategory
import com.example.data.VedaLesson
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

data class ParthUiState(
    val currentTab: ParthTab = ParthTab.PRACTICE,
    val languageMode: LanguageMode = LanguageMode.BOTH,
    val completedPracticeMask: Int = 0,
    val activeTimerPractice: PracticeItem? = null,
    val vedaSearchQuery: String = "",
    val selectedVedaCategory: VedaCategory = VedaCategory.ALL,
    val studiedVedaIds: Set<String> = emptySet(),
    val bookmarkedVedaIds: Set<String> = emptySet(),
    val selectedVedaLesson: VedaLesson? = null,
    val mediaItems: List<MediaItem> = emptyList(),
    val isImportingMedia: Boolean = false,
    val audioState: AudioPlaybackState = AudioPlaybackState(),
    val activeVideoItem: MediaItem? = null,
    val pendingRemoveItem: MediaItem? = null,
) {
    val completedPracticeCount: Int
        get() = ParthContent.DAILY_PRACTICES.count { (completedPracticeMask and (1 shl it.index)) != 0 }

    val filteredVedaLessons: List<VedaLesson>
        get() {
            val normalized = vedaSearchQuery.trim().lowercase(Locale.ROOT)
            return ParthContent.VEDA_LESSONS.filter { lesson ->
                val matchesCategory = selectedVedaCategory == VedaCategory.ALL ||
                    lesson.category == selectedVedaCategory
                if (!matchesCategory) return@filter false
                if (normalized.isEmpty()) return@filter true
                val haystack = "${lesson.titleEn} ${lesson.titleHi} ${lesson.english} " +
                    "${lesson.hindi} ${lesson.source} ${lesson.keyFocusEn} ${lesson.keyFocusHi}"
                haystack.lowercase(Locale.ROOT).contains(normalized)
            }
        }

    fun isPracticeDone(index: Int): Boolean = (completedPracticeMask and (1 shl index)) != 0
}

class ParthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ParthRepository(application)

    private val _uiState = MutableStateFlow(
        ParthUiState(
            languageMode = repository.loadLanguageMode(),
            completedPracticeMask = repository.loadCompletedPracticeMask(),
            studiedVedaIds = repository.loadStudiedVedaIds(),
            bookmarkedVedaIds = repository.loadBookmarkedVedaIds(),
        )
    )
    val uiState: StateFlow<ParthUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val audioController = AudioPlayerController(
        scope = viewModelScope,
        onPlaybackError = {
            emitMessage(application.getString(R.string.media_status_playback_error))
        },
    )

    init {
        viewModelScope.launch {
            audioController.playbackState.collect { audio ->
                _uiState.update { it.copy(audioState = audio) }
            }
        }
        viewModelScope.launch {
            val savedMedia = repository.loadMediaItems()
            _uiState.update { it.copy(mediaItems = savedMedia) }
        }
    }

    fun selectTab(tab: ParthTab) {
        if (tab != ParthTab.MEDIA) {
            audioController.release()
            _uiState.update { it.copy(currentTab = tab, activeVideoItem = null) }
        } else {
            _uiState.update { it.copy(currentTab = tab) }
        }
    }

    fun cycleLanguageMode() {
        val next = when (_uiState.value.languageMode) {
            LanguageMode.BOTH -> LanguageMode.ENGLISH
            LanguageMode.ENGLISH -> LanguageMode.HINDI
            LanguageMode.HINDI -> LanguageMode.BOTH
        }
        repository.saveLanguageMode(next)
        _uiState.update { it.copy(languageMode = next) }
    }

    fun togglePractice(index: Int, done: Boolean) {
        val mask = repository.setPracticeCompleted(index, done)
        _uiState.update { it.copy(completedPracticeMask = mask) }
    }

    fun resetTodayPractice() {
        val mask = repository.resetTodayPractice()
        _uiState.update { it.copy(completedPracticeMask = mask) }
    }

    fun openPracticeTimer(item: PracticeItem) {
        _uiState.update { it.copy(activeTimerPractice = item) }
    }

    fun closePracticeTimer() {
        _uiState.update { it.copy(activeTimerPractice = null) }
    }

    fun completePracticeFromTimer(item: PracticeItem) {
        val mask = repository.setPracticeCompleted(item.index, true)
        _uiState.update { it.copy(completedPracticeMask = mask, activeTimerPractice = null) }
    }

    fun updateVedaSearch(query: String) {
        _uiState.update { it.copy(vedaSearchQuery = query) }
    }

    fun selectVedaCategory(category: VedaCategory) {
        _uiState.update { it.copy(selectedVedaCategory = category) }
    }

    fun openVedaLesson(lesson: VedaLesson) {
        _uiState.update { it.copy(selectedVedaLesson = lesson) }
    }

    fun closeVedaLesson() {
        _uiState.update { it.copy(selectedVedaLesson = null) }
    }

    fun toggleStudiedVeda(lessonId: String) {
        val updated = repository.toggleStudiedVeda(lessonId)
        _uiState.update { it.copy(studiedVedaIds = updated) }
    }

    fun toggleBookmarkedVeda(lessonId: String) {
        val updated = repository.toggleBookmarkedVeda(lessonId)
        _uiState.update { it.copy(bookmarkedVedaIds = updated) }
    }

    fun importMediaUri(uri: Uri) {
        val app = getApplication<Application>()
        val name = repository.resolveDisplayName(uri)
        val mimeType = repository.resolveMimeType(uri, name)
        if (mimeType == null || (!mimeType.startsWith("audio/") && !mimeType.startsWith("video/"))) {
            emitMessage(app.getString(R.string.media_status_invalid))
            return
        }
        _uiState.update { it.copy(isImportingMedia = true) }
        emitMessage(app.getString(R.string.media_status_copying))
        viewModelScope.launch {
            val result = repository.importMedia(uri, name, mimeType)
            result.onSuccess {
                val refreshed = repository.loadMediaItems()
                _uiState.update { it.copy(mediaItems = refreshed, isImportingMedia = false) }
                emitMessage(app.getString(R.string.media_status_saved))
            }.onFailure {
                _uiState.update { it.copy(isImportingMedia = false) }
                emitMessage(app.getString(R.string.media_status_copy_failed))
            }
        }
    }

    fun onMediaPickerUnavailable() {
        emitMessage(getApplication<Application>().getString(R.string.media_status_no_picker))
    }

    fun playMedia(item: MediaItem) {
        val file = repository.mediaFileFor(item.id)
        if (!file.exists()) {
            emitMessage(getApplication<Application>().getString(R.string.media_status_playback_error))
            return
        }
        if (item.isAudio) {
            _uiState.update { it.copy(activeVideoItem = null) }
            audioController.playOrToggle(item, file)
        } else {
            audioController.release()
            _uiState.update { it.copy(activeVideoItem = item) }
        }
    }

    fun mediaFileFor(item: MediaItem): File = repository.mediaFileFor(item.id)

    fun toggleAudioPlayPause() {
        audioController.togglePlayPause()
    }

    fun seekAudio(positionMs: Int) {
        audioController.seekTo(positionMs)
    }

    fun stopAudio() {
        audioController.release()
    }

    fun closeVideoPlayer() {
        _uiState.update { it.copy(activeVideoItem = null) }
    }

    fun requestRemoveMedia(item: MediaItem) {
        _uiState.update { it.copy(pendingRemoveItem = item) }
    }

    fun cancelRemoveMedia() {
        _uiState.update { it.copy(pendingRemoveItem = null) }
    }

    fun confirmRemoveMedia() {
        val target = _uiState.value.pendingRemoveItem ?: return
        if (_uiState.value.audioState.mediaId == target.id) {
            audioController.release()
        }
        if (_uiState.value.activeVideoItem?.id == target.id) {
            _uiState.update { it.copy(activeVideoItem = null) }
        }
        _uiState.update { it.copy(pendingRemoveItem = null) }
        viewModelScope.launch {
            val updated = repository.removeMedia(target)
            _uiState.update { it.copy(mediaItems = updated) }
            emitMessage(getApplication<Application>().getString(R.string.media_status_removed))
        }
    }

    fun stopAllPlayback() {
        audioController.release()
        _uiState.update { it.copy(activeVideoItem = null) }
    }

    private fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }

    override fun onCleared() {
        audioController.release()
        super.onCleared()
    }
}
