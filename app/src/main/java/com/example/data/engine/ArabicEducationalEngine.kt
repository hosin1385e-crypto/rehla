package com.example.data.engine

import com.example.data.local.LessonProgressEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.VocabMasteryEntity
import com.example.data.model.ExerciseCategory
import com.example.data.model.ExerciseItem
import com.example.data.model.GradeCurriculum
import com.example.data.model.VocabularyItem

enum class SkillDomain(
    val persianTitle: String,
    val arabicTitle: String,
    val shortHint: String
) {
    VOCABULARY("واژگان و معنی‌شناسی", "المفردات", "یادگیری کلمات، ریشه‌ها و متضاد/هم‌معنی"),
    GRAMMAR("قواعد (نحو و صرف)", "القواعد", "ضمیر، فعل، اشاره، مثنی/جمع و جمله‌سازی"),
    TRANSLATION("ترجمه فارسی ↔ عربی", "الترجمة", "برگردان دقیق جملات میان فارسی و عربی فصیح"),
    CONVERSATION("مکالمه فصیح", "المحادثة", "گفتگوهای روزمره و پاسخ‌های مودبانه"),
    READING("درک مطلب و متن‌خوانی", "القراءة والفهم", "خواندن متون کوتاه و دریافت پیام اصلی"),
    LISTENING("مهارت شنیداری و تلفظ", "الاستماع", "تشخیص کلمات و عبارات عربی از روی صدا");

    companion object {
        fun fromCategory(category: ExerciseCategory): SkillDomain = when (category) {
            ExerciseCategory.VOCAB_MATCH,
            ExerciseCategory.VOCAB_MEMORY,
            ExerciseCategory.VOCAB_MISSING_LETTERS,
            ExerciseCategory.VOCAB_GROUPING -> VOCABULARY

            ExerciseCategory.GRAMMAR_ROLE,
            ExerciseCategory.GRAMMAR_PRONOUN_VERB,
            ExerciseCategory.GRAMMAR_SENTENCE_ORDER,
            ExerciseCategory.GRAMMAR_NUMBER_FORM -> GRAMMAR

            ExerciseCategory.TRANSLATION_AR_TO_FA,
            ExerciseCategory.TRANSLATION_FA_TO_AR -> TRANSLATION

            ExerciseCategory.CONVERSATION_RESPONSE,
            ExerciseCategory.CONVERSATION_FILL -> CONVERSATION

            ExerciseCategory.READING_COMPREHENSION -> READING
            ExerciseCategory.LISTENING_IDENTIFY -> LISTENING
        }

        fun fromKey(key: String): SkillDomain? = entries.firstOrNull { it.name == key }
    }
}

data class SkillMasteryStat(
    val domain: SkillDomain,
    val masteryPercent: Int,
    val attemptCount: Int,
    val totalExercisesInGrade: Int,
    val statusLabel: String
)

data class MistakeDiagnosis(
    val titlePersian: String,
    val diagnosticTipPersian: String
)

object ArabicEducationalEngine {

    private const val TWELVE_HOURS_MS = 43_200_000L

    fun masteryLabel(level: Int): String = when {
        level >= 3 -> "مسلط‌شده ✓"
        level == 2 -> "در حال تثبیت"
        level == 1 -> "آشنا شده"
        else -> "جدید / نیازمند مرور"
    }

    fun isWordDueForReview(mastery: VocabMasteryEntity?, nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (mastery == null) return true
        if (mastery.masteryLevel <= 1) return true
        if (mastery.masteryLevel == 2 && (nowMillis - mastery.lastReviewedAt) >= TWELVE_HOURS_MS) return true
        return false
    }

    fun sortVocabForReview(
        vocabulary: List<VocabularyItem>,
        masteryMap: Map<String, VocabMasteryEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<VocabularyItem> {
        return vocabulary.sortedWith(
            compareBy<VocabularyItem>(
                { item ->
                    val m = masteryMap[item.id]
                    when {
                        m == null -> 0
                        m.masteryLevel == 0 -> 1
                        m.masteryLevel == 1 -> 2
                        isWordDueForReview(m, nowMillis) -> 3
                        m.masteryLevel == 2 -> 4
                        else -> 5
                    }
                },
                { item -> masteryMap[item.id]?.lastReviewedAt ?: 0L }
            )
        )
    }

    fun countDueVocabularyInGrade(
        curriculum: GradeCurriculum?,
        vocabMastery: List<VocabMasteryEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): Int {
        if (curriculum == null) return 0
        val masteryMap = vocabMastery.filter { it.gradeId == curriculum.gradeId }.associateBy { it.vocabId }
        val allWords = curriculum.chapters.flatMap { it.lessons }.flatMap { it.vocabulary }
        return allWords.count { isWordDueForReview(masteryMap[it.id], nowMillis) }
    }

    fun computeSkillMastery(
        curriculum: GradeCurriculum?,
        lessonProgress: List<LessonProgressEntity>,
        vocabMastery: List<VocabMasteryEntity>,
        quizAttempts: List<QuizAttemptEntity>
    ): List<SkillMasteryStat> {
        val gradeId = curriculum?.gradeId ?: 7
        val allLessons = curriculum?.chapters?.flatMap { it.lessons }.orEmpty()
        val allExercises = allLessons.flatMap { it.exercises }
        val allVocab = allLessons.flatMap { it.vocabulary }

        val gradeAttempts = quizAttempts.filter { it.gradeId == gradeId }
        val gradeVocabMap = vocabMastery.filter { it.gradeId == gradeId }.associateBy { it.vocabId }
        val completedLessonIds = lessonProgress
            .filter { it.gradeId == gradeId && it.isCompleted }
            .map { it.lessonId }
            .toSet()

        return SkillDomain.entries.map { domain ->
            val domainExercises = allExercises.filter { SkillDomain.fromCategory(it.category) == domain }

            val directAttempts = gradeAttempts.filter { attempt ->
                val byCategory = runCatching {
                    ExerciseCategory.valueOf(attempt.exerciseCategory)
                }.getOrNull()?.let { SkillDomain.fromCategory(it) == domain } ?: false
                val byDomainPrefix = attempt.exerciseCategory == "SKILL_${domain.name}"
                byCategory || byDomainPrefix
            }

            // Also incorporate general chapter assessments mapped to lessons that contain this domain
            val lessonIdsWithDomain = allLessons
                .filter { lesson -> lesson.exercises.any { SkillDomain.fromCategory(it.category) == domain } }
                .map { it.lessonId }
                .toSet()
            val chapterAttempts = gradeAttempts.filter {
                it.exerciseCategory == "CHAPTER_ASSESSMENT" && it.lessonId in lessonIdsWithDomain
            }

            val relevantAttempts = if (directAttempts.isNotEmpty()) directAttempts else chapterAttempts

            val attemptPercent = if (relevantAttempts.isNotEmpty()) {
                relevantAttempts.map { it.scorePercent }.average().toInt()
            } else if (lessonIdsWithDomain.any { it in completedLessonIds }) {
                70
            } else {
                0
            }

            val finalPercent = if (domain == SkillDomain.VOCABULARY && allVocab.isNotEmpty()) {
                val vocabScore = (allVocab.sumOf { item ->
                    when (gradeVocabMap[item.id]?.masteryLevel ?: 0) {
                        0 -> 0
                        1 -> 45
                        2 -> 75
                        else -> 100
                    }
                } / allVocab.size).coerceIn(0, 100)
                when {
                    relevantAttempts.isNotEmpty() && gradeVocabMap.isNotEmpty() ->
                        ((attemptPercent * 0.55f) + (vocabScore * 0.45f)).toInt()
                    gradeVocabMap.isNotEmpty() -> vocabScore
                    else -> attemptPercent
                }
            } else {
                attemptPercent
            }.coerceIn(0, 100)

            val totalAttemptCount = relevantAttempts.size +
                if (domain == SkillDomain.VOCABULARY) gradeVocabMap.values.sumOf { it.reviewCount } else 0

            val status = when {
                totalAttemptCount == 0 && finalPercent == 0 -> "آغاز نشده"
                finalPercent >= 85 -> "تسلط عالی"
                finalPercent >= 65 -> "رو به رشد"
                else -> "نیازمند تمرین"
            }

            SkillMasteryStat(
                domain = domain,
                masteryPercent = finalPercent,
                attemptCount = totalAttemptCount,
                totalExercisesInGrade = domainExercises.size,
                statusLabel = status
            )
        }
    }

    fun findWeakestDomain(stats: List<SkillMasteryStat>): SkillDomain {
        if (stats.isEmpty()) return SkillDomain.VOCABULARY
        // Prioritize domains that were attempted with low score, then unstarted ones
        val attemptedWeak = stats.filter { it.attemptCount > 0 }.minByOrNull { it.masteryPercent }
        if (attemptedWeak != null && attemptedWeak.masteryPercent < 80) {
            return attemptedWeak.domain
        }
        return stats.minByOrNull { it.masteryPercent }?.domain ?: SkillDomain.VOCABULARY
    }

    fun buildTargetedExercises(
        curriculum: GradeCurriculum?,
        skillDomain: SkillDomain?,
        vocabMastery: List<VocabMasteryEntity>,
        quizAttempts: List<QuizAttemptEntity>,
        lessonProgress: List<LessonProgressEntity>,
        difficultyLevel: Int,
        maxCount: Int = 8
    ): List<ExerciseItem> {
        if (curriculum == null) return emptyList()
        val allExercises = curriculum.chapters.flatMap { it.lessons }.flatMap { it.exercises }
        if (allExercises.isEmpty()) return emptyList()

        val sortedByDifficulty = when (difficultyLevel) {
            1 -> allExercises.sortedBy { it.difficulty }
            3 -> allExercises.sortedByDescending { it.difficulty }
            else -> allExercises
        }

        if (skillDomain != null) {
            return sortedByDifficulty
                .filter { SkillDomain.fromCategory(it.category) == skillDomain }
                .take(maxCount)
        }

        // Smart weakness review: combine weakest 2 domains + any domain below 75%
        val stats = computeSkillMastery(curriculum, lessonProgress, vocabMastery, quizAttempts)
        val priorityDomains = stats
            .sortedWith(compareBy<SkillMasteryStat> { it.masteryPercent }.thenBy { it.attemptCount })
            .take(3)
            .map { it.domain }
            .toSet()

        val weakFirst = sortedByDifficulty.filter { SkillDomain.fromCategory(it.category) in priorityDomains }
        val others = sortedByDifficulty.filterNot { SkillDomain.fromCategory(it.category) in priorityDomains }
        return (weakFirst + others).distinctBy { it.id }.take(maxCount)
    }

    fun analyzeMistake(
        exercise: ExerciseItem,
        chosenAnswer: String,
        correctAnswer: String
    ): MistakeDiagnosis {
        val cleanChosen = chosenAnswer.trim()
        val cleanCorrect = correctAnswer.trim()

        return when (exercise.category) {
            ExerciseCategory.GRAMMAR_SENTENCE_ORDER,
            ExerciseCategory.TRANSLATION_FA_TO_AR -> {
                val chosenWords = cleanChosen.split(Regex("\\s+")).filter { it.isNotBlank() }
                val expectedWords = exercise.answers
                val mismatchIndex = expectedWords.indices.firstOrNull { idx ->
                    chosenWords.getOrNull(idx) != expectedWords[idx]
                }
                val tip = if (mismatchIndex != null) {
                    val expectedWord = expectedWords[mismatchIndex]
                    val actualWord = chosenWords.getOrNull(mismatchIndex) ?: "—"
                    "نخستین اختلاف در جایگاه کلمه ${mismatchIndex + 1} است: به جای «$actualWord» باید «$expectedWord» بیاید. در جمله اسمی معمولاً مبتدا/اشاره و در جمله فعلیه فعل در آغاز می‌آید."
                } else {
                    "ترتیب اجزای جمله عربی (فعل + فاعل + مفعول یا مبتدا + خبر + صفت) را دوباره بررسی کنید."
                }
                MistakeDiagnosis("تحلیل چیدمان جمله عربی", tip)
            }

            ExerciseCategory.GRAMMAR_ROLE,
            ExerciseCategory.GRAMMAR_NUMBER_FORM,
            ExerciseCategory.GRAMMAR_PRONOUN_VERB -> {
                val tip = when {
                    ("هٰذِهِ" in cleanCorrect || "تِلْكَ" in cleanCorrect) &&
                        ("هٰذَا" in cleanChosen || "ذٰلِكَ" in cleanChosen) ->
                        "به نشانه مؤنث (تاء گرد «ة» در پایان اسم) دقت کنید؛ برای اسم مؤنث از «هٰذِهِ / تِلْكَ» استفاده می‌شود."
                    ("هٰذَا" in cleanCorrect || "ذٰلِكَ" in cleanCorrect) &&
                        ("هٰذِهِ" in cleanChosen || "تِلْكَ" in cleanChosen) ->
                        "این اسم مذکر است (تاء گرد مؤنث ندارد)؛ پس اسم اشاره مذکر «هٰذَا / ذٰلِكَ» درست است."
                    "انِ" in cleanCorrect || "مثنی" in cleanCorrect ->
                        "نشانه مثنی (دو عدد) در پایان اسم «انِ» یا «يْنِ» است."
                    "لَا " in cleanCorrect || "نهی" in cleanCorrect ->
                        "«لَا» بر سر فعل مضارع مجزوم (دارای سکون در آخر) فعل نهی می‌سازد (انجام نده)."
                    cleanCorrect.startsWith("سَ") || "سَوْفَ" in cleanCorrect || "مستقبل" in cleanCorrect ->
                        "پیشوند «سَـ» یا «سَوْفَ» بر سر فعل مضارع، زمان آینده (خواهد...) می‌سازد."
                    "ن" == cleanCorrect.firstOrNull()?.toString() && "نَحْنُ" in exercise.promptArabic ->
                        "با ضمیر «نَحْنُ» (ما)، فعل مضارع همیشه با حرف «نَـ» آغاز می‌شود."
                    else ->
                        "تفاوت «$cleanChosen» و پاسخ درست «$cleanCorrect» به هماهنگی جنس (مذکر/مؤنث)، عدد (مفرد/مثنی/جمع) یا زمان فعل مربوط است."
                }
                MistakeDiagnosis("تحلیل نکته دستوری", tip)
            }

            ExerciseCategory.TRANSLATION_AR_TO_FA -> {
                MistakeDiagnosis(
                    titlePersian = "تحلیل ترجمه دقیق",
                    diagnosticTipPersian = "گزینه «$cleanChosen» با ساختار عبارت «${exercise.promptArabic}» همخوانی ندارد. به فعل، ضمیر و زمان جمله توجه کنید: معنای دقیق «$cleanCorrect» است."
                )
            }

            ExerciseCategory.CONVERSATION_RESPONSE,
            ExerciseCategory.CONVERSATION_FILL -> {
                MistakeDiagnosis(
                    titlePersian = "تحلیل موقعیت گفتگو",
                    diagnosticTipPersian = "در موقعیت‌های مکالمه فصیح، پاسخ باید با پرسشِ «${exercise.promptArabic}» متناسب باشد؛ پاسخ صحیح در این موقعیت «$cleanCorrect» است."
                )
            }

            ExerciseCategory.READING_COMPREHENSION -> {
                MistakeDiagnosis(
                    titlePersian = "تحلیل درک مطلب",
                    diagnosticTipPersian = "برای یافتن پاسخ درست، کلیدواژه‌ی پرسش را در متن عربی پیدا کنید و به فاعل و فعل همان جمله دقت نمایید."
                )
            }

            ExerciseCategory.LISTENING_IDENTIFY -> {
                MistakeDiagnosis(
                    titlePersian = "تحلیل مهارت شنیداری",
                    diagnosticTipPersian = "دوباره دکمه پخش صدا را بزنید و به صدای آغازین و پایانی عبارت «$cleanCorrect» گوش دهید."
                )
            }

            ExerciseCategory.VOCAB_MISSING_LETTERS -> {
                MistakeDiagnosis(
                    titlePersian = "تحلیل املای واژه",
                    diagnosticTipPersian = "حرف «$cleanChosen» املای کلمه را تغییر می‌دهد. املای صحیح این واژه با حرف «$cleanCorrect» نوشته می‌شود."
                )
            }

            ExerciseCategory.VOCAB_MATCH,
            ExerciseCategory.VOCAB_MEMORY,
            ExerciseCategory.VOCAB_GROUPING -> {
                MistakeDiagnosis(
                    titlePersian = "تحلیل واژگان",
                    diagnosticTipPersian = "برای تثبیت واژه، یک بار تلفظ آن را گوش دهید و مثالِ درون جمله را مرور کنید تا معنای درست («$cleanCorrect») در ذهن بماند."
                )
            }
        }
    }
}
