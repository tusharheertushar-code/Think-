package com.example.data

enum class ParthTab {
    PRACTICE,
    VEDAS,
    MEDIA,
}

enum class LanguageMode {
    BOTH,
    ENGLISH,
    HINDI,
}

enum class VedaCategory(val labelEn: String, val labelHi: String) {
    ALL("All", "सभी"),
    HYMNS("Hymns", "सूक्त"),
    RITUAL("Ritual", "अनुष्ठान"),
    CHANT("Chant", "गायन"),
    HOUSEHOLD("Wellbeing", "गृहस्थ"),
}

data class PracticeItem(
    val index: Int,
    val titleEn: String,
    val titleHi: String,
    val english: String,
    val hindi: String,
    val source: String,
    val durationMinutes: Int,
)

data class VedaLesson(
    val id: String,
    val category: VedaCategory,
    val titleEn: String,
    val titleHi: String,
    val english: String,
    val hindi: String,
    val source: String,
    val chapterCountNote: String,
    val keyFocusEn: String,
    val keyFocusHi: String,
)

data class MediaItem(
    val id: String,
    val name: String,
    val mimeType: String,
    val sizeBytes: Long,
    val addedAtMillis: Long,
) {
    val isAudio: Boolean get() = mimeType.startsWith("audio/")
    val isVideo: Boolean get() = mimeType.startsWith("video/")
}

data class AudioPlaybackState(
    val mediaId: String? = null,
    val mediaName: String = "",
    val isPrepared: Boolean = false,
    val isPlaying: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
)

object ParthContent {
    val DAILY_PRACTICES: List<PracticeItem> = listOf(
        PracticeItem(
            index = 0,
            titleEn = "Steady, comfortable posture",
            titleHi = "स्थिर और सुखद आसन",
            english = "Sit in a position that feels stable and comfortable for three minutes. " +
                "Adjust or stop if you feel pain; do not force a posture.",
            hindi = "तीन मिनट ऐसी स्थिति में बैठें जो स्थिर और आरामदायक लगे। दर्द हो तो स्थिति बदलें " +
                "या रुकें; शरीर पर ज़ोर न डालें।",
            source = "Yoga Sutras 2.46; translation varies.",
            durationMinutes = 3,
        ),
        PracticeItem(
            index = 1,
            titleEn = "Gentle breath awareness",
            titleHi = "सहज श्वास पर ध्यान",
            english = "For two minutes, notice the natural breath without changing its pace. " +
                "This beginner exercise is not breath-holding or a medical treatment.",
            hindi = "दो मिनट तक श्वास को स्वाभाविक रहने दें और केवल उसका ध्यान करें। यह शुरुआती अभ्यास " +
                "है; इसमें श्वास रोकना या इसे चिकित्सा मानना शामिल नहीं है।",
            source = "Yoga Sutras 2.49–2.52 discuss pranayama; this is a gentle modern introduction.",
            durationMinutes = 2,
        ),
        PracticeItem(
            index = 2,
            titleEn = "Return attention",
            titleHi = "ध्यान को वापस लाना",
            english = "Choose a neutral point of attention. When the mind wanders, notice it without " +
                "judgment and gently return. Try for three minutes.",
            hindi = "ध्यान के लिए कोई सहज बिंदु चुनें। मन भटके तो बिना आलोचना के उसे पहचानें और " +
                "धीरे से ध्यान वापस लाएँ। तीन मिनट अभ्यास करें।",
            source = "Bhagavad Gita 6.26; interpretation varies by translation and tradition.",
            durationMinutes = 3,
        ),
    )

    val VEDA_LESSONS: List<VedaLesson> = listOf(
        VedaLesson(
            id = "rigveda",
            category = VedaCategory.HYMNS,
            titleEn = "Rigveda",
            titleHi = "ऋग्वेद",
            english = "A collection of hymns arranged in mandalas. Its passages have been interpreted " +
                "in ritual, philosophical, linguistic, and historical contexts. Read a hymn " +
                "with its speaker, setting, and translation in mind.",
            hindi = "मंडलों में व्यवस्थित सूक्तों का संग्रह। इसके पाठों को कर्मकांड, दर्शन, भाषा और " +
                "इतिहास के संदर्भ में समझा गया है। सूक्त पढ़ते समय वक्ता, प्रसंग और अनुवाद " +
                "पर ध्यान दें।",
            source = "Text: Rigveda Samhita. For a creation hymn, see 10.129; translations differ.",
            chapterCountNote = "10 Mandalas · Hymn study",
            keyFocusEn = "Speaker, setting, and translation context across hymns.",
            keyFocusHi = "सूक्तों के वक्ता, प्रसंग और अनुवाद के संदर्भ का अध्ययन।",
        ),
        VedaLesson(
            id = "yajurveda",
            category = VedaCategory.RITUAL,
            titleEn = "Yajurveda",
            titleHi = "यजुर्वेद",
            english = "Contains prose and verse formulas associated with ritual traditions. The Shukla " +
                "and Krishna Yajurveda preserve distinct textual arrangements and recensions.",
            hindi = "इसमें अनुष्ठान परंपराओं से जुड़े गद्य और पद्य सूत्र हैं। शुक्ल और कृष्ण यजुर्वेद " +
                "की पाठ-व्यवस्थाएँ और शाखाएँ अलग-अलग हैं।",
            source = "Text: Yajurveda Samhitas; consult a translation that identifies its recension.",
            chapterCountNote = "Shukla & Krishna recensions",
            keyFocusEn = "Prose and verse formulas with distinct textual arrangements.",
            keyFocusHi = "गद्य और पद्य सूत्रों की शाखाओं एवं पाठ-व्यवस्थाओं की तुलना।",
        ),
        VedaLesson(
            id = "samaveda",
            category = VedaCategory.CHANT,
            titleEn = "Samaveda",
            titleHi = "सामवेद",
            english = "Organizes verses for chant and melody. Many verses are also found in the Rigveda, " +
                "but their musical setting and ritual use are important parts of Samaveda study.",
            hindi = "गायन और स्वर के लिए पदों को व्यवस्थित करता है। इसके कई पद ऋग्वेद में भी मिलते हैं, " +
                "पर उनका संगीतात्मक रूप और अनुष्ठान में उपयोग सामवेद के अध्ययन का हिस्सा है।",
            source = "Text: Samaveda Samhita; chant traditions and recensions vary.",
            chapterCountNote = "Melody & chant traditions",
            keyFocusEn = "Musical setting, intonation, and ritual chant structure.",
            keyFocusHi = "स्वर, संगीतात्मक रूप और अनुष्ठान में गायन का महत्व।",
        ),
        VedaLesson(
            id = "atharvaveda",
            category = VedaCategory.HOUSEHOLD,
            titleEn = "Atharvaveda",
            titleHi = "अथर्ववेद",
            english = "Includes hymns and materials connected with household life, wellbeing, protection, " +
                "and royal ritual. Historical context matters; these passages are not modern " +
                "medical instructions.",
            hindi = "इसमें गृहस्थ जीवन, कुशलता, रक्षा और राजकीय अनुष्ठानों से जुड़े सूक्त और सामग्री " +
                "हैं। ऐतिहासिक संदर्भ ज़रूरी है; इन्हें आधुनिक चिकित्सा निर्देश न मानें।",
            source = "Text: Atharvaveda Samhita; translation and recension should be noted.",
            chapterCountNote = "Household & historical context",
            keyFocusEn = "Historical reading of household wellbeing and protection texts.",
            keyFocusHi = "गृहस्थ जीवन, कुशलता और रक्षा के पाठों का ऐतिहासिक दृष्टिकोण।",
        ),
    )
}
