package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.RihlaApplication
import com.example.audio.OfflineAudioEngine
import com.example.data.engine.ArabicEducationalEngine
import com.example.data.engine.SkillDomain
import com.example.data.local.AchievementEntity
import com.example.data.local.AppSettings
import com.example.data.local.LessonProgressEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.StudentProfileEntity
import com.example.data.local.UnlockedLocationEntity
import com.example.data.local.VocabMasteryEntity
import com.example.data.model.ExerciseCategory
import com.example.data.model.ExerciseItem
import com.example.data.model.GradeCurriculum
import com.example.data.model.LessonData
import com.example.data.model.LocationType
import com.example.data.repository.ChallengeOutcome
import com.example.data.repository.CurriculumImportResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MistakeDetail(
    val promptPersian: String,
    val chosenAnswer: String,
    val correctAnswer: String,
    val explanationPersian: String
)

data class RewardSummary(
    val lessonId: String,
    val locationIndex: Int,
    val isPracticeOnly: Boolean,
    val outcome: ChallengeOutcome,
    val mistakes: List<MistakeDetail>
)

class RihlaViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as RihlaApplication
    private val curriculumRepo = app.curriculumRepository
    private val progressRepo = app.progressRepository
    private val settingsStore = app.settingsDataStore
    val audioEngine: OfflineAudioEngine = app.audioEngine

    val settings: StateFlow<AppSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val profile: StateFlow<StudentProfileEntity?> = progressRepo.profileFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val curricula: StateFlow<Map<Int, GradeCurriculum>> = curriculumRepo.curricula

    val allLessonProgress: StateFlow<List<LessonProgressEntity>> = progressRepo.allLessonProgressFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val allVocabMastery: StateFlow<List<VocabMasteryEntity>> = progressRepo.allVocabMasteryFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val quizAttempts: StateFlow<List<QuizAttemptEntity>> = progressRepo.quizAttemptsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val achievements: StateFlow<List<AchievementEntity>> = progressRepo.achievementsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val allUnlockedLocations: StateFlow<List<UnlockedLocationEntity>> = progressRepo.allUnlockedLocationsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val currentGradeUnlockedLocations: StateFlow<List<UnlockedLocationEntity>> =
        combine(profile, allUnlockedLocations) { p, locs ->
            val grade = p?.currentGrade ?: 7
            locs.filter { it.gradeId == grade }.sortedBy { it.locationIndex }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _lastReward = MutableStateFlow<RewardSummary?>(null)
    val lastReward: StateFlow<RewardSummary?> = _lastReward.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    init {
        viewModelScope.launch {
            settingsStore.settingsFlow.collect { s ->
                audioEngine.sfxVolume = s.sfxVolume
                audioEngine.musicVolume = s.musicVolume
            }
        }
        viewModelScope.launch {
            progressRepo.ensureInitialized()
            curriculumRepo.loadAllCurricula()
            _isReady.value = true
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun getCurrentGrade(): Int = profile.value?.currentGrade ?: 7

    fun getLessonForLocation(locationIndex: Int): LessonData? =
        curriculumRepo.getLessonForLocation(getCurrentGrade(), locationIndex)

    fun getLessonById(lessonId: String): LessonData? =
        curriculumRepo.getLessonById(getCurrentGrade(), lessonId)

    fun getProgressForLesson(lessonId: String): LessonProgressEntity? =
        allLessonProgress.value.firstOrNull {
            it.gradeId == getCurrentGrade() && it.lessonId == lessonId
        }

    fun isLocationUnlocked(locationIndex: Int): Boolean {
        if (locationIndex == 0) return true
        return currentGradeUnlockedLocations.value
            .firstOrNull { it.locationIndex == locationIndex }?.isUnlocked ?: false
    }

    fun hasCustomImport(gradeId: Int): Boolean = curriculumRepo.hasCustomImport(gradeId)

    fun createCurriculumTemplateJson(): String = curriculumRepo.exportCurriculumTemplateJson()

    fun getCurrentCurriculum(): GradeCurriculum? = curriculumRepo.getGrade(getCurrentGrade())

    fun getTargetedExercises(skillDomainName: String?): List<ExerciseItem> {
        val domain = skillDomainName?.takeIf { it.isNotBlank() }?.let { SkillDomain.fromKey(it) }
        return ArabicEducationalEngine.buildTargetedExercises(
            curriculum = getCurrentCurriculum(),
            skillDomain = domain,
            vocabMastery = allVocabMastery.value,
            quizAttempts = quizAttempts.value,
            lessonProgress = allLessonProgress.value,
            difficultyLevel = settings.value.difficultyLevel,
            maxCount = 8
        )
    }

    fun saveProfile(nickname: String, avatarId: String, gradeId: Int) {
        viewModelScope.launch {
            audioEngine.playSfx(OfflineAudioEngine.SfxType.SUCCESS)
            progressRepo.saveProfileSetup(nickname, avatarId, gradeId)
        }
    }

    fun selectGrade(gradeId: Int) {
        viewModelScope.launch {
            audioEngine.playSfx(OfflineAudioEngine.SfxType.TAP)
            progressRepo.selectGrade(gradeId)
        }
    }

    fun markExplored(lessonId: String, locationIndex: Int) {
        viewModelScope.launch {
            progressRepo.markStageExplored(getCurrentGrade(), lessonId, locationIndex)
        }
    }

    fun awardDiscoveryXp(xpBonus: Int = 10) {
        viewModelScope.launch {
            audioEngine.playSfx(OfflineAudioEngine.SfxType.COLLECT)
            progressRepo.addBonusXp(xpBonus)
        }
    }

    fun markLearned(lessonId: String, locationIndex: Int) {
        viewModelScope.launch {
            progressRepo.markStageLearned(getCurrentGrade(), lessonId, locationIndex)
        }
    }

    fun markPracticed(lessonId: String, locationIndex: Int) {
        viewModelScope.launch {
            progressRepo.markStagePracticed(getCurrentGrade(), lessonId, locationIndex)
        }
    }

    fun recordVocabReview(vocabId: String, lessonId: String, isCorrect: Boolean) {
        viewModelScope.launch {
            progressRepo.recordVocabReview(vocabId, getCurrentGrade(), lessonId, isCorrect)
        }
    }

    fun recordVocabOutcomesForExercise(lessonId: String, exercise: ExerciseItem, isCorrect: Boolean) {
        if (SkillDomain.fromCategory(exercise.category) != SkillDomain.VOCABULARY) return
        val gradeId = getCurrentGrade()
        val gradeVocab = getCurrentCurriculum()?.chapters?.flatMap { it.lessons }
            ?.flatMap { lesson -> lesson.vocabulary.map { lesson.lessonId to it } }
            .orEmpty()
        if (gradeVocab.isEmpty()) return

        val matched = gradeVocab.filter { (_, v) ->
            exercise.pairs.any { it.arabic == v.arabicVocalized || it.arabic == v.arabicWord } ||
                exercise.answers.any { it.contains(v.arabicWord) || it.contains(v.arabicVocalized) } ||
                exercise.promptArabic.contains(v.arabicWord)
        }
        viewModelScope.launch {
            matched.forEach { (itemLessonId, v) ->
                progressRepo.recordVocabReview(
                    vocabId = v.id,
                    gradeId = gradeId,
                    lessonId = lessonId.ifBlank { itemLessonId },
                    isCorrect = isCorrect
                )
            }
        }
    }

    fun submitPracticeComplete(
        lessonId: String,
        locationIndex: Int,
        correctCount: Int,
        totalCount: Int,
        categoryStats: Map<ExerciseCategory, Pair<Int, Int>>,
        mistakes: List<MistakeDetail>
    ) {
        viewModelScope.launch {
            val gradeId = getCurrentGrade()
            if (lessonId.isNotBlank()) {
                progressRepo.markStagePracticed(gradeId, lessonId, locationIndex)
            }
            val safeTotal = totalCount.coerceAtLeast(1)
            val scorePercent = ((correctCount * 100f) / safeTotal).toInt().coerceIn(0, 100)
            val xpEarned = 15 + (correctCount * 5)
            categoryStats.entries.forEachIndexed { idx, (cat, counts) ->
                progressRepo.recordPracticeAttempt(
                    gradeId = gradeId,
                    lessonId = lessonId.ifBlank { "grade_${gradeId}_review" },
                    category = cat.name,
                    correctCount = counts.first,
                    totalCount = counts.second,
                    xpBonus = if (idx == 0) xpEarned else 0
                )
            }
            if (categoryStats.isEmpty()) {
                progressRepo.addBonusXp(xpEarned)
            }
            audioEngine.playSfx(OfflineAudioEngine.SfxType.SUCCESS)
            _lastReward.value = RewardSummary(
                lessonId = lessonId,
                locationIndex = locationIndex,
                isPracticeOnly = true,
                outcome = ChallengeOutcome(
                    passed = true,
                    scorePercent = scorePercent,
                    starsEarned = if (scorePercent >= 80) 2 else 1,
                    xpEarned = xpEarned,
                    fragmentCollected = false,
                    unlockedNextLocation = null
                ),
                mistakes = mistakes
            )
        }
    }

    fun submitChallengeOrAssessment(
        lessonId: String,
        locationIndex: Int,
        category: String,
        correctCount: Int,
        totalCount: Int,
        categoryStats: Map<ExerciseCategory, Pair<Int, Int>>,
        mistakes: List<MistakeDetail>,
        onRecorded: () -> Unit
    ) {
        viewModelScope.launch {
            val gradeId = getCurrentGrade()
            val outcome = progressRepo.recordAttemptAndComplete(
                gradeId = gradeId,
                lessonId = lessonId,
                locationIndex = locationIndex,
                category = category,
                correctCount = correctCount,
                totalCount = totalCount,
                masteryThreshold = settings.value.masteryThresholdPercent
            )
            categoryStats.forEach { (cat, counts) ->
                progressRepo.recordPracticeAttempt(
                    gradeId = gradeId,
                    lessonId = lessonId,
                    category = cat.name,
                    correctCount = counts.first,
                    totalCount = counts.second,
                    xpBonus = 0
                )
            }
            if (outcome.passed) {
                audioEngine.playSfx(
                    if (outcome.unlockedNextLocation != null)
                        OfflineAudioEngine.SfxType.UNLOCK
                    else
                        OfflineAudioEngine.SfxType.COLLECT
                )
            } else {
                audioEngine.playSfx(OfflineAudioEngine.SfxType.WRONG)
            }
            _lastReward.value = RewardSummary(
                lessonId = lessonId,
                locationIndex = locationIndex,
                isPracticeOnly = false,
                outcome = outcome,
                mistakes = mistakes
            )
            onRecorded()
        }
    }

    // Audio helpers
    fun playTap() = audioEngine.playSfx(OfflineAudioEngine.SfxType.TAP)
    fun playStep() = audioEngine.playSfx(OfflineAudioEngine.SfxType.STEP)
    fun playSuccess() = audioEngine.playSfx(OfflineAudioEngine.SfxType.SUCCESS)
    fun playWrong() = audioEngine.playSfx(OfflineAudioEngine.SfxType.WRONG)
    fun playCollect() = audioEngine.playSfx(OfflineAudioEngine.SfxType.COLLECT)
    fun speakArabic(text: String, path: String = ""): Boolean = audioEngine.speakArabic(text, path)

    // Settings updates
    fun updateSfxVolume(v: Float) = viewModelScope.launch { settingsStore.setSfxVolume(v) }
    fun updateMusicVolume(v: Float) = viewModelScope.launch { settingsStore.setMusicVolume(v) }
    fun updateTextScale(v: Float) = viewModelScope.launch { settingsStore.setTextScale(v) }
    fun updateAnimations(b: Boolean) = viewModelScope.launch { settingsStore.setAnimationsEnabled(b) }
    fun updateDifficulty(d: Int) = viewModelScope.launch { settingsStore.setDifficultyLevel(d) }
    fun updateMasteryThreshold(p: Int) = viewModelScope.launch { settingsStore.setMasteryThreshold(p) }
    fun updateShowHarakat(b: Boolean) = viewModelScope.launch { settingsStore.setShowHarakat(b) }
    fun updateThemeMode(m: String) = viewModelScope.launch { settingsStore.setThemeMode(m) }

    // Curriculum & Backup operations
    fun importCurriculumJson(rawJson: String) {
        viewModelScope.launch {
            when (val res = curriculumRepo.importValidatedCurriculumJson(rawJson)) {
                is CurriculumImportResult.Success -> {
                    audioEngine.playSfx(OfflineAudioEngine.SfxType.SUCCESS)
                    _statusBanner.value = "بسته آموزشی پایه ${res.gradeId} با ${res.lessonCount} درس با موفقیت وارد شد (پیشرفت شما محفوظ ماند)."
                }
                is CurriculumImportResult.Error -> {
                    audioEngine.playSfx(OfflineAudioEngine.SfxType.WRONG)
                    _statusBanner.value = res.messagePersian
                }
            }
        }
    }

    fun restoreDefaultCurriculum(gradeId: Int) {
        viewModelScope.launch {
            curriculumRepo.restoreDefaultPack(gradeId)
            _statusBanner.value = "محتوای پیش‌فرض پایه $gradeId بازیابی شد."
        }
    }

    suspend fun createBackupJson(): String = progressRepo.exportBackupJson()

    fun restoreBackupJson(rawJson: String) {
        viewModelScope.launch {
            val res = progressRepo.restoreBackupJson(rawJson)
            if (res.isSuccess) {
                audioEngine.playSfx(OfflineAudioEngine.SfxType.UNLOCK)
                _statusBanner.value = "پشتیبان پیشرفت شما با موفقیت بازیابی شد."
            } else {
                audioEngine.playSfx(OfflineAudioEngine.SfxType.WRONG)
                _statusBanner.value = "فایل پشتیبان معتبر نیست یا آسیب دیده است."
            }
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            progressRepo.resetAllProgress()
            _statusBanner.value = "پیشرفت محلی بازنشانی شد."
        }
    }

    fun getArabicDisplayText(vocalized: String, plain: String): String =
        if (settings.value.showHarakat) vocalized else plain
}
