package com.example.data.repository

import com.example.data.local.AchievementEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.RihlaDao
import com.example.data.local.StudentProfileEntity
import com.example.data.local.UnlockedLocationEntity
import com.example.data.local.VocabMasteryEntity
import com.example.data.model.BackupAchievement
import com.example.data.model.BackupLessonProgress
import com.example.data.model.BackupPayload
import com.example.data.model.BackupProfile
import com.example.data.model.BackupQuizAttempt
import com.example.data.model.BackupUnlockedLocation
import com.example.data.model.BackupVocabMastery
import com.example.data.model.LocationType
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class ProgressRepository(private val dao: RihlaDao) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    val profileFlow: Flow<StudentProfileEntity?> = dao.observeProfile()
    val allLessonProgressFlow: Flow<List<LessonProgressEntity>> = dao.observeAllLessonProgress()
    val allVocabMasteryFlow: Flow<List<VocabMasteryEntity>> = dao.observeAllVocabMastery()
    val quizAttemptsFlow: Flow<List<QuizAttemptEntity>> = dao.observeQuizAttempts()
    val achievementsFlow: Flow<List<AchievementEntity>> = dao.observeAchievements()
    val allUnlockedLocationsFlow: Flow<List<UnlockedLocationEntity>> = dao.observeAllUnlockedLocations()

    fun observeUnlockedLocationsForGrade(gradeId: Int): Flow<List<UnlockedLocationEntity>> =
        dao.observeUnlockedLocations(gradeId)

    suspend fun ensureInitialized() {
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(StudentProfileEntity())
        }
        val initialLocations = buildList {
            for (grade in listOf(7, 8, 9)) {
                LocationType.entries.forEach { loc ->
                    add(
                        UnlockedLocationEntity(
                            gradeId = grade,
                            locationIndex = loc.index,
                            isUnlocked = loc.index == 0,
                            unlockedAt = if (loc.index == 0) System.currentTimeMillis() else 0L
                        )
                    )
                }
            }
        }
        dao.insertUnlockedLocationsIfMissing(initialLocations)

        val defaultAchievements = listOf(
            AchievementEntity("first_step", "نخستین گام در سفر", "اولین پروفایل ماجراجویی خود را ساختید.", "compass"),
            AchievementEntity("vocab_scholar", "جوینده واژگان", "۵ واژه عربی را با موفقیت مرور کردید.", "book"),
            AchievementEntity("first_fragment", "نخستین برگ نسخه", "اولین برگ از نسخه گمشده را به دست آوردید.", "scroll"),
            AchievementEntity("streak_3", "تداوم سه‌روزه", "۳ روز پیاپی تمرین عربی داشتید.", "flame"),
            AchievementEntity("master_80", "چیرگی برتر", "در یک آزمون با امتیاز ۸۰٪ یا بالاتر پیروز شدید.", "star"),
            AchievementEntity("manuscript_hero", "نگهبان نسخه گمشده", "هر ۶ مکان یک پایه را به پایان رساندید.", "crown")
        )
        dao.insertAchievementsIfMissing(defaultAchievements)
    }

    suspend fun saveProfileSetup(nickname: String, avatarId: String, gradeId: Int) {
        val current = dao.getProfileOnce() ?: StudentProfileEntity()
        val today = currentEpochDay()
        dao.upsertProfile(
            current.copy(
                nickname = nickname.trim().ifBlank { "رهجو" },
                avatarId = avatarId,
                currentGrade = gradeId,
                lastPracticeEpochDay = if (current.lastPracticeEpochDay == 0L) today else current.lastPracticeEpochDay,
                onboardingCompleted = true
            )
        )
        unlockAchievement("first_step")
    }

    suspend fun selectGrade(gradeId: Int) {
        val current = dao.getProfileOnce() ?: StudentProfileEntity()
        dao.upsertProfile(current.copy(currentGrade = gradeId))
    }

    suspend fun addBonusXp(xpBonus: Int) {
        val current = dao.getProfileOnce() ?: StudentProfileEntity()
        dao.upsertProfile(current.copy(xp = current.xp + xpBonus.coerceAtLeast(0)))
    }

    suspend fun markStageExplored(gradeId: Int, lessonId: String, locationIndex: Int) {
        val existing = dao.getLessonProgress(gradeId, lessonId)
            ?: LessonProgressEntity(gradeId, lessonId, locationIndex)
        if (!existing.stageExplored) {
            dao.upsertLessonProgress(existing.copy(stageExplored = true, updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun markStageLearned(gradeId: Int, lessonId: String, locationIndex: Int) {
        val existing = dao.getLessonProgress(gradeId, lessonId)
            ?: LessonProgressEntity(gradeId, lessonId, locationIndex)
        if (!existing.stageLearned) {
            dao.upsertLessonProgress(existing.copy(stageExplored = true, stageLearned = true, updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun markStagePracticed(gradeId: Int, lessonId: String, locationIndex: Int) {
        val existing = dao.getLessonProgress(gradeId, lessonId)
            ?: LessonProgressEntity(gradeId, lessonId, locationIndex)
        if (!existing.stagePracticed) {
            dao.upsertLessonProgress(
                existing.copy(
                    stageExplored = true,
                    stageLearned = true,
                    stagePracticed = true,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun recordVocabReview(vocabId: String, gradeId: Int, lessonId: String, isCorrect: Boolean) {
        val existing = dao.getVocabMastery(vocabId)
            ?: VocabMasteryEntity(vocabId = vocabId, gradeId = gradeId, lessonId = lessonId)
        val newCorrect = existing.correctCount + if (isCorrect) 1 else 0
        val newLevel = if (isCorrect) {
            when {
                newCorrect >= 4 -> 3
                newCorrect >= 2 -> 2
                else -> 1
            }
        } else {
            (existing.masteryLevel - 1).coerceAtLeast(0)
        }
        dao.upsertVocabMastery(
            existing.copy(
                masteryLevel = newLevel,
                reviewCount = existing.reviewCount + 1,
                correctCount = newCorrect,
                lastReviewedAt = System.currentTimeMillis()
            )
        )
        val allVocab = dao.getAllVocabMasteryOnce()
        if (allVocab.count { it.masteryLevel >= 1 } >= 5) {
            unlockAchievement("vocab_scholar")
        }
    }

    suspend fun recordPracticeAttempt(
        gradeId: Int,
        lessonId: String,
        category: String,
        correctCount: Int,
        totalCount: Int,
        xpBonus: Int = 0
    ) {
        val safeTotal = totalCount.coerceAtLeast(1)
        val scorePercent = ((correctCount * 100f) / safeTotal).toInt().coerceIn(0, 100)
        dao.insertQuizAttempt(
            QuizAttemptEntity(
                gradeId = gradeId,
                lessonId = lessonId,
                exerciseCategory = category,
                scorePercent = scorePercent,
                correctCount = correctCount,
                totalCount = safeTotal,
                xpEarned = xpBonus
            )
        )
        if (xpBonus > 0) {
            addBonusXp(xpBonus)
        }
    }

    suspend fun recordAttemptAndComplete(
        gradeId: Int,
        lessonId: String,
        locationIndex: Int,
        category: String,
        correctCount: Int,
        totalCount: Int,
        masteryThreshold: Int
    ): ChallengeOutcome {
        val safeTotal = totalCount.coerceAtLeast(1)
        val scorePercent = ((correctCount * 100f) / safeTotal).toInt().coerceIn(0, 100)
        val passed = scorePercent >= masteryThreshold
        val starsEarned = when {
            scorePercent >= 95 -> 3
            scorePercent >= masteryThreshold -> 2
            scorePercent >= 50 -> 1
            else -> 0
        }
        val xpEarned = if (passed) 40 + (correctCount * 10) else 15 + (correctCount * 5)

        dao.insertQuizAttempt(
            QuizAttemptEntity(
                gradeId = gradeId,
                lessonId = lessonId,
                exerciseCategory = category,
                scorePercent = scorePercent,
                correctCount = correctCount,
                totalCount = safeTotal,
                xpEarned = xpEarned
            )
        )

        val existing = dao.getLessonProgress(gradeId, lessonId)
            ?: LessonProgressEntity(gradeId, lessonId, locationIndex)
        val newStars = maxOf(existing.starsEarned, starsEarned)
        val starDelta = (newStars - existing.starsEarned).coerceAtLeast(0)
        val completedNow = existing.isCompleted || passed
        val fragmentNewlyCollected = !existing.fragmentCollected && passed

        dao.upsertLessonProgress(
            existing.copy(
                stageExplored = true,
                stageLearned = true,
                stagePracticed = true,
                bestScorePercent = maxOf(existing.bestScorePercent, scorePercent),
                starsEarned = newStars,
                isCompleted = completedNow,
                fragmentCollected = existing.fragmentCollected || passed,
                updatedAt = System.currentTimeMillis()
            )
        )

        var unlockedNextLocation: LocationType? = null
        if (passed && locationIndex + 1 < LocationType.entries.size) {
            val nextIdx = locationIndex + 1
            dao.upsertUnlockedLocation(
                UnlockedLocationEntity(
                    gradeId = gradeId,
                    locationIndex = nextIdx,
                    isUnlocked = true,
                    unlockedAt = System.currentTimeMillis()
                )
            )
            unlockedNextLocation = LocationType.fromIndex(nextIdx)
        }

        // Update student profile XP, stars, and streak without punishing failures
        val profile = dao.getProfileOnce() ?: StudentProfileEntity()
        val today = currentEpochDay()
        val newStreak = when {
            profile.lastPracticeEpochDay == today -> profile.streakDays
            profile.lastPracticeEpochDay == today - 1 -> profile.streakDays + 1
            else -> maxOf(1, profile.streakDays)
        }
        dao.upsertProfile(
            profile.copy(
                xp = profile.xp + xpEarned,
                stars = profile.stars + starDelta,
                streakDays = newStreak,
                lastPracticeEpochDay = today
            )
        )

        if (scorePercent >= masteryThreshold) unlockAchievement("master_80")
        if (fragmentNewlyCollected) unlockAchievement("first_fragment")
        if (newStreak >= 3) unlockAchievement("streak_3")

        val gradeLessons = dao.getAllLessonProgressOnce().filter { it.gradeId == gradeId }
        if (gradeLessons.count { it.fragmentCollected } >= LocationType.entries.size) {
            unlockAchievement("manuscript_hero")
        }

        return ChallengeOutcome(
            passed = passed,
            scorePercent = scorePercent,
            starsEarned = starsEarned,
            xpEarned = xpEarned,
            fragmentCollected = fragmentNewlyCollected,
            unlockedNextLocation = unlockedNextLocation
        )
    }

    private suspend fun unlockAchievement(id: String) {
        val current = dao.getAllAchievementsOnce().firstOrNull { it.achievementId == id } ?: return
        if (!current.isUnlocked) {
            dao.upsertAchievement(current.copy(isUnlocked = true, unlockedAt = System.currentTimeMillis()))
        }
    }

    suspend fun exportBackupJson(): String {
        val profile = dao.getProfileOnce() ?: StudentProfileEntity()
        val payload = BackupPayload(
            exportedAtMillis = System.currentTimeMillis(),
            profile = BackupProfile(
                nickname = profile.nickname,
                avatarId = profile.avatarId,
                currentGrade = profile.currentGrade,
                xp = profile.xp,
                stars = profile.stars,
                streakDays = profile.streakDays,
                lastPracticeEpochDay = profile.lastPracticeEpochDay,
                onboardingCompleted = profile.onboardingCompleted
            ),
            lessonProgress = dao.getAllLessonProgressOnce().map {
                BackupLessonProgress(
                    gradeId = it.gradeId,
                    lessonId = it.lessonId,
                    locationIndex = it.locationIndex,
                    stageExplored = it.stageExplored,
                    stageLearned = it.stageLearned,
                    stagePracticed = it.stagePracticed,
                    bestScorePercent = it.bestScorePercent,
                    starsEarned = it.starsEarned,
                    isCompleted = it.isCompleted,
                    fragmentCollected = it.fragmentCollected,
                    updatedAt = it.updatedAt
                )
            },
            vocabMastery = dao.getAllVocabMasteryOnce().map {
                BackupVocabMastery(
                    vocabId = it.vocabId,
                    gradeId = it.gradeId,
                    lessonId = it.lessonId,
                    masteryLevel = it.masteryLevel,
                    reviewCount = it.reviewCount,
                    correctCount = it.correctCount,
                    lastReviewedAt = it.lastReviewedAt
                )
            },
            quizAttempts = dao.getAllQuizAttemptsOnce().map {
                BackupQuizAttempt(
                    gradeId = it.gradeId,
                    lessonId = it.lessonId,
                    exerciseCategory = it.exerciseCategory,
                    scorePercent = it.scorePercent,
                    correctCount = it.correctCount,
                    totalCount = it.totalCount,
                    xpEarned = it.xpEarned,
                    timestamp = it.timestamp
                )
            },
            achievements = dao.getAllAchievementsOnce().map {
                BackupAchievement(
                    achievementId = it.achievementId,
                    titlePersian = it.titlePersian,
                    descriptionPersian = it.descriptionPersian,
                    iconKey = it.iconKey,
                    unlockedAt = it.unlockedAt,
                    isUnlocked = it.isUnlocked
                )
            },
            unlockedLocations = dao.getAllUnlockedLocationsOnce().map {
                BackupUnlockedLocation(
                    gradeId = it.gradeId,
                    locationIndex = it.locationIndex,
                    isUnlocked = it.isUnlocked,
                    unlockedAt = it.unlockedAt
                )
            }
        )
        return json.encodeToString(payload)
    }

    suspend fun restoreBackupJson(rawJson: String): Result<Unit> {
        return try {
            val payload = json.decodeFromString<BackupPayload>(rawJson)
            val profile = StudentProfileEntity(
                id = 1,
                nickname = payload.profile.nickname,
                avatarId = payload.profile.avatarId,
                currentGrade = payload.profile.currentGrade,
                xp = payload.profile.xp,
                stars = payload.profile.stars,
                streakDays = payload.profile.streakDays,
                lastPracticeEpochDay = payload.profile.lastPracticeEpochDay,
                onboardingCompleted = payload.profile.onboardingCompleted
            )
            dao.restoreFullSnapshot(
                profile = profile,
                lessons = payload.lessonProgress.map {
                    LessonProgressEntity(
                        gradeId = it.gradeId,
                        lessonId = it.lessonId,
                        locationIndex = it.locationIndex,
                        stageExplored = it.stageExplored,
                        stageLearned = it.stageLearned,
                        stagePracticed = it.stagePracticed,
                        bestScorePercent = it.bestScorePercent,
                        starsEarned = it.starsEarned,
                        isCompleted = it.isCompleted,
                        fragmentCollected = it.fragmentCollected,
                        updatedAt = it.updatedAt
                    )
                },
                vocabs = payload.vocabMastery.map {
                    VocabMasteryEntity(
                        vocabId = it.vocabId,
                        gradeId = it.gradeId,
                        lessonId = it.lessonId,
                        masteryLevel = it.masteryLevel,
                        reviewCount = it.reviewCount,
                        correctCount = it.correctCount,
                        lastReviewedAt = it.lastReviewedAt
                    )
                },
                attempts = payload.quizAttempts.map {
                    QuizAttemptEntity(
                        gradeId = it.gradeId,
                        lessonId = it.lessonId,
                        exerciseCategory = it.exerciseCategory,
                        scorePercent = it.scorePercent,
                        correctCount = it.correctCount,
                        totalCount = it.totalCount,
                        xpEarned = it.xpEarned,
                        timestamp = it.timestamp
                    )
                },
                achievements = payload.achievements.map {
                    AchievementEntity(
                        achievementId = it.achievementId,
                        titlePersian = it.titlePersian,
                        descriptionPersian = it.descriptionPersian,
                        iconKey = it.iconKey,
                        unlockedAt = it.unlockedAt,
                        isUnlocked = it.isUnlocked
                    )
                },
                locations = payload.unlockedLocations.map {
                    UnlockedLocationEntity(
                        gradeId = it.gradeId,
                        locationIndex = it.locationIndex,
                        isUnlocked = it.isUnlocked,
                        unlockedAt = it.unlockedAt
                    )
                }
            )
            ensureInitialized()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetAllProgress() {
        dao.clearProfile()
        dao.clearLessonProgress()
        dao.clearVocabMastery()
        dao.clearQuizAttempts()
        dao.clearAchievements()
        dao.clearUnlockedLocations()
        ensureInitialized()
    }

    private fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L
}

data class ChallengeOutcome(
    val passed: Boolean,
    val scorePercent: Int,
    val starsEarned: Int,
    val xpEarned: Int,
    val fragmentCollected: Boolean,
    val unlockedNextLocation: LocationType?
)
