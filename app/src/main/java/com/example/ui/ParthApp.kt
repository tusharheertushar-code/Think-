package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.LanguageMode
import com.example.data.ParthTab
import com.example.ui.screens.MediaScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.VedasScreen
import com.example.ui.theme.HindiBodySmall

private data class NavTabMeta(
    val tab: ParthTab,
    val labelEnRes: Int,
    val labelHiRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val ParthNavTabs = listOf(
    NavTabMeta(
        tab = ParthTab.PRACTICE,
        labelEnRes = R.string.tab_practice_en,
        labelHiRes = R.string.tab_practice_hi,
        selectedIcon = Icons.Filled.SelfImprovement,
        unselectedIcon = Icons.Outlined.SelfImprovement,
        testTag = "nav_tab_practice",
    ),
    NavTabMeta(
        tab = ParthTab.VEDAS,
        labelEnRes = R.string.tab_vedas_en,
        labelHiRes = R.string.tab_vedas_hi,
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_tab_vedas",
    ),
    NavTabMeta(
        tab = ParthTab.MEDIA,
        labelEnRes = R.string.tab_media_en,
        labelHiRes = R.string.tab_media_hi,
        selectedIcon = Icons.Filled.LibraryMusic,
        unselectedIcon = Icons.Outlined.LibraryMusic,
        testTag = "nav_tab_media",
    ),
)

@Composable
fun ParthApp(viewModel: ParthViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Back gesture from secondary tabs returns to Practice tab
    BackHandler(enabled = state.currentTab != ParthTab.PRACTICE && state.activeTimerPractice == null && state.selectedVedaLesson == null && state.activeVideoItem == null) {
        viewModel.selectTab(ParthTab.PRACTICE)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.statusBars,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                ParthHeader(
                    languageMode = state.languageMode,
                    onCycleLanguage = viewModel::cycleLanguageMode,
                )
            },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        ParthNavTabs.forEach { meta ->
                            val selected = state.currentTab == meta.tab
                            val label = when (state.languageMode) {
                                LanguageMode.BOTH -> "${stringResource(meta.labelEnRes)} · ${stringResource(meta.labelHiRes)}"
                                LanguageMode.ENGLISH -> stringResource(meta.labelEnRes)
                                LanguageMode.HINDI -> stringResource(meta.labelHiRes)
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(meta.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) meta.selectedIcon else meta.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(meta.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .then(
                        if (isExpanded) Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        else Modifier,
                    ),
            ) {
                if (isExpanded) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        ParthNavTabs.forEach { meta ->
                            val selected = state.currentTab == meta.tab
                            val label = stringResource(meta.labelEnRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(meta.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) meta.selectedIcon else meta.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(text = label, maxLines = 1) },
                                modifier = Modifier.testTag(meta.testTag),
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Crossfade(
                        targetState = state.currentTab,
                        animationSpec = tween(durationMillis = 220),
                        label = "tab_crossfade",
                    ) { tab ->
                        when (tab) {
                            ParthTab.PRACTICE -> PracticeScreen(
                                languageMode = state.languageMode,
                                completedCount = state.completedPracticeCount,
                                isPracticeDone = state::isPracticeDone,
                                activeTimerPractice = state.activeTimerPractice,
                                onTogglePractice = viewModel::togglePractice,
                                onResetToday = viewModel::resetTodayPractice,
                                onOpenTimer = viewModel::openPracticeTimer,
                                onCloseTimer = viewModel::closePracticeTimer,
                                onCompleteFromTimer = viewModel::completePracticeFromTimer,
                            )

                            ParthTab.VEDAS -> VedasScreen(
                                languageMode = state.languageMode,
                                searchQuery = state.vedaSearchQuery,
                                selectedCategory = state.selectedVedaCategory,
                                lessons = state.filteredVedaLessons,
                                studiedIds = state.studiedVedaIds,
                                bookmarkedIds = state.bookmarkedVedaIds,
                                selectedLesson = state.selectedVedaLesson,
                                onSearchChange = viewModel::updateVedaSearch,
                                onSelectCategory = viewModel::selectVedaCategory,
                                onOpenLesson = viewModel::openVedaLesson,
                                onCloseLesson = viewModel::closeVedaLesson,
                                onToggleStudied = viewModel::toggleStudiedVeda,
                                onToggleBookmarked = viewModel::toggleBookmarkedVeda,
                            )

                            ParthTab.MEDIA -> MediaScreen(
                                languageMode = state.languageMode,
                                mediaItems = state.mediaItems,
                                isImporting = state.isImportingMedia,
                                audioState = state.audioState,
                                activeVideoItem = state.activeVideoItem,
                                pendingRemoveItem = state.pendingRemoveItem,
                                mediaFileProvider = viewModel::mediaFileFor,
                                onImportUri = viewModel::importMediaUri,
                                onPickerUnavailable = viewModel::onMediaPickerUnavailable,
                                onPlayMedia = viewModel::playMedia,
                                onToggleAudioPlayPause = viewModel::toggleAudioPlayPause,
                                onSeekAudio = viewModel::seekAudio,
                                onStopAudio = viewModel::stopAudio,
                                onCloseVideo = viewModel::closeVideoPlayer,
                                onRequestRemove = viewModel::requestRemoveMedia,
                                onCancelRemove = viewModel::cancelRemoveMedia,
                                onConfirmRemove = viewModel::confirmRemoveMedia,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParthHeader(
    languageMode: LanguageMode,
    onCycleLanguage: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_title_bilingual),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val subtitle = when (languageMode) {
                    LanguageMode.HINDI -> stringResource(R.string.app_subtitle_hi)
                    else -> stringResource(R.string.app_subtitle_en)
                }
                Text(
                    text = subtitle,
                    style = if (languageMode == LanguageMode.HINDI) HindiBodySmall else MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            val modeLabel = when (languageMode) {
                LanguageMode.BOTH -> stringResource(R.string.lang_mode_both)
                LanguageMode.ENGLISH -> stringResource(R.string.lang_mode_en)
                LanguageMode.HINDI -> stringResource(R.string.lang_mode_hi)
            }

            Surface(
                onClick = onCycleLanguage,
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.testTag("language_mode_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Translate,
                        contentDescription = stringResource(R.string.cd_toggle_language),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = modeLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
