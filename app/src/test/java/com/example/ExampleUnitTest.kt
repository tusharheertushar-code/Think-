package com.example

import com.example.data.ClipRequest
import com.example.data.HookStyle
import com.example.data.PinLockHasher
import com.example.data.SampleClipSeoRepository
import com.example.data.SeoAnalyzer
import com.example.data.TargetPlatform
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertTrue(2 + 2 == 4)
    }

    @Test
    fun seoAnalyzer_scoresOptimizedDraftHigh() {
        val result = SeoAnalyzer.analyze(
            title = "Nobody Expected This Street Food Twist in 30 Seconds!",
            description = "Street food twist highlight! Would you try this dish? Credit: @creator #shorts #streetfood #viral",
            hashtagsRaw = "#shorts #streetfood #viral #youtubeclips",
            platform = TargetPlatform.SHORTS,
        )
        assertTrue("Expected optimized title & desc to score >= 80, got ${result.score}", result.score >= 80)
        assertTrue(result.keywordMatch)
    }

    @Test
    fun seoAnalyzer_normalizesDuplicateAndMalformedHashtags() {
        val normalized = SeoAnalyzer.normalizeHashtags("##Shorts, #shorts! #Clips,,  #FYP  #clips.")
        assertEquals(listOf("#shorts", "#clips", "#fyp"), normalized)

        val result = SeoAnalyzer.analyze(
            title = "Why Most Creators Miss This 3-Second Hook Trick",
            description = "Creators can save this quick hook trick for Reels. #reels",
            hashtagsRaw = "##Reels, #reels! #Reels #hooks #clips",
            platform = TargetPlatform.REELS,
        )
        assertEquals(3, result.hashtagCount)
    }

    @Test
    fun seoAnalyzer_matchesUnicodeKeywordsInDescription() {
        val result = SeoAnalyzer.analyze(
            title = "दिल्ली स्ट्रीट फूड का ये कमाल ट्विस्ट!",
            description = "दिल्ली स्ट्रीट फूड की सबसे शानदार क्लिप देखें और शेयर करें। #shorts #food #hindi",
            hashtagsRaw = "#shorts #food #hindi",
            platform = TargetPlatform.SHORTS,
        )
        assertTrue("Expected Unicode keyword match to pass", result.keywordMatch)
    }

    @Test
    fun seoAnalyzer_recognizesSaveAndShareAsCta() {
        val result = SeoAnalyzer.analyze(
            title = "Nobody Expected This 15 Second Editing Twist",
            description = "Editing twist tutorial. Save this tip and share with a friend.",
            hashtagsRaw = "#tiktok #editing #clips #fyp",
            platform = TargetPlatform.TIKTOK,
        )
        val ctaCheck = result.checks.first { it.label.startsWith("Engagement prompt") }
        assertTrue("Expected save/share CTA to pass", ctaCheck.passed)
    }

    @Test
    fun sampleRepository_generatesCrossPlatformVariantsWithoutDuplicates() = runBlocking {
        val repo = SampleClipSeoRepository()
        val pack = repo.generateClipPack(
            ClipRequest(
                topic = "shorts",
                youtubeUrl = "",
                notes = "Wild reaction at 0:42",
                platform = TargetPlatform.SHORTS,
                hookStyle = HookStyle.CURIOSITY,
            ),
        )
        assertEquals(
            setOf(TargetPlatform.SHORTS, TargetPlatform.REELS, TargetPlatform.TIKTOK),
            pack.crossPlatformVariants.map { it.platform }.toSet(),
        )
        assertEquals(pack.hashtags.distinct().size, pack.hashtags.size)
        assertEquals(pack.tags.distinct().size, pack.tags.size)
        assertEquals(pack.thumbnailTexts.distinct().size, pack.thumbnailTexts.size)
        pack.crossPlatformVariants.forEach { variant ->
            assertEquals(
                "Duplicate hashtag found in ${variant.platform}",
                variant.hashtags.distinct().size,
                variant.hashtags.size,
            )
            assertTrue(
                "Trailing newline in ${variant.platform} caption",
                !variant.caption.endsWith("\n"),
            )
        }
    }

    @Test
    fun pinLockHasher_validatesAndVerifiesSaltedPin() {
        assertFalse(PinLockHasher.isValidPin("123"))
        assertFalse(PinLockHasher.isValidPin("123456789"))
        assertFalse(PinLockHasher.isValidPin("12ab"))
        assertTrue(PinLockHasher.isValidPin("4829"))
        assertTrue(PinLockHasher.isValidPin("12345678"))

        val salt = PinLockHasher.generateSaltHex()
        val hash = PinLockHasher.hashPin("4829", salt)
        assertTrue(PinLockHasher.verifyPin("4829", salt, hash))
        assertFalse(PinLockHasher.verifyPin("4828", salt, hash))
        assertFalse(PinLockHasher.verifyPin("4829", "deadbeef", hash))
    }
}
