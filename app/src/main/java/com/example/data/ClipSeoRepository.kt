package com.example.data

import kotlinx.coroutines.delay
import java.util.Locale
import java.util.UUID

/**
 * Single AI repository abstraction for ClipSpark.
 * Currently backed by [SampleClipSeoRepository] because Firebase AI Logic was declined.
 * When Firebase is enabled, swap this binding with a Firebase.ai implementation.
 */
interface ClipSeoRepository {
    val isSampleMode: Boolean
    suspend fun generateClipPack(request: ClipRequest): ClipSeoPack
}

class SampleClipSeoRepository : ClipSeoRepository {
    override val isSampleMode: Boolean = true

    override suspend fun generateClipPack(request: ClipRequest): ClipSeoPack {
        delay(350L)

        val cleanTopic = request.topic.trim().ifBlank { "Creator Highlight Clip" }
        val baseKeyword = extractKeyword(cleanTopic)
        val hashtagSlug = baseKeyword.lowercase(Locale.ROOT)
            .replace(Regex("[^\\p{L}\\p{M}\\p{N}]"), "")
            .ifBlank { "creator" }

        val titles = when (request.hookStyle) {
            HookStyle.CURIOSITY -> listOf(
                "Nobody Expected This in $cleanTopic...",
                "The 10 Seconds From $cleanTopic Everyone Missed",
                "Why $cleanTopic Took a Wild Turn",
                "Wait Until the End of $cleanTopic",
                "This Moment in $cleanTopic Changed Everything",
            )
            HookStyle.HYPE -> listOf(
                "UNREAL Moment From $cleanTopic!",
                "Peak Chaos in $cleanTopic (Watch Closely)",
                "The Craziest Clip From $cleanTopic",
                "Instant Replay: $cleanTopic Goes Off",
                "You Won't Believe What Happened in $cleanTopic",
            )
            HookStyle.EDUCATIONAL -> listOf(
                "The Smart Takeaway From $cleanTopic",
                "3 Lessons Hidden Inside $cleanTopic",
                "What $cleanTopic Gets Right (Breakdown)",
                "How This Works in $cleanTopic",
                "Save This Key Tip From $cleanTopic",
            )
            HookStyle.STORY -> listOf(
                "How $cleanTopic Escalated in 30 Seconds",
                "The Turning Point of $cleanTopic",
                "From Quiet Start to Big Payoff: $cleanTopic",
                "Behind the Best Scene in $cleanTopic",
                "When $cleanTopic Almost Went Wrong",
            )
        }

        val hooks = when (request.hookStyle) {
            HookStyle.CURIOSITY -> listOf(
                "\"Pause right here—most people completely missed what happens next.\"",
                "\"Watch the reaction in 3... 2... 1.\"",
                "\"This single choice flipped the entire outcome.\"",
            )
            HookStyle.HYPE -> listOf(
                "\"No way this actually happened on camera!\"",
                "\"Here is the exact second everything blew up.\"",
                "\"Turn your volume up for this clip.\"",
            )
            HookStyle.EDUCATIONAL -> listOf(
                "\"Steal this exact move from $cleanTopic.\"",
                "\"Notice how fast this shifts once you spot the pattern.\"",
                "\"Here is the quick takeaway in under 30 seconds.\"",
            )
            HookStyle.STORY -> listOf(
                "\"It started simple—until this moment hit.\"",
                "\"Nobody saw the twist coming halfway through.\"",
                "\"Look closely at how this scene sets up the ending.\"",
            )
        }

        val trimmedNotes = request.notes.trim()
        val snippetHint = if (trimmedNotes.length > 80) {
            "${trimmedNotes.take(77).trimEnd()}..."
        } else {
            trimmedNotes.ifBlank { "the peak reaction or punchline" }
        }

        val blueprints = listOf(
            ClipMomentBlueprint(
                label = "Clip 1 · Peak Reaction",
                windowCue = "Cut 2s before buildup -> 22–35s total",
                spokenHook = hooks.first(),
                editCue = "Start mid-motion near \"$snippetHint\". Add punch-in zoom on reaction + bold captions inside the 9:16 safe zone.",
            ),
            ClipMomentBlueprint(
                label = "Clip 2 · Twist / Payoff",
                windowCue = "Tease final 0.8s frame at 0:00 -> 30–48s total",
                spokenHook = hooks[1],
                editCue = "Flash-cut payoff teaser, quick audio riser, then deliver full context with zero dead air at the end for clean loops.",
            ),
        )

        val shortsTags = dedupeHashtags(listOf("#shorts", "#$hashtagSlug", "#youtubeclips", "#youtubeshorts", "#highlights"))
        val reelsTags = dedupeHashtags(listOf("#reels", "#instagramreels", "#$hashtagSlug", "#reelitfeelit", "#clips", "#explorepage"))
        val tiktokTags = dedupeHashtags(listOf("#tiktok", "#$hashtagSlug", "#storytime", "#fyp", "#clips"))

        val platformHashtags = when (request.platform) {
            TargetPlatform.SHORTS -> shortsTags
            TargetPlatform.REELS -> reelsTags
            TargetPlatform.TIKTOK -> tiktokTags
        }

        val tags = listOf(
            cleanTopic,
            "$baseKeyword clip",
            "$baseKeyword highlight",
            "${request.platform.label.lowercase(Locale.ROOT)} clip",
            "${request.hookStyle.label.lowercase(Locale.ROOT)} hook",
            "short form video seo",
        ).distinct()

        val creditLine = request.youtubeUrl.trim().takeIf { it.isNotEmpty() }?.let { "Source credit: $it\n\n" }.orEmpty()
        val description = buildString {
            appendLine("$cleanTopic — highlighted clip optimized for ${request.platform.fullName}.")
            appendLine()
            if (trimmedNotes.isNotBlank()) {
                appendLine("Focus moment: $trimmedNotes")
                appendLine()
            }
            if (creditLine.isNotEmpty()) append(creditLine)
            appendLine("Would you agree with how this played out? Drop your take below!")
            append(platformHashtags.joinToString(" "))
        }

        val crossPlatformVariants = listOf(
            PlatformPostVariant(
                platform = TargetPlatform.SHORTS,
                caption = "${titles.first()}\n${creditLine}Comment your take below!",
                hashtags = shortsTags,
                idealLength = "25–45s",
                uploadTip = "Pin the top curiosity question; upload clean 9:16 video with no TikTok/Reels watermark.",
            ),
            PlatformPostVariant(
                platform = TargetPlatform.REELS,
                caption = "Wait for the twist in $cleanTopic 👇 Save this & share with a friend who needs to see it.\n$creditLine".trimEnd(),
                hashtags = reelsTags,
                idealLength = "20–40s",
                uploadTip = "Pick a clean 4:5 cover frame so it looks sharp on your profile grid.",
            ),
            PlatformPostVariant(
                platform = TargetPlatform.TIKTOK,
                caption = "${hooks.first().removeSurrounding("\"")} ($cleanTopic)\n${creditLine}Watch till the end 👀",
                hashtags = tiktokTags,
                idealLength = "18–38s",
                uploadTip = "Repeat the search keyword in on-screen text during the first 3 seconds.",
            ),
        )

        val thumbnails = listOf(
            "WAIT FOR IT",
            "NO WAY...",
            baseKeyword.uppercase(Locale.ROOT).take(14).ifBlank { "BIG TWIST" },
            "REAL OR FAKE?",
        ).distinct()

        val sampleScore = SeoAnalyzer.analyze(
            title = titles.first(),
            description = description,
            hashtagsRaw = platformHashtags.joinToString(" "),
            platform = request.platform,
        ).score

        return ClipSeoPack(
            id = UUID.randomUUID().toString(),
            createdAtMillis = System.currentTimeMillis(),
            topic = cleanTopic,
            youtubeUrl = request.youtubeUrl.trim(),
            platform = request.platform,
            hookStyle = request.hookStyle,
            isSampleOutput = true,
            readinessScore = sampleScore,
            titles = titles,
            hookOpeners = hooks,
            clipBlueprints = blueprints,
            seoDescription = description,
            hashtags = platformHashtags,
            tags = tags,
            thumbnailTexts = thumbnails,
            crossPlatformVariants = crossPlatformVariants,
        )
    }

    private fun dedupeHashtags(raw: List<String>): List<String> =
        raw.map { it.trim().lowercase(Locale.ROOT) }
            .filter { it.length > 1 }
            .distinct()

    private fun extractKeyword(topic: String): String {
        val stopWords = setOf("the", "and", "for", "with", "that", "this", "from", "into", "your", "how", "what", "tried")
        val cleaned = topic.split(Regex("\\s+"))
            .map { it.trim().replace(Regex("[^\\p{L}\\p{M}\\p{N}]"), "") }
            .filter { it.isNotEmpty() }
        return cleaned.firstOrNull { it.length >= 4 && it.lowercase(Locale.ROOT) !in stopWords }
            ?: cleaned.firstOrNull()
            ?: "creator"
    }
}
