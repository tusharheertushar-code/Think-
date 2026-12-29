package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LanguageMode
import com.example.data.ParthContent
import com.example.data.PracticeItem
import com.example.ui.components.BilingualParagraphs
import com.example.ui.components.BilingualTitle
import com.example.ui.components.HeroEditorialBanner
import com.example.ui.components.SourceCitationChip
import com.example.ui.theme.HindiBodySmall
import com.example.ui.theme.HindiTitleMedium
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun PracticeScreen(
    languageMode: LanguageMode,
    completedCount: Int,
    isPracticeDone: (Int) -> Boolean,
    activeTimerPractice: PracticeItem?,
    onTogglePractice: (Int, Boolean) -> Unit,
    onResetToday: () -> Unit,
    onOpenTimer: (PracticeItem) -> Unit,
    onCloseTimer: () -> Unit,
    onCompleteFromTimer: (PracticeItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalCount = ParthContent.DAILY_PRACTICES.size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "practice_hero") {
            HeroEditorialBanner(
                imageRes = R.drawable.img_practice_hero,
                contentDescription = stringResource(R.string.cd_practice_hero),
                eyebrow = stringResource(R.string.offline_badge),
                titleEn = stringResource(R.string.practice_heading_en),
                titleHi = stringResource(R.string.practice_heading_hi),
                languageMode = languageMode,
            )
        }

        item(key = "practice_intro") {
            BilingualParagraphs(
                english = stringResource(R.string.practice_intro_en),
                hindi = stringResource(R.string.practice_intro_hi),
                languageMode = languageMode,
                englishStyle = MaterialTheme.typography.bodyMedium,
                hindiStyle = HindiBodySmall,
                englishColor = MaterialTheme.colorScheme.onSurfaceVariant,
                hindiColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item(key = "practice_progress") {
            DailyProgressCard(
                completed = completedCount,
                total = totalCount,
                languageMode = languageMode,
                onResetToday = onResetToday,
            )
        }

        items(
            items = ParthContent.DAILY_PRACTICES,
            key = { it.index },
        ) { item ->
            PracticeCard(
                item = item,
                isDone = isPracticeDone(item.index),
                languageMode = languageMode,
                onToggle = { checked -> onTogglePractice(item.index, checked) },
                onStartTimer = { onOpenTimer(item) },
            )
        }

        item(key = "practice_safety") {
            SafetyCard(languageMode = languageMode)
        }

        item(key = "practice_bottom_spacer") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (activeTimerPractice != null) {
        PracticeTimerSheet(
            practice = activeTimerPractice,
            languageMode = languageMode,
            onDismiss = onCloseTimer,
            onMarkComplete = { onCompleteFromTimer(activeTimerPractice) },
        )
    }
}

@Composable
private fun DailyProgressCard(
    completed: Int,
    total: Int,
    languageMode: LanguageMode,
    onResetToday: () -> Unit,
) {
    val targetProgress = if (total == 0) 0f else completed.toFloat() / total.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(stiffness = 280f),
        label = "practice_progress_bar",
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        color = if (completed == total) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        shape = CircleShape,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (completed == total) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Outlined.SelfImprovement
                                },
                                contentDescription = null,
                                tint = if (completed == total) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (languageMode == LanguageMode.BOTH || languageMode == LanguageMode.ENGLISH) {
                            Text(
                                text = "Today's progress: $completed of $total",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        if (languageMode == LanguageMode.BOTH || languageMode == LanguageMode.HINDI) {
                            Text(
                                text = "आज की प्रगति: $total में से $completed",
                                style = HindiBodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
                if (completed > 0) {
                    TextButton(
                        onClick = onResetToday,
                        modifier = Modifier.testTag("practice_reset_button"),
                    ) {
                        Text(text = stringResource(R.string.practice_reset_today))
                    }
                }
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (completed == total) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.primary
                },
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            )
        }
    }
}

@Composable
private fun PracticeCard(
    item: PracticeItem,
    isDone: Boolean,
    languageMode: LanguageMode,
    onToggle: (Boolean) -> Unit,
    onStartTimer: () -> Unit,
) {
    val cardContainer by animateColorAsState(
        targetValue = if (isDone) {
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        label = "practice_card_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isDone) {
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        label = "practice_card_border",
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("practice_card_${item.index}"),
        colors = CardDefaults.cardColors(containerColor = cardContainer),
        border = BorderStroke(1.dp, borderColor),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(
                        role = Role.Checkbox,
                        onClick = { onToggle(!isDone) },
                    )
                    .padding(vertical = 4.dp)
                    .testTag("practice_toggle_${item.index}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isDone) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Outlined.CheckCircle
                        },
                        contentDescription = if (isDone) {
                            "Completed ${item.titleEn}"
                        } else {
                            "Mark ${item.titleEn} complete"
                        },
                        tint = if (isDone) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                        modifier = Modifier.size(28.dp),
                    )
                }

                BilingualTitle(
                    titleEn = item.titleEn,
                    titleHi = item.titleHi,
                    languageMode = languageMode,
                    englishStyle = MaterialTheme.typography.titleLarge,
                    hindiStyle = HindiTitleMedium,
                    modifier = Modifier.weight(1f),
                )

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = "${item.durationMinutes} min",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            BilingualParagraphs(
                english = item.english,
                hindi = item.hindi,
                languageMode = languageMode,
            )

            SourceCitationChip(source = item.source)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                FilledTonalButton(
                    onClick = onStartTimer,
                    modifier = Modifier.testTag("practice_timer_button_${item.index}"),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Timer,
                        contentDescription = stringResource(R.string.cd_timer),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.practice_timer_start))
                }
            }
        }
    }
}

@Composable
private fun SafetyCard(languageMode: LanguageMode) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.52f),
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.HealthAndSafety,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp),
                )
                BilingualTitle(
                    titleEn = stringResource(R.string.practice_safety_heading_en),
                    titleHi = stringResource(R.string.practice_safety_heading_hi),
                    languageMode = languageMode,
                    englishStyle = MaterialTheme.typography.titleMedium,
                    hindiStyle = HindiTitleMedium,
                    secondaryColor = MaterialTheme.colorScheme.secondary,
                )
            }
            BilingualParagraphs(
                english = stringResource(R.string.practice_safety_en),
                hindi = stringResource(R.string.practice_safety_hi),
                languageMode = languageMode,
                englishStyle = MaterialTheme.typography.bodyMedium,
                hindiStyle = HindiBodySmall,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PracticeTimerSheet(
    practice: PracticeItem,
    languageMode: LanguageMode,
    onDismiss: () -> Unit,
    onMarkComplete: () -> Unit,
) {
    val totalSeconds = remember(practice.index) { practice.durationMinutes * 60 }
    var remainingSeconds by remember(practice.index) { mutableIntStateOf(totalSeconds) }
    var isRunning by remember(practice.index) { mutableStateOf(false) }

    BackHandler(onBack = onDismiss)

    LaunchedEffect(isRunning, remainingSeconds) {
        if (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)
            if (remainingSeconds == 0) {
                isRunning = false
            }
        }
    }

    val progress by animateFloatAsState(
        targetValue = if (totalSeconds == 0) 0f else (totalSeconds - remainingSeconds).toFloat() / totalSeconds,
        label = "timer_sweep",
    )
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val activeColor = if (remainingSeconds == 0) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.primary
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            BilingualTitle(
                titleEn = practice.titleEn,
                titleHi = practice.titleHi,
                languageMode = languageMode,
                englishStyle = MaterialTheme.typography.headlineSmall,
                hindiStyle = HindiTitleMedium,
            )

            Box(
                modifier = Modifier.size(210.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 12.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = activeColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatTimerSeconds(remainingSeconds),
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (remainingSeconds == 0) {
                            "Complete / पूर्ण"
                        } else if (isRunning) {
                            "Breathe naturally"
                        } else {
                            "${practice.durationMinutes} min gentle session"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        isRunning = false
                        remainingSeconds = totalSeconds
                    },
                    modifier = Modifier.testTag("timer_reset_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = stringResource(R.string.practice_timer_reset),
                    )
                }
                Button(
                    onClick = {
                        if (remainingSeconds == 0) {
                            remainingSeconds = totalSeconds
                        }
                        isRunning = !isRunning
                    },
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("timer_play_pause_button"),
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            if (isRunning) R.string.practice_timer_pause else R.string.practice_timer_resume,
                        ),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Text(text = stringResource(R.string.practice_timer_close))
                }
                Button(
                    onClick = onMarkComplete,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("timer_complete_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.practice_timer_done),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

private fun formatTimerSeconds(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}
