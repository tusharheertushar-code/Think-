package com.example.data

enum class ClipTab {
    CREATE,
    AUDIT,
    VAULT,
}

enum class TargetPlatform(
    val label: String,
    val fullName: String,
    val maxSeconds: Int,
    val hashtagSweetSpot: Int,
    val safeZoneTip: String,
) {
    SHORTS("Shorts", "YouTube Shorts", 60, 5, "Keep captions clear of right-side icons & bottom title bar."),
    REELS("Reels", "Instagram Reels", 90, 6, "Leave top 14% and bottom 20% clear; use a clean 4:5 cover frame."),
    TIKTOK("TikTok", "TikTok", 60, 5, "Put hook text in center-upper third; avoid right buttons & caption block."),
}

enum class HookStyle(val label: String) {
    CURIOSITY("Curiosity"),
    HYPE("High Energy"),
    EDUCATIONAL("Value / Tip"),
    STORY("Story Arc"),
}

data class ClipRequest(
    val topic: String,
    val youtubeUrl: String,
    val notes: String,
    val platform: TargetPlatform,
    val hookStyle: HookStyle,
)

data class ClipMomentBlueprint(
    val label: String,
    val windowCue: String,
    val spokenHook: String,
    val editCue: String,
)

data class PlatformPostVariant(
    val platform: TargetPlatform,
    val caption: String,
    val hashtags: List<String>,
    val idealLength: String,
    val uploadTip: String,
)

data class ClipSeoPack(
    val id: String,
    val createdAtMillis: Long,
    val topic: String,
    val youtubeUrl: String,
    val platform: TargetPlatform,
    val hookStyle: HookStyle,
    val isSampleOutput: Boolean,
    val readinessScore: Int,
    val titles: List<String>,
    val hookOpeners: List<String>,
    val clipBlueprints: List<ClipMomentBlueprint>,
    val seoDescription: String,
    val hashtags: List<String>,
    val tags: List<String>,
    val thumbnailTexts: List<String>,
    val crossPlatformVariants: List<PlatformPostVariant> = emptyList(),
) {
    fun formatFullShareText(): String = buildString {
        appendLine("ClipSpark SEO Pack — $topic (${platform.fullName} · ${hookStyle.label})")
        if (isSampleOutput) {
            appendLine("[Sample Template — Enable Firebase AI Logic for live Gemini generation]")
        }
        appendLine()
        appendLine("Top Titles:")
        titles.forEachIndexed { idx, t -> appendLine("${idx + 1}. $t") }
        appendLine()
        appendLine("3-Second Hooks:")
        hookOpeners.forEach { appendLine("- $it") }
        appendLine()
        appendLine("Description:")
        appendLine(seoDescription)
        appendLine()
        appendLine("Hashtags: ${hashtags.joinToString(" ")}")
        appendLine("Search Tags: ${tags.joinToString(", ")}")
        if (crossPlatformVariants.isNotEmpty()) {
            appendLine()
            appendLine("Cross-Platform Post Captions:")
            crossPlatformVariants.forEach { v ->
                appendLine("[${v.platform.fullName} · ${v.idealLength}]")
                appendLine(v.caption)
                appendLine(v.hashtags.joinToString(" "))
                appendLine()
            }
        }
    }
}

data class AuditCheck(
    val label: String,
    val passed: Boolean,
    val tip: String,
)

data class SeoAuditResult(
    val score: Int,
    val titleLength: Int,
    val hashtagCount: Int,
    val keywordMatch: Boolean,
    val checks: List<AuditCheck>,
)

data class RetentionStep(
    val id: String,
    val label: String,
    val detail: String,
)

object RetentionChecklistData {
    val STEPS = listOf(
        RetentionStep("hook_2s", "Visual + spoken hook in first 2s", "Start right at the peak line or tension—cut intros and hellos."),
        RetentionStep("captions", "High-contrast dynamic captions", "Bold 2–4 word bursts kept inside every platform's safe zone."),
        RetentionStep("vertical", "Tight 9:16 framing on speaker/action", "Keep faces and focal points centered with subtle punch-in zooms."),
        RetentionStep("pattern", "Pattern interrupt every 3–5 seconds", "Use jump cuts, sound hits, B-roll, or angle switches to reset attention."),
        RetentionStep("loop", "Seamless ending / open loop", "Cut dead air at the end so viewers rewatch or jump into comments."),
        RetentionStep("crosspost", "Native upload (no rival watermark)", "Export one clean 9:16 master file before posting to Shorts, Reels, and TikTok."),
        RetentionStep("pin_comment", "Pinned question comment ready", "Spark debate or curiosity immediately after publishing."),
    )
}
