package com.example.data

import java.util.Locale

/**
 * Deterministic, offline SEO readiness analyzer for clip titles, descriptions, and hashtags.
 * Supports Unicode/multilingual creator titles and cleans duplicate/malformed hashtags.
 */
object SeoAnalyzer {
    private val POWER_WORDS = setOf(
        "secret", "nobody", "wild", "unreal", "wait", "twist", "mistake", "crazy", "craziest",
        "hidden", "stopped", "truth", "never", "worst", "best", "smart", "missed", "changed",
        "shocking", "instant", "why", "how", "vs", "revealed", "finally", "insane", "real",
    )

    private val STOP_WORDS = setOf(
        "the", "a", "an", "and", "or", "for", "to", "in", "on", "of", "at", "by", "is", "it",
        "my", "this", "that", "with", "from", "into", "you", "your", "we", "our",
    )

    fun normalizeHashtags(hashtagsRaw: String): List<String> = hashtagsRaw
        .split(Regex("[\\s,]+"))
        .map { raw ->
            val stripped = raw.trim()
                .trimStart('#')
                .replace(Regex("[^\\p{L}\\p{M}\\p{N}_]"), "")
                .lowercase(Locale.ROOT)
            if (stripped.isNotEmpty()) "#$stripped" else ""
        }
        .filter { it.isNotEmpty() }
        .distinct()

    fun analyze(
        title: String,
        description: String,
        hashtagsRaw: String,
        platform: TargetPlatform,
    ): SeoAuditResult {
        val cleanTitle = title.trim()
        val cleanDesc = description.trim()
        val hashtags = normalizeHashtags(hashtagsRaw)

        val titleLenOk = cleanTitle.length in 32..68
        val lowerTitleWords = cleanTitle.lowercase(Locale.ROOT)
            .split(Regex("[^\\p{L}\\p{M}\\p{N}]+"))
            .filter { it.isNotBlank() }
        val hasPowerWord = lowerTitleWords.any { it in POWER_WORDS } ||
            cleanTitle.contains("?") || cleanTitle.contains("!") || cleanTitle.any { it.isDigit() }
        val hashtagsOk = hashtags.size in 3..platform.hashtagSweetSpot
        val first125 = cleanDesc.take(125).lowercase(Locale.ROOT)
        val primaryKeywords = lowerTitleWords.filter { it.length >= 3 && it !in STOP_WORDS }
        val keywordMatch = primaryKeywords.isNotEmpty() && primaryKeywords.any { it in first125 }
        val descHasCta = cleanDesc.contains("?") ||
            cleanDesc.lowercase(Locale.ROOT).contains("comment") ||
            cleanDesc.lowercase(Locale.ROOT).contains("follow") ||
            cleanDesc.lowercase(Locale.ROOT).contains("subscribe") ||
            cleanDesc.lowercase(Locale.ROOT).contains("save") ||
            cleanDesc.lowercase(Locale.ROOT).contains("share") ||
            cleanDesc.lowercase(Locale.ROOT).contains("credit")
        val letters = cleanTitle.count { it.isLetter() }
        val noClickbaitCaps = letters < 8 ||
            cleanTitle.count { it.isUpperCase() }.toFloat() / letters.coerceAtLeast(1) < 0.72f

        val checks = listOf(
            AuditCheck(
                label = "Title length (${cleanTitle.length} chars)",
                passed = titleLenOk,
                tip = "Aim for 32–68 characters so titles stay readable on mobile feeds.",
            ),
            AuditCheck(
                label = "Curiosity, number, or power word",
                passed = hasPowerWord,
                tip = "Add a hook word (Wait, Why, Mistake, Secret) or specific number.",
            ),
            AuditCheck(
                label = "Keyword in first 125 chars of description",
                passed = keywordMatch,
                tip = "Repeat a core topic word early in your description for search indexing.",
            ),
            AuditCheck(
                label = "Hashtag count (${hashtags.size} unique tags)",
                passed = hashtagsOk,
                tip = "Use 3–${platform.hashtagSweetSpot} focused hashtags for ${platform.fullName}.",
            ),
            AuditCheck(
                label = "Engagement prompt or source credit",
                passed = descHasCta,
                tip = "Ask a question for comments, invite saves/shares, and credit the creator.",
            ),
            AuditCheck(
                label = "Clean casing (readable, not all-caps)",
                passed = noClickbaitCaps,
                tip = "Save ALL CAPS for 1–2 emphasis words so the title looks trustworthy.",
            ),
        )

        val passedCount = checks.count { it.passed }
        val score = ((passedCount.toFloat() / checks.size.toFloat()) * 100f).toInt().coerceIn(0, 100)

        return SeoAuditResult(
            score = score,
            titleLength = cleanTitle.length,
            hashtagCount = hashtags.size,
            keywordMatch = keywordMatch,
            checks = checks,
        )
    }
}
