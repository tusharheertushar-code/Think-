package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.LanguageMode
import com.example.ui.theme.HindiBodyMedium
import com.example.ui.theme.HindiTitleLarge
import com.example.ui.theme.HindiTitleMedium

@Composable
fun HeroEditorialBanner(
    @DrawableRes imageRes: Int,
    contentDescription: String,
    eyebrow: String,
    titleEn: String,
    titleHi: String,
    languageMode: LanguageMode,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(imageRes)
    } else {
        null
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(MaterialTheme.shapes.large),
    ) {
        AsyncImage(
            model = imageRes,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x331B120B),
                            Color(0xCC1B120B),
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Surface(
                color = Color(0xCCFAF5EC),
                shape = RoundedCornerShape(50),
            ) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF7A2E14),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            when (languageMode) {
                LanguageMode.BOTH -> {
                    Text(
                        text = titleEn,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFFFFFBF5),
                    )
                    Text(
                        text = titleHi,
                        style = HindiTitleMedium,
                        color = Color(0xFFF3E2C7),
                    )
                }

                LanguageMode.ENGLISH -> {
                    Text(
                        text = titleEn,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFFFFFBF5),
                    )
                }

                LanguageMode.HINDI -> {
                    Text(
                        text = titleHi,
                        style = HindiTitleLarge,
                        color = Color(0xFFFFFBF5),
                    )
                }
            }
        }
    }
}

@Composable
fun BilingualParagraphs(
    english: String,
    hindi: String,
    languageMode: LanguageMode,
    modifier: Modifier = Modifier,
    englishStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    hindiStyle: TextStyle = HindiBodyMedium,
    englishColor: Color = MaterialTheme.colorScheme.onSurface,
    hindiColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (languageMode == LanguageMode.BOTH || languageMode == LanguageMode.ENGLISH) {
            Text(
                text = english,
                style = englishStyle,
                color = englishColor,
            )
        }
        if (languageMode == LanguageMode.BOTH) {
            HorizontalDivider(
                thickness = 0.75.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
        if (languageMode == LanguageMode.BOTH || languageMode == LanguageMode.HINDI) {
            Text(
                text = hindi,
                style = hindiStyle,
                color = if (languageMode == LanguageMode.HINDI) englishColor else hindiColor,
            )
        }
    }
}

@Composable
fun BilingualTitle(
    titleEn: String,
    titleHi: String,
    languageMode: LanguageMode,
    modifier: Modifier = Modifier,
    englishStyle: TextStyle = MaterialTheme.typography.titleLarge,
    hindiStyle: TextStyle = HindiTitleMedium,
    color: Color = MaterialTheme.colorScheme.onSurface,
    secondaryColor: Color = MaterialTheme.colorScheme.primary,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        if (languageMode == LanguageMode.BOTH || languageMode == LanguageMode.ENGLISH) {
            Text(
                text = titleEn,
                style = englishStyle,
                color = color,
            )
        }
        if (languageMode == LanguageMode.BOTH || languageMode == LanguageMode.HINDI) {
            Text(
                text = titleHi,
                style = hindiStyle,
                color = if (languageMode == LanguageMode.HINDI) color else secondaryColor,
            )
        }
    }
}

@Composable
fun SourceCitationChip(
    source: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(22.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.secondary),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = source,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
