package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "student_profile")
data class StudentProfileEntity(
    @PrimaryKey val id: Int = 1,
    val nickname: String = "رهجو",
    val avatarId: String = "scholar_turquoise",
    val currentGrade: Int = 7,
    val xp: Int = 0,
    val stars: Int = 0,
    val streakDays: Int = 1,
    val lastPracticeEpochDay: Long = 0L,
    val onboardingCompleted: Boolean = false
)

@Entity(tableName = "lesson_progress", primaryKeys = ["gradeId", "lessonId"])
data class LessonProgressEntity(
    val gradeId: Int,
    val lessonId: String,
    val locationIndex: Int,
    val stageExplored: Boolean = false,
    val stageLearned: Boolean = false,
    val stagePracticed: Boolean = false,
    val bestScorePercent: Int = 0,
    val starsEarned: Int = 0,
    val isCompleted: Boolean = false,
    val fragmentCollected: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vocab_mastery")
data class VocabMasteryEntity(
    @PrimaryKey val vocabId: String,
    val gradeId: Int,
    val lessonId: String,
    val masteryLevel: Int = 0, // 0..3
    val reviewCount: Int = 0,
    val correctCount: Int = 0,
    val lastReviewedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gradeId: Int,
    val lessonId: String,
    val exerciseCategory: String,
    val scorePercent: Int,
    val correctCount: Int,
    val totalCount: Int,
    val xpEarned: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val achievementId: String,
    val titlePersian: String,
    val descriptionPersian: String,
    val iconKey: String,
    val unlockedAt: Long = 0L,
    val isUnlocked: Boolean = false
)

@Entity(tableName = "unlocked_locations", primaryKeys = ["gradeId", "locationIndex"])
data class UnlockedLocationEntity(
    val gradeId: Int,
    val locationIndex: Int,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long = 0L
)
