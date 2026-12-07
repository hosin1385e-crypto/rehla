package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.RihlaDatabase
import com.example.data.repository.CurriculumImportResult
import com.example.data.repository.CurriculumRepository
import com.example.data.repository.ProgressRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: RihlaDatabase
    private lateinit var progressRepo: ProgressRepository
    private lateinit var curriculumRepo: CurriculumRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, RihlaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        progressRepo = ProgressRepository(db.rihlaDao())
        curriculumRepo = CurriculumRepository(context)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name matches Rihla Arabic`() {
        assertEquals("رحلة العربية", context.getString(R.string.app_name))
    }

    @Test
    fun `offline curricula load for grades 7 8 and 9 with all 6 locations`() = runBlocking {
        curriculumRepo.loadAllCurricula()
        for (grade in listOf(7, 8, 9)) {
            val g = curriculumRepo.getGrade(grade)
            assertNotNull("Grade $grade should load offline", g)
            assertEquals(6, g!!.chapters.size)
            for (loc in 0..5) {
                val lesson = curriculumRepo.getLessonForLocation(grade, loc)
                assertNotNull("Grade $grade location $loc should have lesson", lesson)
                assertTrue("Lesson exercises should not be empty", lesson!!.exercises.isNotEmpty())
            }
        }
    }

    @Test
    fun `curriculum importer rejects invalid json without corrupting data`() = runBlocking {
        curriculumRepo.loadAllCurricula()
        val badResult = curriculumRepo.importValidatedCurriculumJson("{ invalid json")
        assertTrue(badResult is CurriculumImportResult.Error)
        assertNotNull(curriculumRepo.getGrade(7))
    }

    @Test
    fun `mastery gating unlocks next location only at 80 percent and backup restores state`() = runBlocking {
        progressRepo.ensureInitialized()
        progressRepo.saveProfileSetup("امیر", "scholar_turquoise", 7)

        // Attempt below 80% should NOT unlock location 1
        val failOutcome = progressRepo.recordAttemptAndComplete(
            gradeId = 7,
            lessonId = "g7_l1",
            locationIndex = 0,
            category = "CHAPTER_ASSESSMENT",
            correctCount = 2,
            totalCount = 5,
            masteryThreshold = 80
        )
        assertFalse(failOutcome.passed)
        val locsAfterFail = progressRepo.observeUnlockedLocationsForGrade(7).first()
        assertFalse(locsAfterFail.first { it.locationIndex == 1 }.isUnlocked)

        // Attempt >= 80% should collect fragment and unlock location 1
        val passOutcome = progressRepo.recordAttemptAndComplete(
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
        val locsAfterPass = progressRepo.observeUnlockedLocationsForGrade(7).first()
        assertTrue(locsAfterPass.first { it.locationIndex == 1 }.isUnlocked)

        // Export JSON backup, wipe database, and restore
        val backupJson = progressRepo.exportBackupJson()
        progressRepo.resetAllProgress()
        val restoreResult = progressRepo.restoreBackupJson(backupJson)
        assertTrue(restoreResult.isSuccess)
        val restoredProfile = progressRepo.profileFlow.first()
        assertEquals("امیر", restoredProfile?.nickname)
        val restoredLocs = progressRepo.observeUnlockedLocationsForGrade(7).first()
        assertTrue(restoredLocs.first { it.locationIndex == 1 }.isUnlocked)
    }
}
