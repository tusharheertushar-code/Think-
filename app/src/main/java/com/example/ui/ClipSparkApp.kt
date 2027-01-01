package com.example.ui

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ClipSeoPack
import com.example.data.ClipTab
import com.example.data.HookStyle
import com.example.data.RetentionChecklistData
import com.example.data.SeoAuditResult
import com.example.data.TargetPlatform
import com.example.ui.theme.ScoreAmber
import com.example.ui.theme.ScoreGreen
import com.example.ui.theme.ScoreRed
import com.example.ui.theme.SparkGold

@Composable
fun ClipSparkApp(viewModel: ClipSparkViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    if (state.isLocked) {
        PinLockScreen(
            errorMessage = state.pinError,
            onClearError = viewModel::clearPinError,
            onUnlock = viewModel::unlockWithPin,
        )
        return
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    BackHandler(enabled = state.currentTab != ClipTab.CREATE) {
        viewModel.selectTab(ClipTab.CREATE)
    }

    val copyText: (String) -> Unit = { text ->
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("ClipSpark", text))
            viewModel.notifyCopied()
        } else {
            viewModel.notifyMessage("Clipboard unavailable on this device.")
        }
    }

    val shareText: (String) -> Unit = { text ->
        if (text.isNotBlank()) {
            try {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                context.startActivity(Intent.createChooser(intent, "Share Clip SEO Pack"))
            } catch (_: ActivityNotFoundException) {
                viewModel.notifyMessage("No app available to share.")
            } catch (_: Exception) {
                viewModel.notifyMessage("Unable to open share sheet.")
            }
        }
    }

    val openUrl: (String) -> Unit = { url ->
        val trimmed = url.trim()
        if (trimmed.isNotEmpty() && !trimmed.any { it.isWhitespace() }) {
            try {
                val hasScheme = trimmed.contains("://")
                val safeUrl = if (hasScheme) trimmed else "https://$trimmed"
                val uri = Uri.parse(safeUrl)
                val scheme = uri.scheme?.lowercase()
                if (scheme == "http" || scheme == "https") {
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                } else {
                    viewModel.notifyNoBrowser()
                }
            } catch (_: Exception) {
                viewModel.notifyNoBrowser()
            }
        } else if (trimmed.isNotEmpty()) {
            viewModel.notifyNoBrowser()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.statusBars,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp),
                                )
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.headlineMedium,
                                )
                            }
                            Text(
                                text = stringResource(R.string.app_tagline),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (state.isSampleMode) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    border = BorderStroke(1.dp, SparkGold.copy(alpha = 0.5f)),
                                ) {
                                    Text(
                                        text = "SAMPLE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SparkGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            IconButton(
                                onClick = viewModel::openLockDialog,
                                modifier = Modifier.testTag("pin_lock_button"),
                            ) {
                                Icon(
                                    imageVector = if (state.isPinEnabled) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                                    contentDescription = stringResource(R.string.pin_cd_settings),
                                    tint = if (state.isPinEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        ClipTab.entries.forEach { tab ->
                            val selected = state.currentTab == tab
                            val label = stringResource(tabLabelRes(tab))
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(text = label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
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
                    .then(if (isExpanded) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier),
            ) {
                if (isExpanded) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        ClipTab.entries.forEach { tab ->
                            val selected = state.currentTab == tab
                            val label = stringResource(tabLabelRes(tab))
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { Icon(imageVector = tabIcon(tab, selected), contentDescription = label) },
                                label = { Text(text = label) },
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                    Crossfade(targetState = state.currentTab, label = "clip_tab") { tab ->
                        when (tab) {
                            ClipTab.CREATE -> CreateClipScreen(
                                state = state,
                                onTopicChange = viewModel::updateTopic,
                                onUrlChange = viewModel::updateYoutubeUrl,
                                onNotesChange = viewModel::updateNotes,
                                onPlatformSelect = viewModel::selectPlatform,
                                onStyleSelect = viewModel::selectHookStyle,
                                onGenerate = viewModel::generatePack,
                                onSave = viewModel::savePackToVault,
                                onCopy = copyText,
                                onShare = shareText,
                                onOpenUrl = openUrl,
                                onSendToAudit = { pack ->
                                    viewModel.sendToAudit(
                                        title = pack.titles.firstOrNull().orEmpty(),
                                        description = pack.seoDescription,
                                        hashtags = pack.hashtags.joinToString(" "),
                                        platform = pack.platform,
                                    )
                                },
                            )
                            ClipTab.AUDIT -> AuditScreen(
                                state = state,
                                onTitleChange = viewModel::updateAuditTitle,
                                onDescriptionChange = viewModel::updateAuditDescription,
                                onHashtagsChange = viewModel::updateAuditHashtags,
                                onPlatformSelect = viewModel::updateAuditPlatform,
                                onToggleStep = viewModel::toggleChecklistStep,
                                onResetChecklist = viewModel::resetChecklist,
                            )
                            ClipTab.VAULT -> VaultScreen(
                                state = state,
                                onSearchChange = viewModel::updateVaultSearch,
                                onOpenPack = viewModel::openPackFromVault,
                                onSharePack = { shareText(it.formatFullShareText()) },
                                onRequestDelete = viewModel::requestDeletePack,
                            )
                        }
                    }
                }
            }
        }
    }

    val pendingDelete = state.pendingDeletePack
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = viewModel::cancelDeletePack,
            title = { Text(text = stringResource(R.string.vault_delete_title)) },
            text = { Text(text = "${pendingDelete.topic}\n\n${stringResource(R.string.vault_delete_body)}") },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmDeletePack,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(text = stringResource(R.string.cta_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelDeletePack) {
                    Text(text = stringResource(R.string.cta_cancel))
                }
            },
        )
    }

    if (state.showLockDialog) {
        PinLockSettingsDialog(
            isPinEnabled = state.isPinEnabled,
            errorMessage = state.pinError,
            onClearError = viewModel::clearPinError,
            onDismiss = viewModel::closeLockDialog,
            onLockNow = viewModel::lockNow,
            onSavePin = viewModel::saveOrUpdatePin,
            onRemovePin = viewModel::removePin,
        )
    }
}

@Composable
private fun CreateClipScreen(
    state: ClipSparkUiState,
    onTopicChange: (String) -> Unit,
    onUrlChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onPlatformSelect: (TargetPlatform) -> Unit,
    onStyleSelect: (HookStyle) -> Unit,
    onGenerate: () -> Unit,
    onSave: (ClipSeoPack) -> Unit,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onSendToAudit: (ClipSeoPack) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (state.isSampleMode) {
            item(key = "sample_notice") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    border = BorderStroke(1.dp, SparkGold.copy(alpha = 0.45f)),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = SparkGold,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.firebase_ai_notice_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = SparkGold,
                            )
                            Text(
                                text = stringResource(R.string.firebase_ai_notice_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        item(key = "create_form") {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = MaterialTheme.shapes.large,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.generate_heading),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = stringResource(R.string.generate_subheading),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    OutlinedTextField(
                        value = state.topic,
                        onValueChange = onTopicChange,
                        label = { Text(stringResource(R.string.label_video_title)) },
                        placeholder = { Text(stringResource(R.string.hint_video_title)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_video_topic"),
                    )
                    OutlinedTextField(
                        value = state.youtubeUrl,
                        onValueChange = onUrlChange,
                        label = { Text(stringResource(R.string.label_youtube_url)) },
                        placeholder = { Text(stringResource(R.string.hint_youtube_url)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.notes,
                        onValueChange = onNotesChange,
                        label = { Text(stringResource(R.string.label_creator_notes)) },
                        placeholder = { Text(stringResource(R.string.hint_creator_notes)) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text(text = stringResource(R.string.label_platform), style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TargetPlatform.entries.forEach { plat ->
                            FilterChip(
                                selected = state.platform == plat,
                                onClick = { onPlatformSelect(plat) },
                                label = { Text(plat.fullName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                            )
                        }
                    }

                    Text(text = stringResource(R.string.label_style), style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        HookStyle.entries.forEach { style ->
                            FilterChip(
                                selected = state.hookStyle == style,
                                onClick = { onStyleSelect(style) },
                                label = { Text(style.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                ),
                            )
                        }
                    }

                    Button(
                        onClick = onGenerate,
                        enabled = state.generationState !is GenerationState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("generate_pack_button"),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        if (state.generationState is GenerationState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Icon(imageVector = Icons.Outlined.AutoAwesome, contentDescription = null)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.cta_generate))
                    }

                    Text(
                        text = stringResource(R.string.msg_permission_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        when (val gen = state.generationState) {
            is GenerationState.Error -> {
                item(key = "gen_error") {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.2f))) {
                        Text(text = gen.message, modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            is GenerationState.Ready -> {
                item(key = "pack_result_${gen.pack.id}") {
                    ClipPackOutputSection(
                        pack = gen.pack,
                        isSaved = state.isSaved(gen.pack.id),
                        onSave = { onSave(gen.pack) },
                        onCopy = onCopy,
                        onShare = { onShare(gen.pack.formatFullShareText()) },
                        onOpenUrl = onOpenUrl,
                        onSendToAudit = { onSendToAudit(gen.pack) },
                    )
                }
            }
            else -> Unit
        }

        item(key = "create_spacer") { Spacer(modifier = Modifier.height(14.dp)) }
    }
}

@Composable
private fun ClipPackOutputSection(
    pack: ClipSeoPack,
    isSaved: Boolean,
    onSave: () -> Unit,
    onCopy: (String) -> Unit,
    onShare: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onSendToAudit: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Readiness score + quick actions
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = MaterialTheme.shapes.large,
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    ScoreGauge(score = pack.readinessScore)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (pack.isSampleOutput) "Sample SEO Pack" else "Generated SEO Pack",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "${pack.platform.fullName} · ${pack.hookStyle.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            text = "SEO Readiness Estimate (not a guarantee of virality)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onSave,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_vault_button"),
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Outlined.BookmarkAdded else Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(if (isSaved) R.string.cta_saved_vault else R.string.cta_save_vault),
                            maxLines = 1,
                        )
                    }
                    OutlinedButton(
                        onClick = onShare,
                        modifier = Modifier.height(48.dp),
                    ) {
                        Icon(imageVector = Icons.Outlined.Share, contentDescription = stringResource(R.string.cta_share), modifier = Modifier.size(18.dp))
                    }
                    OutlinedButton(
                        onClick = { onCopy(pack.formatFullShareText()) },
                        modifier = Modifier.height(48.dp),
                    ) {
                        Icon(imageVector = Icons.Outlined.ContentCopy, contentDescription = stringResource(R.string.cta_copy_all), modifier = Modifier.size(18.dp))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onSendToAudit) {
                        Text(text = "Open in SEO Audit")
                    }
                    if (pack.youtubeUrl.isNotBlank()) {
                        TextButton(onClick = { onOpenUrl(pack.youtubeUrl) }) {
                            Icon(imageVector = Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = stringResource(R.string.cta_open_video))
                        }
                    }
                }
            }
        }

        // High-CTR Titles
        SectionListCard(
            title = "High-CTR Titles",
            items = pack.titles,
            onCopyItem = onCopy,
            onCopyAll = { onCopy(pack.titles.joinToString("\n")) },
        )

        // 3-Second Hooks
        SectionListCard(
            title = "3-Second Hook Openers",
            items = pack.hookOpeners,
            onCopyItem = onCopy,
            onCopyAll = { onCopy(pack.hookOpeners.joinToString("\n")) },
        )

        // Clip Moment Blueprints
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = MaterialTheme.shapes.large,
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Clip Editing Blueprints", style = MaterialTheme.typography.titleMedium)
                pack.clipBlueprints.forEach { bp ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = bp.label, style = MaterialTheme.typography.titleSmall, color = SparkGold)
                            Text(text = bp.windowCue, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            Text(text = "Hook: ${bp.spokenHook}", style = MaterialTheme.typography.bodySmall)
                            Text(text = bp.editCue, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // SEO Description, Hashtags, Tags & Thumbnails
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = MaterialTheme.shapes.large,
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "SEO Description", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { onCopy(pack.seoDescription) }) {
                        Text(text = stringResource(R.string.cta_copy))
                    }
                }
                Text(text = pack.seoDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "Hashtags", style = MaterialTheme.typography.titleSmall)
                    TextButton(onClick = { onCopy(pack.hashtags.joinToString(" ")) }) {
                        Text(text = stringResource(R.string.cta_copy))
                    }
                }
                Text(text = pack.hashtags.joinToString("  "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                if (pack.tags.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(text = "Search Tags", style = MaterialTheme.typography.titleSmall)
                        TextButton(onClick = { onCopy(pack.tags.joinToString(", ")) }) {
                            Text(text = stringResource(R.string.cta_copy))
                        }
                    }
                    Text(
                        text = pack.tags.joinToString(", "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "Thumbnail Overlay Text", style = MaterialTheme.typography.titleSmall)
                    TextButton(onClick = { onCopy(pack.thumbnailTexts.joinToString(" | ")) }) {
                        Text(text = stringResource(R.string.cta_copy))
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    pack.thumbnailTexts.forEach { badge ->
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }

        // Cross-Platform Ready Posts (YouTube Shorts, Instagram Reels, TikTok)
        if (pack.crossPlatformVariants.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = MaterialTheme.shapes.large,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "Cross-Platform Ready Posts", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Tailored captions, hashtag counts, and safe-zone tips for Shorts, Reels & TikTok.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    pack.crossPlatformVariants.forEach { variant ->
                        val fullPost = "${variant.caption}\n\n${variant.hashtags.joinToString(" ")}"
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = variant.platform.fullName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = SparkGold,
                                        )
                                        Text(
                                            text = variant.idealLength,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                    }
                                    TextButton(
                                        onClick = { onCopy(fullPost) },
                                        modifier = Modifier.testTag("copy_variant_${variant.platform.name.lowercase()}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = stringResource(R.string.cta_copy))
                                    }
                                }
                                Text(
                                    text = variant.caption,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Text(
                                    text = variant.hashtags.joinToString(" "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                                Text(
                                    text = "${variant.uploadTip} ${variant.platform.safeZoneTip}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionListCard(
    title: String,
    items: List<String>,
    onCopyItem: (String) -> Unit,
    onCopyAll: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onCopyAll) { Text(text = "Copy all") }
            }
            items.forEach { line ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { onCopyItem(line) }) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "Copy $line",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditScreen(
    state: ClipSparkUiState,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onHashtagsChange: (String) -> Unit,
    onPlatformSelect: (TargetPlatform) -> Unit,
    onToggleStep: (String) -> Unit,
    onResetChecklist: () -> Unit,
) {
    val result: SeoAuditResult = state.auditResult

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "audit_header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = stringResource(R.string.audit_heading), style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = stringResource(R.string.audit_subheading),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "audit_score_card") {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = MaterialTheme.shapes.large,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    ScoreGauge(score = result.score)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = when {
                                result.score >= 83 -> "Strong SEO Setup"
                                result.score >= 50 -> "Needs Hook Polish"
                                else -> "Start Optimizing"
                            },
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "${result.titleLength} title chars · ${result.hashtagCount} hashtags",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            TargetPlatform.entries.forEach { plat ->
                                FilterChip(
                                    selected = state.auditPlatform == plat,
                                    onClick = { onPlatformSelect(plat) },
                                    label = { Text(plat.fullName) },
                                )
                            }
                        }
                        Text(
                            text = state.auditPlatform.safeZoneTip,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
        }

        item(key = "audit_inputs") {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = MaterialTheme.shapes.large,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = state.auditTitle,
                        onValueChange = onTitleChange,
                        label = { Text(stringResource(R.string.label_draft_title)) },
                        placeholder = { Text(stringResource(R.string.hint_draft_title)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("audit_title_input"),
                    )
                    OutlinedTextField(
                        value = state.auditDescription,
                        onValueChange = onDescriptionChange,
                        label = { Text(stringResource(R.string.label_draft_desc)) },
                        placeholder = { Text(stringResource(R.string.hint_draft_desc)) },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.auditHashtags,
                        onValueChange = onHashtagsChange,
                        label = { Text(stringResource(R.string.label_draft_hashtags)) },
                        placeholder = { Text(stringResource(R.string.hint_draft_hashtags)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        item(key = "audit_diagnostics") {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = MaterialTheme.shapes.large,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "Live Diagnostics", style = MaterialTheme.typography.titleMedium)
                    result.checks.forEach { check ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = if (check.passed) Icons.Rounded.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (check.passed) ScoreGreen else ScoreAmber,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(text = check.label, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = check.tip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "retention_checklist") {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = MaterialTheme.shapes.large,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.label_upload_checklist),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                        )
                        if (state.checkedSteps.isNotEmpty()) {
                            TextButton(onClick = onResetChecklist) { Text("Reset") }
                        }
                    }
                    RetentionChecklistData.STEPS.forEach { step ->
                        val checked = step.id in state.checkedSteps
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleStep(step.id) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = if (checked) ScoreGreen else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(22.dp),
                            )
                            Column {
                                Text(text = step.label, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = step.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "audit_spacer") { Spacer(modifier = Modifier.height(14.dp)) }
    }
}

@Composable
private fun VaultScreen(
    state: ClipSparkUiState,
    onSearchChange: (String) -> Unit,
    onOpenPack: (ClipSeoPack) -> Unit,
    onSharePack: (ClipSeoPack) -> Unit,
    onRequestDelete: (ClipSeoPack) -> Unit,
) {
    val packs = state.filteredSavedPacks

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "vault_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = stringResource(R.string.vault_heading), style = MaterialTheme.typography.headlineMedium)
                OutlinedTextField(
                    value = state.vaultSearch,
                    onValueChange = onSearchChange,
                    placeholder = { Text(stringResource(R.string.vault_search_hint)) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.vaultSearch.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        if (packs.isEmpty()) {
            item(key = "vault_empty") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    shape = MaterialTheme.shapes.large,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Bookmarks,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(38.dp),
                        )
                        Text(text = stringResource(R.string.vault_empty_title), style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = stringResource(R.string.vault_empty_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(packs, key = { it.id }) { pack ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPack(pack) },
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = pack.topic, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = "${pack.platform.fullName} · ${pack.hookStyle.label} · Score ${pack.readinessScore}/100",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                            Row {
                                IconButton(onClick = { onSharePack(pack) }) {
                                    Icon(Icons.Outlined.Share, contentDescription = "Share ${pack.topic}")
                                }
                                IconButton(onClick = { onRequestDelete(pack) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete ${pack.topic}")
                                }
                            }
                        }
                        if (pack.titles.isNotEmpty()) {
                            Text(
                                text = pack.titles.first(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreGauge(score: Int) {
    val color = when {
        score >= 80 -> ScoreGreen
        score >= 50 -> ScoreAmber
        else -> ScoreRed
    }
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    Box(modifier = Modifier.size(68.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 7.dp.toPx()
            val diameter = size.minDimension - stroke
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            drawArc(
                color = track,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * (score.coerceIn(0, 100) / 100f),
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        Text(text = "$score", style = MaterialTheme.typography.titleLarge, color = color)
    }
}

private fun tabLabelRes(tab: ClipTab): Int = when (tab) {
    ClipTab.CREATE -> R.string.tab_generate
    ClipTab.AUDIT -> R.string.tab_audit
    ClipTab.VAULT -> R.string.tab_vault
}

private fun tabIcon(tab: ClipTab, selected: Boolean) = when (tab) {
    ClipTab.CREATE -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
    ClipTab.AUDIT -> if (selected) Icons.Filled.FactCheck else Icons.Outlined.FactCheck
    ClipTab.VAULT -> if (selected) Icons.Filled.Bookmarks else Icons.Outlined.Bookmarks
}
