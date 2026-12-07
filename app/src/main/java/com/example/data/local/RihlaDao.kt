package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface RihlaDao {
    @Query("SELECT * FROM student_profile WHERE id = 1")
    fun observeProfile(): Flow<StudentProfileEntity?>

    @Query("SELECT * FROM student_profile WHERE id = 1")
    suspend fun getProfileOnce(): StudentProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: StudentProfileEntity)

    @Query("SELECT * FROM lesson_progress ORDER BY gradeId ASC, locationIndex ASC")
    fun observeAllLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE gradeId = :gradeId")
    fun observeLessonProgressByGrade(gradeId: Int): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE gradeId = :gradeId AND lessonId = :lessonId")
    suspend fun getLessonProgress(gradeId: Int, lessonId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    @Query("SELECT * FROM vocab_mastery")
    fun observeAllVocabMastery(): Flow<List<VocabMasteryEntity>>

    @Query("SELECT * FROM vocab_mastery WHERE vocabId = :vocabId")
    suspend fun getVocabMastery(vocabId: String): VocabMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVocabMastery(mastery: VocabMasteryEntity)

    @Query("SELECT * FROM quiz_attempts ORDER BY timestamp DESC")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)

    @Query("SELECT * FROM achievements ORDER BY isUnlocked DESC, achievementId ASC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievementsIfMissing(achievements: List<AchievementEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(achievement: AchievementEntity)

    @Query("SELECT * FROM unlocked_locations WHERE gradeId = :gradeId ORDER BY locationIndex ASC")
    fun observeUnlockedLocations(gradeId: Int): Flow<List<UnlockedLocationEntity>>

    @Query("SELECT * FROM unlocked_locations")
    fun observeAllUnlockedLocations(): Flow<List<UnlockedLocationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUnlockedLocation(location: UnlockedLocationEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedLocationsIfMissing(locations: List<UnlockedLocationEntity>)

    @Query("SELECT * FROM lesson_progress")
    suspend fun getAllLessonProgressOnce(): List<LessonProgressEntity>

    @Query("SELECT * FROM vocab_mastery")
    suspend fun getAllVocabMasteryOnce(): List<VocabMasteryEntity>

    @Query("SELECT * FROM quiz_attempts")
    suspend fun getAllQuizAttemptsOnce(): List<QuizAttemptEntity>

    @Query("SELECT * FROM achievements")
    suspend fun getAllAchievementsOnce(): List<AchievementEntity>

    @Query("SELECT * FROM unlocked_locations")
    suspend fun getAllUnlockedLocationsOnce(): List<UnlockedLocationEntity>

    @Query("DELETE FROM student_profile")
    suspend fun clearProfile()

    @Query("DELETE FROM lesson_progress")
    suspend fun clearLessonProgress()

    @Query("DELETE FROM vocab_mastery")
    suspend fun clearVocabMastery()

    @Query("DELETE FROM quiz_attempts")
    suspend fun clearQuizAttempts()

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()

    @Query("DELETE FROM unlocked_locations")
    suspend fun clearUnlockedLocations()

    @Transaction
    suspend fun restoreFullSnapshot(
        profile: StudentProfileEntity,
        lessons: List<LessonProgressEntity>,
        vocabs: List<VocabMasteryEntity>,
        attempts: List<QuizAttemptEntity>,
        achievements: List<AchievementEntity>,
        locations: List<UnlockedLocationEntity>
    ) {
        clearProfile()
        clearLessonProgress()
        clearVocabMastery()
        clearQuizAttempts()
        clearAchievements()
        clearUnlockedLocations()

        upsertProfile(profile)
        lessons.forEach { upsertLessonProgress(it) }
        vocabs.forEach { upsertVocabMastery(it) }
        attempts.forEach { insertQuizAttempt(it) }
        achievements.forEach { upsertAchievement(it) }
        locations.forEach { upsertUnlockedLocation(it) }
    }
}
