package com.example.data.repository

import android.content.Context
import com.example.data.model.ChapterData
import com.example.data.model.ExerciseCategory
import com.example.data.model.ExerciseItem
import com.example.data.model.GradeCurriculum
import com.example.data.model.LessonData
import com.example.data.model.VocabularyItem
import com.example.data.model.WordPair
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

sealed class CurriculumImportResult {
    data class Success(val gradeId: Int, val lessonCount: Int) : CurriculumImportResult()
    data class Error(val messagePersian: String) : CurriculumImportResult()
}

class CurriculumRepository(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        prettyPrint = true
    }

    private val importedDir: File by lazy {
        File(context.filesDir, "imported_curriculum").apply { mkdirs() }
    }

    private val _curricula = MutableStateFlow<Map<Int, GradeCurriculum>>(emptyMap())
    val curricula: StateFlow<Map<Int, GradeCurriculum>> = _curricula.asStateFlow()

    suspend fun loadAllCurricula() = withContext(Dispatchers.IO) {
        val loaded = mutableMapOf<Int, GradeCurriculum>()
        for (grade in listOf(7, 8, 9)) {
            val importedFile = File(importedDir, "grade_$grade.json")
            val rawText = if (importedFile.exists()) {
                importedFile.readText(Charsets.UTF_8)
            } else {
                context.assets.open("curriculum/grade_$grade.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
            }
            val parsed = json.decodeFromString<GradeCurriculum>(rawText)
            loaded[grade] = parsed
        }
        _curricula.value = loaded
    }

    fun getGrade(gradeId: Int): GradeCurriculum? = _curricula.value[gradeId]

    fun getLessonForLocation(gradeId: Int, locationIndex: Int): LessonData? {
        val grade = _curricula.value[gradeId] ?: return null
        return grade.chapters
            .firstOrNull { it.locationIndex == locationIndex }
            ?.lessons
            ?.firstOrNull()
    }

    fun getLessonById(gradeId: Int, lessonId: String): LessonData? {
        val grade = _curricula.value[gradeId] ?: return null
        return grade.chapters.flatMap { it.lessons }.firstOrNull { it.lessonId == lessonId }
    }

    fun hasCustomImport(gradeId: Int): Boolean =
        File(importedDir, "grade_$gradeId.json").exists()

    suspend fun importValidatedCurriculumJson(rawJson: String): CurriculumImportResult =
        withContext(Dispatchers.IO) {
            try {
                val parsed = json.decodeFromString<GradeCurriculum>(rawJson)
                val validationError = validateCurriculum(parsed)
                if (validationError != null) {
                    return@withContext CurriculumImportResult.Error(validationError)
                }

                val totalLessons = parsed.chapters.sumOf { it.lessons.size }
                // Store safely without touching Room progress tables
                val outFile = File(importedDir, "grade_${parsed.gradeId}.json")
                outFile.writeText(rawJson, Charsets.UTF_8)
                _curricula.value = _curricula.value.toMutableMap().apply {
                    put(parsed.gradeId, parsed)
                }
                CurriculumImportResult.Success(parsed.gradeId, totalLessons)
            } catch (e: Exception) {
                CurriculumImportResult.Error(
                    "ساختار JSON معتبر نیست: ${e.localizedMessage ?: "خطای ناشناخته"}"
                )
            }
        }

    suspend fun restoreDefaultPack(gradeId: Int) = withContext(Dispatchers.IO) {
        val file = File(importedDir, "grade_$gradeId.json")
        if (file.exists()) file.delete()
        loadAllCurricula()
    }

    fun exportCurriculumTemplateJson(): String {
        val template = GradeCurriculum(
            gradeId = 7,
            gradeTitlePersian = "نمونه بسته آموزشی پایه هفتم",
            gradeTitleArabic = "الصَّفُّ السَّابِعُ",
            curriculumNote = "الگوی قابل ویرایش برای افزودن محتوای آموزشی آفلاین بدون تغییر پیشرفت دانش‌آموز",
            chapters = listOf(
                ChapterData(
                    chapterId = "custom_ch1",
                    chapterTitle = "فصل نمونه: واژگان و گفتگو",
                    locationIndex = 0,
                    storyIntroPersian = "این یک فصل نمونه برای ساخت بسته‌های درسی دلخواه است.",
                    lessons = listOf(
                        LessonData(
                            gradeId = 7,
                            chapterId = "custom_ch1",
                            lessonId = "custom_l1",
                            lessonTitle = "درس نمونه: آشنایی",
                            locationIndex = 0,
                            vocabulary = listOf(
                                VocabularyItem(
                                    id = "vc_1",
                                    arabicWord = "علم",
                                    arabicVocalized = "عِلْمٌ",
                                    persianMeaning = "دانش",
                                    category = "دانش",
                                    exampleArabic = "العِلْمُ نُورٌ.",
                                    examplePersian = "دانش نور است.",
                                    audioAssetPath = "tts:عِلْمٌ"
                                )
                            ),
                            exercises = listOf(
                                ExerciseItem(
                                    id = "ec_1",
                                    category = ExerciseCategory.TRANSLATION_AR_TO_FA,
                                    promptPersian = "معنای «العِلْمُ نُورٌ» چیست؟",
                                    promptArabic = "العِلْمُ نُورٌ",
                                    options = listOf("دانش نور است", "خانه بزرگ است", "قلم آبی است"),
                                    answers = listOf("دانش نور است"),
                                    hints = listOf("«العِلْم» یعنی دانش.", "«نُور» یعنی روشنایی و نور."),
                                    explanationPersian = "ترجمه: دانش نور است.",
                                    difficulty = 1
                                ),
                                ExerciseItem(
                                    id = "ec_2",
                                    category = ExerciseCategory.VOCAB_MATCH,
                                    promptPersian = "واژه را به معنای آن وصل کنید:",
                                    pairs = listOf(WordPair("عِلْمٌ", "دانش"), WordPair("نُورٌ", "نور")),
                                    hints = listOf("هر دو واژه در فارسی نیز رایج‌اند."),
                                    explanationPersian = "عِلْم = دانش، نُور = نور.",
                                    difficulty = 1
                                )
                            )
                        )
                    )
                )
            )
        )
        return json.encodeToString(template)
    }

    companion object {
        fun validateCurriculum(parsed: GradeCurriculum): String? {
            if (parsed.gradeId !in listOf(7, 8, 9)) {
                return "شناسه پایه نامعتبر است؛ فقط پایه‌های ۷، ۸ یا ۹ پشتیبانی می‌شوند."
            }
            if (parsed.chapters.isEmpty()) {
                return "فایل انتخاب‌شده هیچ فصلی (chapters) ندارد."
            }
            val lessons = parsed.chapters.flatMap { it.lessons }
            if (lessons.isEmpty()) {
                return "فایل انتخاب‌شده فاقد درس آموزشی است."
            }
            val duplicateLesson = lessons.groupBy { it.lessonId }.any { it.value.size > 1 }
            if (duplicateLesson) {
                return "شناسه درس (lesson_id) تکراری در فایل وجود دارد."
            }
            for (ch in parsed.chapters) {
                if (ch.chapterTitle.isBlank()) {
                    return "عنوان یکی از فصل‌ها خالی است."
                }
                for (lesson in ch.lessons) {
                    if (lesson.lessonId.isBlank() || lesson.lessonTitle.isBlank()) {
                        return "شناسه یا عنوان یکی از درس‌ها خالی است."
                    }
                    for (v in lesson.vocabulary) {
                        if (v.id.isBlank() || v.arabicWord.isBlank() || v.arabicVocalized.isBlank() || v.persianMeaning.isBlank()) {
                            return "اطلاعات یکی از واژگان درس «${lesson.lessonTitle}» ناقص است."
                        }
                    }
                    for (p in lesson.readingPassages) {
                        if (p.arabicText.isBlank()) {
                            return "متن عربی یکی از بخش‌های درک مطلب خالی است."
                        }
                        for (q in p.questions) {
                            if (q.options.isEmpty() || q.correctIndex !in q.options.indices) {
                                return "پاسخ صحیح در پرسش درک مطلب «${q.id}» خارج از محدوده گزینه‌هاست."
                            }
                        }
                    }
                    for (ex in lesson.exercises) {
                        if (ex.id.isBlank() || ex.promptPersian.isBlank()) {
                            return "عنوان پرسش در تمرین «${ex.id}» خالی است."
                        }
                        val isPairGame = ex.category == ExerciseCategory.VOCAB_MATCH || ex.category == ExerciseCategory.VOCAB_MEMORY
                        if (isPairGame && ex.pairs.isEmpty()) {
                            return "تمرین جفت‌سازی «${ex.id}» فاقد جفت‌های واژگان (pairs) است."
                        }
                        if (!isPairGame && ex.answers.isEmpty()) {
                            return "تمرین «${ex.id}» پاسخ صحیح (answers) ندارد."
                        }
                        if (!isPairGame && ex.options.isEmpty()) {
                            return "تمرین «${ex.id}» گزینه‌های انتخابی (options) ندارد."
                        }
                    }
                }
            }
            return null
        }
    }
}
