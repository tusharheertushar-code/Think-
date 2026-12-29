package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LanguageMode
import com.example.data.VedaCategory
import com.example.data.VedaLesson
import com.example.ui.components.BilingualParagraphs
import com.example.ui.components.BilingualTitle
import com.example.ui.components.HeroEditorialBanner
import com.example.ui.components.SourceCitationChip
import com.example.ui.theme.HindiBodyMedium
import com.example.ui.theme.HindiBodySmall
import com.example.ui.theme.HindiTitleLarge
import com.example.ui.theme.HindiTitleMedium

@Composable
fun VedasScreen(
    languageMode: LanguageMode,
    searchQuery: String,
    selectedCategory: VedaCategory,
    lessons: List<VedaLesson>,
    studiedIds: Set<String>,
    bookmarkedIds: Set<String>,
    selectedLesson: VedaLesson?,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (VedaCategory) -> Unit,
    onOpenLesson: (VedaLesson) -> Unit,
    onCloseLesson: () -> Unit,
    onToggleStudied: (String) -> Unit,
    onToggleBookmarked: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "vedas_hero") {
            HeroEditorialBanner(
                imageRes = R.drawable.img_vedas_hero,
                contentDescription = stringResource(R.string.cd_vedas_hero),
                eyebrow = "Four Vedas · ${studiedIds.size}/4 studied",
                titleEn = stringResource(R.string.vedas_heading_en),
                titleHi = stringResource(R.string.vedas_heading_hi),
                languageMode = languageMode,
            )
        }

        item(key = "vedas_intro") {
            BilingualParagraphs(
                english = stringResource(R.string.vedas_intro_en),
                hindi = stringResource(R.string.vedas_intro_hi),
                languageMode = languageMode,
                englishStyle = MaterialTheme.typography.bodyMedium,
                hindiStyle = HindiBodySmall,
                englishColor = MaterialTheme.colorScheme.onSurfaceVariant,
                hindiColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item(key = "vedas_search") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                singleLine = true,
                placeholder = {
                    Text(text = stringResource(R.string.vedas_search_hint))
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier.testTag("vedas_clear_search"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = stringResource(R.string.vedas_clear_search),
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vedas_search_input"),
            )
        }

        item(key = "vedas_filters") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                VedaCategory.entries.forEach { category ->
                    val label = when (languageMode) {
                        LanguageMode.BOTH -> "${category.labelEn} / ${category.labelHi}"
                        LanguageMode.ENGLISH -> category.labelEn
                        LanguageMode.HINDI -> category.labelHi
                    }
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { onSelectCategory(category) },
                        label = { Text(text = label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        modifier = Modifier.testTag("veda_filter_${category.name.lowercase()}"),
                    )
                }
            }
        }

        if (lessons.isEmpty()) {
            item(key = "vedas_empty") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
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
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            text = stringResource(R.string.vedas_no_results_en),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = stringResource(R.string.vedas_no_results_hi),
                            style = HindiBodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        if (searchQuery.isNotBlank() || selectedCategory != VedaCategory.ALL) {
                            TextButton(
                                onClick = {
                                    onSearchChange("")
                                    onSelectCategory(VedaCategory.ALL)
                                },
                            ) {
                                Text(text = "Show all / सभी दिखाएँ")
                            }
                        }
                    }
                }
            }
        } else {
            items(
                items = lessons,
                key = { it.id },
            ) { lesson ->
                VedaLessonCard(
                    lesson = lesson,
                    languageMode = languageMode,
                    isStudied = lesson.id in studiedIds,
                    isBookmarked = lesson.id in bookmarkedIds,
                    onClick = { onOpenLesson(lesson) },
                    onToggleBookmark = { onToggleBookmarked(lesson.id) },
                    onToggleStudied = { onToggleStudied(lesson.id) },
                )
            }
        }

        item(key = "vedas_bottom_spacer") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (selectedLesson != null) {
        VedaReaderSheet(
            lesson = selectedLesson,
            languageMode = languageMode,
            isStudied = selectedLesson.id in studiedIds,
            isBookmarked = selectedLesson.id in bookmarkedIds,
            onDismiss = onCloseLesson,
            onToggleStudied = { onToggleStudied(selectedLesson.id) },
            onToggleBookmark = { onToggleBookmarked(selectedLesson.id) },
        )
    }
}

@Composable
private fun VedaLessonCard(
    lesson: VedaLesson,
    languageMode: LanguageMode,
    isStudied: Boolean,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleStudied: () -> Unit,
) {
    val borderColor by animateColorAsState(
        targetValue = if (isStudied) {
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        label = "veda_card_border",
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("veda_card_${lesson.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
        border = BorderStroke(1.dp, borderColor),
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = lesson.chapterCountNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    BilingualTitle(
                        titleEn = lesson.titleEn,
                        titleHi = lesson.titleHi,
                        languageMode = languageMode,
                        englishStyle = MaterialTheme.typography.headlineSmall,
                        hindiStyle = HindiTitleMedium,
                    )
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("veda_bookmark_${lesson.id}"),
                ) {
                    Icon(
                        imageVector = if (isBookmarked) {
                            Icons.Rounded.Bookmark
                        } else {
                            Icons.Outlined.BookmarkBorder
                        },
                        contentDescription = stringResource(
                            if (isBookmarked) R.string.cd_bookmarked else R.string.cd_bookmark,
                        ),
                        tint = if (isBookmarked) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }

            BilingualParagraphs(
                english = lesson.english,
                hindi = lesson.hindi,
                languageMode = languageMode,
            )

            SourceCitationChip(source = lesson.source)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onToggleStudied,
                    modifier = Modifier.testTag("veda_studied_${lesson.id}"),
                ) {
                    Icon(
                        imageVector = if (isStudied) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Outlined.CheckCircle
                        },
                        contentDescription = null,
                        tint = if (isStudied) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            if (isStudied) R.string.vedas_marked_read else R.string.vedas_mark_read,
                        ),
                        color = if (isStudied) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }

                TextButton(onClick = onClick) {
                    Text(text = stringResource(R.string.vedas_open_reader))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VedaReaderSheet(
    lesson: VedaLesson,
    languageMode: LanguageMode,
    isStudied: Boolean,
    isBookmarked: Boolean,
    onDismiss: () -> Unit,
    onToggleStudied: () -> Unit,
    onToggleBookmark: () -> Unit,
) {
    BackHandler(onBack = onDismiss)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                BilingualTitle(
                    titleEn = lesson.titleEn,
                    titleHi = lesson.titleHi,
                    languageMode = languageMode,
                    englishStyle = MaterialTheme.typography.headlineMedium,
                    hindiStyle = HindiTitleLarge,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(
                            if (isBookmarked) R.string.cd_bookmarked else R.string.cd_bookmark,
                        ),
                        tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Study focus · ${lesson.chapterCountNote}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    if (languageMode == LanguageMode.BOTH || languageMode == LanguageMode.ENGLISH) {
                        Text(
                            text = lesson.keyFocusEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    if (languageMode == LanguageMode.BOTH || languageMode == LanguageMode.HINDI) {
                        Text(
                            text = lesson.keyFocusHi,
                            style = HindiBodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }

            BilingualParagraphs(
                english = lesson.english,
                hindi = lesson.hindi,
                languageMode = languageMode,
                englishStyle = MaterialTheme.typography.bodyLarge,
                hindiStyle = HindiBodyMedium,
            )

            SourceCitationChip(source = lesson.source)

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
                    Text(text = stringResource(R.string.cd_close))
                }
                Button(
                    onClick = onToggleStudied,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isStudied) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                    ),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(
                                if (isStudied) R.string.vedas_marked_read else R.string.vedas_mark_read,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
