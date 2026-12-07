package com.example.data.model

import kotlinx.serialization.Serializable

@Serializable
data class BackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long,
    val profile: BackupProfile,
    val lessonProgress: List<BackupLessonProgress>,
    val vocabMastery: List<BackupVocabMastery>,
    val quizAttempts: List<BackupQuizAttempt>,
    val achievements: List<BackupAchievement>,
    val unlockedLocations: List<BackupUnlockedLocation>
)

@Serializable
data class BackupProfile(
    val nickname: String,
    val avatarId: String,
    val currentGrade: Int,
    val xp: Int,
    val stars: Int,
    val streakDays: Int,
    val lastPracticeEpochDay: Long,
    val onboardingCompleted: Boolean
)

@Serializable
data class BackupLessonProgress(
    val gradeId: Int,
    val lessonId: String,
    val locationIndex: Int,
    val stageExplored: Boolean,
    val stageLearned: Boolean,
    val stagePracticed: Boolean,
    val bestScorePercent: Int,
    val starsEarned: Int,
    val isCompleted: Boolean,
    val fragmentCollected: Boolean,
    val updatedAt: Long
)

@Serializable
data class BackupVocabMastery(
    val vocabId: String,
    val gradeId: Int,
    val lessonId: String,
    val masteryLevel: Int,
    val reviewCount: Int,
    val correctCount: Int,
    val lastReviewedAt: Long
)

@Serializable
data class BackupQuizAttempt(
    val gradeId: Int,
    val lessonId: String,
    val exerciseCategory: String,
    val scorePercent: Int,
    val correctCount: Int,
    val totalCount: Int,
    val xpEarned: Int,
    val timestamp: Long
)

@Serializable
data class BackupAchievement(
    val achievementId: String,
    val titlePersian: String,
    val descriptionPersian: String,
    val iconKey: String,
    val unlockedAt: Long,
    val isUnlocked: Boolean
)

@Serializable
data class BackupUnlockedLocation(
    val gradeId: Int,
    val locationIndex: Int,
    val isUnlocked: Boolean,
    val unlockedAt: Long
)
