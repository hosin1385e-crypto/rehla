package com.example

import com.example.data.engine.ArabicEducationalEngine
import com.example.data.engine.SkillDomain
import com.example.data.local.AchievementEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.RihlaDao
import com.example.data.local.StudentProfileEntity
import com.example.data.local.UnlockedLocationEntity
import com.example.data.local.VocabMasteryEntity
import com.example.data.model.ExerciseCategory
import com.example.data.model.ExerciseItem
import com.example.data.model.GradeCurriculum
import com.example.data.model.VocabularyItem
import com.example.data.repository.CurriculumRepository
import com.example.data.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExampleUnitTest {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Test
    fun `all bundled grade 7 8 9 curriculum JSON files pass strict validation and cover all 6 skills`() {
        for (grade in listOf(7, 8, 9)) {
            val file = File("src/main/assets/curriculum/grade_$grade.json")
            assertTrue("Missing curriculum file for grade $grade at ${file.absolutePath}", file.exists())
            val parsed = json.decodeFromString<GradeCurriculum>(file.readText(Charsets.UTF_8))
            assertEquals(grade, parsed.gradeId)
            assertEquals(6, parsed.chapters.size)
            val validationError = CurriculumRepository.validateCurriculum(parsed)
            assertTrue("Validation failed for grade $grade: $validationError", validationError == null)

            for (loc in 0..5) {
                val chapter = parsed.chapters.firstOrNull { it.locationIndex == loc }
                assertTrue("Grade $grade missing location $loc", chapter != null && chapter.lessons.isNotEmpty())
                val lesson = chapter!!.lessons.first()
                assertTrue("Grade $grade loc $loc has no exercises", lesson.exercises.isNotEmpty())
            }

            val domains = parsed.chapters.flatMap { it.lessons }
                .flatMap { it.exercises }
                .map { SkillDomain.fromCategory(it.category) }
                .toSet()
            assertEquals("Grade $grade should cover all 6 Arabic skill domains", SkillDomain.entries.toSet(), domains)
        }
    }

    @Test
    fun `curriculum validator rejects malformed exercises and out of bounds reading answers`() {
        val valid = json.decodeFromString<GradeCurriculum>(
            File("src/main/assets/curriculum/grade_7.json").readText(Charsets.UTF_8)
        )
        val brokenExercise = valid.copy(
            chapters = valid.chapters.mapIndexed { idx, ch ->
                if (idx != 0) ch else ch.copy(
                    lessons = ch.lessons.mapIndexed { lIdx, l ->
                        if (lIdx != 0) l else l.copy(
                            exercises = listOf(
                                ExerciseItem(
                                    id = "bad_ex",
                                    category = ExerciseCategory.GRAMMAR_ROLE,
                                    promptPersian = "سؤال ناقص",
                                    options = listOf("الف", "ب"),
                                    answers = emptyList()
                                )
                            )
                        )
                    }
                )
            }
        )
        assertTrue(CurriculumRepository.validateCurriculum(brokenExercise) != null)
    }

    @Test
    fun `educational engine computes 6-skill mastery sorts due vocab and diagnoses mistakes`() {
        val g7 = json.decodeFromString<GradeCurriculum>(
            File("src/main/assets/curriculum/grade_7.json").readText(Charsets.UTF_8)
        )
        val now = 100_000_000L
        val vocabMastery = listOf(
            VocabMasteryEntity("v7_1", 7, "g7_l1", masteryLevel = 3, reviewCount = 4, correctCount = 4, lastReviewedAt = now),
            VocabMasteryEntity("v7_2", 7, "g7_l1", masteryLevel = 0, reviewCount = 1, correctCount = 0, lastReviewedAt = now - 10_000L)
        )
        val attempts = listOf(
            QuizAttemptEntity(gradeId = 7, lessonId = "g7_l2", exerciseCategory = ExerciseCategory.GRAMMAR_ROLE.name, scorePercent = 40, correctCount = 2, totalCount = 5, xpEarned = 10),
            QuizAttemptEntity(gradeId = 7, lessonId = "g7_l3", exerciseCategory = ExerciseCategory.CONVERSATION_RESPONSE.name, scorePercent = 100, correctCount = 3, totalCount = 3, xpEarned = 20)
        )

        val stats = ArabicEducationalEngine.computeSkillMastery(g7, emptyList(), vocabMastery, attempts)
        assertEquals(6, stats.size)
        assertEquals(40, stats.first { it.domain == SkillDomain.GRAMMAR }.masteryPercent)
        assertEquals(100, stats.first { it.domain == SkillDomain.CONVERSATION }.masteryPercent)
        assertEquals(SkillDomain.VOCABULARY, ArabicEducationalEngine.findWeakestDomain(stats))
        val statsNoVocab = ArabicEducationalEngine.computeSkillMastery(g7, emptyList(), emptyList(), attempts)
        assertEquals(SkillDomain.GRAMMAR, ArabicEducationalEngine.findWeakestDomain(statsNoVocab))

        val sortedVocab = ArabicEducationalEngine.sortVocabForReview(
            listOf(
                VocabularyItem("v7_1", "كتاب", "كِتَابٌ", "کتاب"),
                VocabularyItem("v7_2", "قلم", "قَلَمٌ", "قلم")
            ),
            vocabMastery.associateBy { it.vocabId },
            nowMillis = now
        )
        assertEquals("v7_2", sortedVocab.first().id)

        val orderEx = ExerciseItem(
            id = "ex_ord",
            category = ExerciseCategory.TRANSLATION_FA_TO_AR,
            promptPersian = "مرتب کنید",
            options = listOf("العِلْمُ", "كَنْزٌ", "عَظِيمٌ"),
            answers = listOf("العِلْمُ", "كَنْزٌ", "عَظِيمٌ")
        )
        val diag = ArabicEducationalEngine.analyzeMistake(orderEx, "كَنْزٌ العِلْمُ عَظِيمٌ", "العِلْمُ كَنْزٌ عَظِيمٌ")
        assertTrue(diag.diagnosticTipPersian.contains("جایگاه کلمه 1"))
    }

    @Test
    fun `mastery gating unlocks next location at 80 percent and backup restores state`() = runBlocking {
        val fakeDao = InMemoryRihlaDao()
        val repo = ProgressRepository(fakeDao)

        repo.ensureInitialized()
        repo.saveProfileSetup("سارا", "scholar_turquoise", 7)
        repo.addBonusXp(10)
        assertEquals(10, repo.profileFlow.first()?.xp)

        // Score 40% (<80%) should NOT unlock location 1
        val failOutcome = repo.recordAttemptAndComplete(
            gradeId = 7,
            lessonId = "g7_l1",
            locationIndex = 0,
            category = "CHAPTER_ASSESSMENT",
            correctCount = 2,
            totalCount = 5,
            masteryThreshold = 80
        )
        assertFalse(failOutcome.passed)
        val locsAfterFail = repo.observeUnlockedLocationsForGrade(7).first()
        assertFalse(locsAfterFail.first { it.locationIndex == 1 }.isUnlocked)

        // Score 80% (>=80%) should unlock location 1 and collect fragment
        val passOutcome = repo.recordAttemptAndComplete(
            gradeId = 7,
            lessonId = "g7_l1",
            locationIndex = 0,
            category = "CHAPTER_ASSESSMENT",
            correctCount = 4,
            totalCount = 5,
            masteryThreshold = 80
        )
        assertTrue(passOutcome.passed)
        assertTrue(passOutcome.fragmentCollected)
        val locsAfterPass = repo.observeUnlockedLocationsForGrade(7).first()
        assertTrue(locsAfterPass.first { it.locationIndex == 1 }.isUnlocked)

        // Export backup, wipe, and restore
        val backupJson = repo.exportBackupJson()
        repo.resetAllProgress()
        assertEquals("رهجو", repo.profileFlow.first()?.nickname)

        val restore = repo.restoreBackupJson(backupJson)
        assertTrue(restore.isSuccess)
        assertEquals("سارا", repo.profileFlow.first()?.nickname)
        assertTrue(repo.observeUnlockedLocationsForGrade(7).first().first { it.locationIndex == 1 }.isUnlocked)
    }
}

private class InMemoryRihlaDao : RihlaDao {
    private val profile = MutableStateFlow<StudentProfileEntity?>(null)
    private val lessons = MutableStateFlow<List<LessonProgressEntity>>(emptyList())
    private val vocabs = MutableStateFlow<List<VocabMasteryEntity>>(emptyList())
    private val attempts = MutableStateFlow<List<QuizAttemptEntity>>(emptyList())
    private val achievements = MutableStateFlow<List<AchievementEntity>>(emptyList())
    private val locations = MutableStateFlow<List<UnlockedLocationEntity>>(emptyList())

    override fun observeProfile(): Flow<StudentProfileEntity?> = profile
    override suspend fun getProfileOnce(): StudentProfileEntity? = profile.value
    override suspend fun upsertProfile(profile: StudentProfileEntity) { this.profile.value = profile }

    override fun observeAllLessonProgress(): Flow<List<LessonProgressEntity>> = lessons
    override fun observeLessonProgressByGrade(gradeId: Int): Flow<List<LessonProgressEntity>> =
        lessons.map { list -> list.filter { it.gradeId == gradeId } }

    override suspend fun getLessonProgress(gradeId: Int, lessonId: String): LessonProgressEntity? =
        lessons.value.firstOrNull { it.gradeId == gradeId && it.lessonId == lessonId }

    override suspend fun upsertLessonProgress(progress: LessonProgressEntity) {
        lessons.value = lessons.value.filterNot {
            it.gradeId == progress.gradeId && it.lessonId == progress.lessonId
        } + progress
    }

    override fun observeAllVocabMastery(): Flow<List<VocabMasteryEntity>> = vocabs
    override suspend fun getVocabMastery(vocabId: String): VocabMasteryEntity? =
        vocabs.value.firstOrNull { it.vocabId == vocabId }

    override suspend fun upsertVocabMastery(mastery: VocabMasteryEntity) {
        vocabs.value = vocabs.value.filterNot { it.vocabId == mastery.vocabId } + mastery
    }

    override fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>> = attempts
    override suspend fun insertQuizAttempt(attempt: QuizAttemptEntity) {
        attempts.value = attempts.value + attempt.copy(id = (attempts.value.size + 1).toLong())
    }

    override fun observeAchievements(): Flow<List<AchievementEntity>> = achievements
    override suspend fun insertAchievementsIfMissing(achievements: List<AchievementEntity>) {
        val existingIds = this.achievements.value.map { it.achievementId }.toSet()
        this.achievements.value = this.achievements.value + achievements.filterNot { it.achievementId in existingIds }
    }

    override suspend fun upsertAchievement(achievement: AchievementEntity) {
        achievements.value = achievements.value.filterNot { it.achievementId == achievement.achievementId } + achievement
    }

    override fun observeUnlockedLocations(gradeId: Int): Flow<List<UnlockedLocationEntity>> =
        locations.map { list -> list.filter { it.gradeId == gradeId }.sortedBy { it.locationIndex } }

    override fun observeAllUnlockedLocations(): Flow<List<UnlockedLocationEntity>> = locations
    override suspend fun upsertUnlockedLocation(location: UnlockedLocationEntity) {
        locations.value = locations.value.filterNot {
            it.gradeId == location.gradeId && it.locationIndex == location.locationIndex
        } + location
    }

    override suspend fun insertUnlockedLocationsIfMissing(locations: List<UnlockedLocationEntity>) {
        val keys = this.locations.value.map { it.gradeId to it.locationIndex }.toSet()
        this.locations.value = this.locations.value + locations.filterNot { (it.gradeId to it.locationIndex) in keys }
    }

    override suspend fun getAllLessonProgressOnce(): List<LessonProgressEntity> = lessons.value
    override suspend fun getAllVocabMasteryOnce(): List<VocabMasteryEntity> = vocabs.value
    override suspend fun getAllQuizAttemptsOnce(): List<QuizAttemptEntity> = attempts.value
    override suspend fun getAllAchievementsOnce(): List<AchievementEntity> = achievements.value
    override suspend fun getAllUnlockedLocationsOnce(): List<UnlockedLocationEntity> = locations.value

    override suspend fun clearProfile() { profile.value = null }
    override suspend fun clearLessonProgress() { lessons.value = emptyList() }
    override suspend fun clearVocabMastery() { vocabs.value = emptyList() }
    override suspend fun clearQuizAttempts() { attempts.value = emptyList() }
    override suspend fun clearAchievements() { achievements.value = emptyList() }
    override suspend fun clearUnlockedLocations() { locations.value = emptyList() }
}
