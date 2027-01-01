package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.ClipRequest
import com.example.data.ClipSeoPack
import com.example.data.ClipSeoRepository
import com.example.data.ClipTab
import com.example.data.HookStyle
import com.example.data.PinLockHasher
import com.example.data.PinLockRepository
import com.example.data.SampleClipSeoRepository
import com.example.data.SeoAnalyzer
import com.example.data.SeoAuditResult
import com.example.data.TargetPlatform
import com.example.data.VaultRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface GenerationState {
    data object Idle : GenerationState
    data object Loading : GenerationState
    data class Ready(val pack: ClipSeoPack) : GenerationState
    data class Error(val message: String) : GenerationState
}

data class ClipSparkUiState(
    val currentTab: ClipTab = ClipTab.CREATE,
    val topic: String = "",
    val youtubeUrl: String = "",
    val notes: String = "",
    val platform: TargetPlatform = TargetPlatform.SHORTS,
    val hookStyle: HookStyle = HookStyle.CURIOSITY,
    val generationState: GenerationState = GenerationState.Idle,
    val isSampleMode: Boolean = true,
    val auditTitle: String = "",
    val auditDescription: String = "",
    val auditHashtags: String = "#shorts #youtubeclips #viralclips",
    val auditPlatform: TargetPlatform = TargetPlatform.SHORTS,
    val auditResult: SeoAuditResult = SeoAnalyzer.analyze("", "", "#shorts #youtubeclips #viralclips", TargetPlatform.SHORTS),
    val checkedSteps: Set<String> = emptySet(),
    val savedPacks: List<ClipSeoPack> = emptyList(),
    val vaultSearch: String = "",
    val pendingDeletePack: ClipSeoPack? = null,
    val isPinEnabled: Boolean = false,
    val isLocked: Boolean = false,
    val pinError: String? = null,
    val showLockDialog: Boolean = false,
) {
    val filteredSavedPacks: List<ClipSeoPack>
        get() {
            val q = vaultSearch.trim().lowercase()
            if (q.isEmpty()) return savedPacks
            return savedPacks.filter { pack ->
                pack.topic.lowercase().contains(q) ||
                    pack.platform.label.lowercase().contains(q) ||
                    pack.platform.fullName.lowercase().contains(q) ||
                    pack.titles.any { it.lowercase().contains(q) } ||
                    pack.hashtags.any { it.lowercase().contains(q) }
            }
        }

    fun isSaved(packId: String): Boolean = savedPacks.any { it.id == packId }
}

class ClipSparkViewModel(application: Application) : AndroidViewModel(application) {
    private val seoRepository: ClipSeoRepository = SampleClipSeoRepository()
    private val vaultRepository = VaultRepository(application)
    private val pinLockRepository = PinLockRepository(application)

    private val _uiState = MutableStateFlow(
        run {
            val pinSet = pinLockRepository.isPinSet()
            ClipSparkUiState(
                isSampleMode = seoRepository.isSampleMode,
                checkedSteps = vaultRepository.loadCheckedSteps(),
                savedPacks = vaultRepository.loadSavedPacks(),
                isPinEnabled = pinSet,
                isLocked = pinSet,
            )
        },
    )
    val uiState: StateFlow<ClipSparkUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun selectTab(tab: ClipTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun updateTopic(value: String) {
        _uiState.update { it.copy(topic = value) }
    }

    fun updateYoutubeUrl(value: String) {
        _uiState.update { it.copy(youtubeUrl = value) }
    }

    fun updateNotes(value: String) {
        _uiState.update { it.copy(notes = value) }
    }

    fun selectPlatform(platform: TargetPlatform) {
        _uiState.update { it.copy(platform = platform) }
    }

    fun selectHookStyle(style: HookStyle) {
        _uiState.update { it.copy(hookStyle = style) }
    }

    fun generatePack() {
        val current = _uiState.value
        if (current.topic.isBlank()) {
            emitMessage(getApplication<Application>().getString(R.string.msg_enter_topic))
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(generationState = GenerationState.Loading) }
            try {
                val pack = seoRepository.generateClipPack(
                    ClipRequest(
                        topic = current.topic,
                        youtubeUrl = current.youtubeUrl,
                        notes = current.notes,
                        platform = current.platform,
                        hookStyle = current.hookStyle,
                    ),
                )
                _uiState.update { it.copy(generationState = GenerationState.Ready(pack)) }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(generationState = GenerationState.Error(e.localizedMessage ?: "Failed to build pack."))
                }
            }
        }
    }

    fun savePackToVault(pack: ClipSeoPack) {
        val updated = vaultRepository.savePack(pack)
        _uiState.update { it.copy(savedPacks = updated) }
        emitMessage(getApplication<Application>().getString(R.string.msg_saved))
    }

    fun openPackFromVault(pack: ClipSeoPack) {
        _uiState.update {
            it.copy(
                currentTab = ClipTab.CREATE,
                topic = pack.topic,
                youtubeUrl = pack.youtubeUrl,
                platform = pack.platform,
                hookStyle = pack.hookStyle,
                generationState = GenerationState.Ready(pack),
            )
        }
    }

    fun sendToAudit(title: String, description: String, hashtags: String, platform: TargetPlatform) {
        _uiState.update {
            it.copy(
                currentTab = ClipTab.AUDIT,
                auditTitle = title,
                auditDescription = description,
                auditHashtags = hashtags,
                auditPlatform = platform,
                auditResult = SeoAnalyzer.analyze(title, description, hashtags, platform),
            )
        }
    }

    fun updateAuditTitle(value: String) {
        _uiState.update { state ->
            state.copy(
                auditTitle = value,
                auditResult = SeoAnalyzer.analyze(value, state.auditDescription, state.auditHashtags, state.auditPlatform),
            )
        }
    }

    fun updateAuditDescription(value: String) {
        _uiState.update { state ->
            state.copy(
                auditDescription = value,
                auditResult = SeoAnalyzer.analyze(state.auditTitle, value, state.auditHashtags, state.auditPlatform),
            )
        }
    }

    fun updateAuditHashtags(value: String) {
        _uiState.update { state ->
            state.copy(
                auditHashtags = value,
                auditResult = SeoAnalyzer.analyze(state.auditTitle, state.auditDescription, value, state.auditPlatform),
            )
        }
    }

    fun updateAuditPlatform(platform: TargetPlatform) {
        _uiState.update { state ->
            state.copy(
                auditPlatform = platform,
                auditResult = SeoAnalyzer.analyze(state.auditTitle, state.auditDescription, state.auditHashtags, platform),
            )
        }
    }

    fun toggleChecklistStep(stepId: String) {
        val updated = vaultRepository.toggleChecklistStep(stepId)
        _uiState.update { it.copy(checkedSteps = updated) }
    }

    fun resetChecklist() {
        val updated = vaultRepository.resetChecklist()
        _uiState.update { it.copy(checkedSteps = updated) }
    }

    fun updateVaultSearch(query: String) {
        _uiState.update { it.copy(vaultSearch = query) }
    }

    fun requestDeletePack(pack: ClipSeoPack) {
        _uiState.update { it.copy(pendingDeletePack = pack) }
    }

    fun cancelDeletePack() {
        _uiState.update { it.copy(pendingDeletePack = null) }
    }

    fun confirmDeletePack() {
        val target = _uiState.value.pendingDeletePack ?: return
        val updated = vaultRepository.deletePack(target.id)
        _uiState.update { it.copy(savedPacks = updated, pendingDeletePack = null) }
        emitMessage(getApplication<Application>().getString(R.string.msg_deleted))
    }

    fun notifyCopied() {
        emitMessage(getApplication<Application>().getString(R.string.msg_copied))
    }

    fun notifyNoBrowser() {
        emitMessage(getApplication<Application>().getString(R.string.msg_no_browser))
    }

    fun notifyMessage(text: String) {
        emitMessage(text)
    }

    fun openLockDialog() {
        _uiState.update { it.copy(showLockDialog = true, pinError = null) }
    }

    fun closeLockDialog() {
        _uiState.update { it.copy(showLockDialog = false, pinError = null) }
    }

    fun clearPinError() {
        _uiState.update { it.copy(pinError = null) }
    }

    fun lockNow() {
        if (!_uiState.value.isPinEnabled) return
        _uiState.update { it.copy(isLocked = true, showLockDialog = false, pinError = null) }
    }

    fun unlockWithPin(pin: String) {
        if (pinLockRepository.verifyPin(pin)) {
            _uiState.update { it.copy(isLocked = false, pinError = null) }
        } else {
            _uiState.update { it.copy(pinError = getApplication<Application>().getString(R.string.pin_err_wrong)) }
        }
    }

    fun saveOrUpdatePin(currentPin: String, newPin: String, confirmPin: String) {
        val app = getApplication<Application>()
        if (_uiState.value.isPinEnabled && !pinLockRepository.verifyPin(currentPin)) {
            _uiState.update { it.copy(pinError = app.getString(R.string.pin_err_wrong)) }
            return
        }
        if (!PinLockHasher.isValidPin(newPin)) {
            _uiState.update { it.copy(pinError = app.getString(R.string.pin_err_format)) }
            return
        }
        if (newPin != confirmPin) {
            _uiState.update { it.copy(pinError = app.getString(R.string.pin_err_mismatch)) }
            return
        }
        pinLockRepository.savePin(newPin)
        _uiState.update {
            it.copy(
                isPinEnabled = true,
                isLocked = false,
                showLockDialog = false,
                pinError = null,
            )
        }
        emitMessage(app.getString(R.string.pin_msg_saved))
    }

    fun removePin(currentPin: String) {
        val app = getApplication<Application>()
        if (!pinLockRepository.verifyPin(currentPin)) {
            _uiState.update { it.copy(pinError = app.getString(R.string.pin_err_wrong)) }
            return
        }
        pinLockRepository.clearPin()
        _uiState.update {
            it.copy(
                isPinEnabled = false,
                isLocked = false,
                showLockDialog = false,
                pinError = null,
            )
        }
        emitMessage(app.getString(R.string.pin_msg_removed))
    }

    private fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }
}
