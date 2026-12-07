package com.example.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class LocationType(
    val index: Int,
    val persianName: String,
    val arabicName: String,
    val domainPersian: String,
    val npcName: String,
    val npcTitle: String,
    val fragmentName: String
) {
    ANCIENT_LIBRARY(
        index = 0,
        persianName = "کتابخانه کهن",
        arabicName = "المكتبة القديمة",
        domainPersian = "واژگان و شناخت کلمات",
        npcName = "استاد حکیم",
        npcTitle = "نگهبان طومارهای واژگان",
        fragmentName = "برگ نخست: کلید واژه‌ها"
    ),
    GRAMMAR_ACADEMY(
        index = 1,
        persianName = "آکادمی دستور",
        arabicName = "أكاديمية القواعد",
        domainPersian = "قواعد، ضمایر و فعل‌ها",
        npcName = "بانو دانشور",
        npcTitle = "استاد نحو و صرف",
        fragmentName = "برگ دوم: نقشه ساختار"
    ),
    MARKETPLACE(
        index = 2,
        persianName = "بازار بزرگ",
        arabicName = "السوق الكبير",
        domainPersian = "مکالمات روزمره فصیح",
        npcName = "تاجر امین",
        npcTitle = "سخنگوی کاروان",
        fragmentName = "برگ سوم: پیمان گفتگو"
    ),
    MYSTERY_GARDEN(
        index = 3,
        persianName = "باغ اسرار",
        arabicName = "حديقة الأسرار",
        domainPersian = "درک مطلب و متون کوتاه",
        npcName = "باغبان دانا",
        npcTitle = "راوی حکایت‌های کهن",
        fragmentName = "برگ چهارم: راز باغستان"
    ),
    OBSERVATORY(
        index = 4,
        persianName = "رصدخانه ستارگان",
        arabicName = "مرصد النجوم",
        domainPersian = "شنیداری، ترجمه و تحلیل",
        npcName = "منجم ستاره",
        npcTitle = "شنونده‌ی آوای افلاک",
        fragmentName = "برگ پنجم: آوای ستارگان"
    ),
    MANUSCRIPT_CHAMBER(
        index = 5,
        persianName = "تالار نسخه گمشده",
        arabicName = "قاعة المخطوطة المفقودة",
        domainPersian = "آزمون جامع و گنج نهایی",
        npcName = "نگهبان نسخه",
        npcTitle = "امین گنجینه",
        fragmentName = "برگ ششم: مهر نسخه گمشده"
    );

    companion object {
        fun fromIndex(index: Int): LocationType =
            entries.getOrElse(index) { ANCIENT_LIBRARY }
    }
}

@Serializable
enum class ExerciseCategory {
    VOCAB_MATCH,
    VOCAB_MEMORY,
    VOCAB_MISSING_LETTERS,
    VOCAB_GROUPING,
    GRAMMAR_ROLE,
    GRAMMAR_PRONOUN_VERB,
    GRAMMAR_SENTENCE_ORDER,
    GRAMMAR_NUMBER_FORM,
    CONVERSATION_RESPONSE,
    CONVERSATION_FILL,
    READING_COMPREHENSION,
    LISTENING_IDENTIFY,
    TRANSLATION_AR_TO_FA,
    TRANSLATION_FA_TO_AR
}

@Serializable
data class GradeCurriculum(
    @SerialName("grade_id") val gradeId: Int,
    @SerialName("grade_title_persian") val gradeTitlePersian: String,
    @SerialName("grade_title_arabic") val gradeTitleArabic: String,
    @SerialName("curriculum_note") val curriculumNote: String = "",
    @SerialName("chapters") val chapters: List<ChapterData>
)

@Serializable
data class ChapterData(
    @SerialName("chapter_id") val chapterId: String,
    @SerialName("chapter_title") val chapterTitle: String,
    @SerialName("location_index") val locationIndex: Int,
    @SerialName("story_intro_persian") val storyIntroPersian: String,
    @SerialName("lessons") val lessons: List<LessonData>
)

@Serializable
data class LessonData(
    @SerialName("grade_id") val gradeId: Int,
    @SerialName("chapter_id") val chapterId: String,
    @SerialName("lesson_id") val lessonId: String,
    @SerialName("lesson_title") val lessonTitle: String,
    @SerialName("location_index") val locationIndex: Int = 0,
    @SerialName("vocabulary") val vocabulary: List<VocabularyItem> = emptyList(),
    @SerialName("grammar_topics") val grammarTopics: List<GrammarTopic> = emptyList(),
    @SerialName("dialogues") val dialogues: List<DialogueData> = emptyList(),
    @SerialName("reading_passages") val readingPassages: List<ReadingPassage> = emptyList(),
    @SerialName("exercises") val exercises: List<ExerciseItem> = emptyList()
)

@Serializable
data class VocabularyItem(
    @SerialName("id") val id: String,
    @SerialName("arabic_word") val arabicWord: String,
    @SerialName("arabic_vocalized") val arabicVocalized: String,
    @SerialName("persian_meaning") val persianMeaning: String,
    @SerialName("category") val category: String = "واژگان",
    @SerialName("example_arabic") val exampleArabic: String = "",
    @SerialName("example_persian") val examplePersian: String = "",
    @SerialName("audio_asset_path") val audioAssetPath: String = ""
)

@Serializable
data class GrammarTopic(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("persian_explanation") val persianExplanation: String,
    @SerialName("rule_summary") val ruleSummary: String = "",
    @SerialName("arabic_examples") val arabicExamples: List<String> = emptyList(),
    @SerialName("persian_translations") val persianTranslations: List<String> = emptyList()
)

@Serializable
data class DialogueData(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("context_persian") val contextPersian: String,
    @SerialName("lines") val lines: List<DialogueLine> = emptyList()
)

@Serializable
data class DialogueLine(
    @SerialName("speaker_name") val speakerName: String,
    @SerialName("speaker_role") val speakerRole: String,
    @SerialName("arabic_line") val arabicLine: String,
    @SerialName("persian_translation") val persianTranslation: String,
    @SerialName("audio_asset_path") val audioAssetPath: String = ""
)

@Serializable
data class ReadingPassage(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("arabic_text") val arabicText: String,
    @SerialName("persian_summary") val persianSummary: String,
    @SerialName("audio_asset_path") val audioAssetPath: String = "",
    @SerialName("questions") val questions: List<ComprehensionQuestion> = emptyList()
)

@Serializable
data class ComprehensionQuestion(
    @SerialName("id") val id: String,
    @SerialName("question_persian") val questionPersian: String,
    @SerialName("options") val options: List<String>,
    @SerialName("correct_index") val correctIndex: Int,
    @SerialName("explanation_persian") val explanationPersian: String
)

@Serializable
data class ExerciseItem(
    @SerialName("id") val id: String,
    @SerialName("category") val category: ExerciseCategory,
    @SerialName("prompt_persian") val promptPersian: String,
    @SerialName("prompt_arabic") val promptArabic: String = "",
    @SerialName("options") val options: List<String> = emptyList(),
    @SerialName("answers") val answers: List<String> = emptyList(),
    @SerialName("pairs") val pairs: List<WordPair> = emptyList(),
    @SerialName("hints") val hints: List<String> = emptyList(),
    @SerialName("explanation_persian") val explanationPersian: String = "",
    @SerialName("difficulty") val difficulty: Int = 1,
    @SerialName("audio_asset_path") val audioAssetPath: String = ""
)

@Serializable
data class WordPair(
    @SerialName("arabic") val arabic: String,
    @SerialName("persian") val persian: String,
    @SerialName("group") val group: String = ""
)

data class AvatarOption(
    val id: String,
    val titlePersian: String,
    val rolePersian: String,
    val primaryColorHex: Long,
    val accentColorHex: Long
)

val AvailableAvatars = listOf(
    AvatarOption("scholar_turquoise", "پژوهشگر فیروزه‌ای", "جوینده‌ی طومارهای کهن", 0xFF0E7490, 0xFFF59E0B),
    AvatarOption("scribe_gold", "کاتب زرین‌قلم", "استاد خط و واژگان", 0xFFD97706, 0xFF0F766E),
    AvatarOption("explorer_emerald", "کاشف باغ اسرار", "گردشگر سرزمین‌های عربی", 0xFF059669, 0xFFFBBF24),
    AvatarOption("astronomer_indigo", "اخترشناس رصدخانه", "ستاره‌شناس و مترجم", 0xFF4338CA, 0xFF38BDF8)
)
