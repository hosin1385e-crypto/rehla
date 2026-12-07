package com.example

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.RihlaDatabase
import com.example.data.model.ExerciseCategory
import com.example.data.model.ExerciseItem
import com.example.data.model.LessonData
import com.example.data.repository.ProgressRepository
import com.example.ui.screens.ExplorationScreen
import com.example.ui.screens.MiniGameScreen
import com.example.ui.screens.WorldMapScreen
import com.example.ui.theme.RihlaTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RihlaUiAndAuditRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `manifest declares zero internet or sensitive permissions for offline privacy`() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val perms = pkgInfo.requestedPermissions?.toList().orEmpty()
        val androidPerms = pkgInfo.requestedPermissions
            ?.filter { it.startsWith("android.permission.") }
            .orEmpty()
        assertTrue("Expected zero android.permission.* declarations, found: $androidPerms", androidPerms.isEmpty())
    }

    @Test
    fun `room file-backed database persists student progress across close and reopen`() = runBlocking {
        val context: Context = ApplicationProvider.getApplicationContext()
        val dbName = "rihla_persistence_audit_test.db"
        context.deleteDatabase(dbName)

        try {
            val db1 = Room.databaseBuilder(context, RihlaDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .build()
            val repo1 = ProgressRepository(db1.rihlaDao())
            repo1.ensureInitialized()
            repo1.saveProfileSetup("آرمین", "explorer_emerald", 8)
            repo1.markStageLearned(8, "g8_l1", 0)
            repo1.recordVocabReview("v8_1", 8, "g8_l1", isCorrect = true)
            repo1.recordAttemptAndComplete(
                gradeId = 8,
                lessonId = "g8_l1",
                locationIndex = 0,
                category = "CHAPTER_ASSESSMENT",
                correctCount = 5,
                totalCount = 5,
                masteryThreshold = 80
            )
            db1.close()

            val db2 = Room.databaseBuilder(context, RihlaDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .build()
            val repo2 = ProgressRepository(db2.rihlaDao())
            val persistedProfile = repo2.profileFlow.first()
            val persistedProgress = db2.rihlaDao().getLessonProgress(8, "g8_l1")
            val persistedVocab = db2.rihlaDao().getVocabMastery("v8_1")
            val persistedLocs = repo2.observeUnlockedLocationsForGrade(8).first()

            assertEquals("آرمین", persistedProfile?.nickname)
            assertEquals("explorer_emerald", persistedProfile?.avatarId)
            assertEquals(8, persistedProfile?.currentGrade)
            assertTrue((persistedProfile?.xp ?: 0) >= 35)
            assertTrue(persistedProgress?.fragmentCollected == true)
            assertTrue((persistedVocab?.masteryLevel ?: 0) >= 1)
            assertTrue(persistedLocs.first { it.locationIndex == 1 }.isUnlocked)
            db2.close()
        } finally {
            context.deleteDatabase(dbName)
        }
    }

    @Test
    @Config(sdk = [34], qualifiers = "w360dp-h640dp")
    fun `world map uses bottom NavigationBar on compact phone portrait screen`() {
        composeRule.setContent {
            RihlaTheme {
                WorldMapScreen(
                    profile = null,
                    curriculum = null,
                    lessonProgress = emptyList(),
                    unlockedLocations = emptyList(),
                    onEditProfile = {},
                    onChangeGrade = {},
                    onEnterLocation = {},
                    onOpenDashboard = {},
                    onOpenContentManager = {},
                    onOpenSettings = {}
                )
            }
        }
        composeRule.onNodeWithTag("nav_world").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_dashboard").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("world_navigation_rail").fetchSemanticsNodes().size)
    }

    @Test
    @Config(sdk = [34], qualifiers = "w840dp-h1200dp")
    fun `world map switches to NavigationRail on tablet screen`() {
        composeRule.setContent {
            RihlaTheme {
                WorldMapScreen(
                    profile = null,
                    curriculum = null,
                    lessonProgress = emptyList(),
                    unlockedLocations = emptyList(),
                    onEditProfile = {},
                    onChangeGrade = {},
                    onEnterLocation = {},
                    onOpenDashboard = {},
                    onOpenContentManager = {},
                    onOpenSettings = {}
                )
            }
        }
        composeRule.onNodeWithTag("world_navigation_rail").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_world").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_settings").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [34], qualifiers = "w640dp-h360dp")
    fun `exploration 2_5D scene and HUD controls render cleanly in landscape orientation`() {
        composeRule.setContent {
            RihlaTheme {
                ExplorationScreen(
                    locationIndex = 0,
                    lesson = sampleTestLesson(),
                    progress = null,
                    avatarId = "scholar_turquoise",
                    nickname = "سارا",
                    animationsEnabled = false,
                    onBack = {},
                    onStageExplored = { _, _ -> },
                    onDiscoverClue = {},
                    onPlayStep = {},
                    onSpeakArabic = {},
                    onOpenMissionHub = {},
                    onOpenLearn = {},
                    onOpenPractice = {},
                    onOpenChallenge = {}
                )
            }
        }
        composeRule.onNodeWithTag("explore_back_button").assertIsDisplayed()
        composeRule.onNodeWithTag("explore_mission_hub_button").assertIsDisplayed()
        composeRule.onNodeWithTag("virtual_joystick").assertIsDisplayed()
        composeRule.onNodeWithTag("station_chip_npc").assertIsDisplayed()
        composeRule.onNodeWithTag("station_chip_learn").performClick()
    }

    @Test
    fun `minigame progressive hints mistake diagnosis and retry queue mechanics work`() {
        var finishedCorrect = -1
        var finishedTotal = -1
        val lesson = sampleTestLesson()

        composeRule.setContent {
            RihlaTheme {
                MiniGameScreen(
                    lesson = lesson,
                    isAssessmentMode = false,
                    difficultyLevel = 2,
                    textScale = 1.0f,
                    onBack = {},
                    onPlaySuccess = {},
                    onPlayWrong = {},
                    onSpeakArabic = { _, _ -> false },
                    onFinishSession = { c, t, _, _ ->
                        finishedCorrect = c
                        finishedTotal = t
                    }
                )
            }
        }

        // Progressive hints 1 then 2
        composeRule.onNodeWithTag("minigame_hint_button").performScrollTo().performClick()
        composeRule.onNodeWithText("راهنمای 1: راهنمای اول", substring = false).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("minigame_hint_button").performScrollTo().performClick()
        composeRule.onNodeWithText("راهنمای 2: راهنمای دوم", substring = false).performScrollTo().assertIsDisplayed()

        // Choose wrong answer first to trigger diagnostic tip and retry re-queue
        composeRule.onNodeWithText("أَنْتِ", substring = false).performScrollTo().performClick()
        composeRule.onNodeWithText("تحلیل پاسخ و رفع اشکال:", substring = false).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("minigame_next_button").performScrollTo().performClick()

        // Retry round of the missed item should now appear
        composeRule.onNodeWithText("تکرار برای تثبیت", substring = false).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("هُوَ", substring = false).performScrollTo().performClick()
        composeRule.onNodeWithText("آفرین! در تکرار مسلط شدی.", substring = false).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("minigame_next_button").performScrollTo().performClick()

        assertEquals(0, finishedCorrect)
        assertEquals(1, finishedTotal)
    }

    private fun sampleTestLesson(): LessonData = LessonData(
        gradeId = 7,
        chapterId = "test_ch1",
        lessonId = "test_l1",
        locationIndex = 0,
        lessonTitle = "درس آزمایشی",
        exercises = listOf(
            ExerciseItem(
                id = "test_ex_1",
                category = ExerciseCategory.GRAMMAR_ROLE,
                promptPersian = "کدام ضمیر برای مفرد مذکر غایب به کار می‌رود؟",
                promptArabic = "___ طَالِبٌ مُجْتَهِدٌ",
                options = listOf("هُوَ", "أَنْتِ"),
                answers = listOf("هُوَ"),
                explanationPersian = "«هُوَ» ضمیر غایب مذکر به معنای «او» است.",
                hints = listOf("راهنمای اول", "راهنمای دوم")
            )
        )
    )
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RihlaNavigationAuditRobolectricTest {

    @get:Rule
    val activityRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `complete offline navigation journey across onboarding map hub learn dashboard settings and content screens`() {
        // 1. Wait for Splash -> StoryIntro
        activityRule.waitUntil(timeoutMillis = 6_000L) {
            activityRule.onAllNodesWithTag("story_next_button").fetchSemanticsNodes().isNotEmpty()
        }
        activityRule.onNodeWithTag("story_skip_button").performClick()

        // 2. ProfileSetup -> save -> GradeSelection
        activityRule.onNodeWithTag("profile_nickname_input").performTextInput("کیان")
        activityRule.onNodeWithTag("profile_save_button").performScrollTo().performClick()

        // 3. GradeSelection -> select Grade 7 -> WorldMap
        activityRule.onNodeWithTag("grade_card_7").performScrollTo().performClick()
        activityRule.waitUntil(timeoutMillis = 4_000L) {
            activityRule.onAllNodesWithTag("location_card_0").fetchSemanticsNodes().isNotEmpty()
        }

        // 4. WorldMap -> Dashboard -> Back
        activityRule.onNodeWithTag("nav_dashboard").performClick()
        activityRule.waitUntil(timeoutMillis = 5_000L) {
            activityRule.onAllNodesWithTag("dashboard_smart_review_button").fetchSemanticsNodes().isNotEmpty()
        }
        activityRule.onNodeWithTag("top_back_button").performClick()

        // 5. WorldMap -> Settings -> ContentManagement -> Back -> Back
        activityRule.waitUntil(timeoutMillis = 5_000L) {
            activityRule.onAllNodesWithTag("nav_settings").fetchSemanticsNodes().isNotEmpty()
        }
        activityRule.onNodeWithTag("nav_settings").performClick()
        activityRule.waitUntil(timeoutMillis = 5_000L) {
            activityRule.onAllNodesWithTag("settings_open_content_button").fetchSemanticsNodes().isNotEmpty()
        }
        activityRule.onNodeWithTag("settings_open_content_button").performScrollTo().performClick()
        activityRule.waitUntil(timeoutMillis = 5_000L) {
            activityRule.onAllNodesWithTag("import_curriculum_button").fetchSemanticsNodes().isNotEmpty()
        }
        activityRule.onNodeWithTag("top_back_button").performClick()
        activityRule.onNodeWithTag("top_back_button").performClick()

        // 6. WorldMap -> Exploration (Location 0)
        activityRule.waitUntil(timeoutMillis = 5_000L) {
            activityRule.onAllNodesWithTag("location_card_0").fetchSemanticsNodes().isNotEmpty()
        }
        activityRule.onNodeWithTag("location_card_0").performScrollTo().performClick()
        activityRule.waitUntil(timeoutMillis = 5_000L) {
            activityRule.onAllNodesWithTag("explore_mission_hub_button").fetchSemanticsNodes().isNotEmpty()
        }
        activityRule.onNodeWithTag("explore_mission_hub_button").assertIsDisplayed()

        // 7. Exploration -> MissionHub -> Back
        activityRule.onNodeWithTag("explore_mission_hub_button").performClick()
        activityRule.waitUntil(timeoutMillis = 5_000L) {
            activityRule.onAllNodesWithTag("hub_vocab_button").fetchSemanticsNodes().isNotEmpty()
        }
        activityRule.onNodeWithTag("hub_vocab_button").performScrollTo().assertIsDisplayed()
        activityRule.onNodeWithTag("top_back_button").performClick()

        // 8. Exploration -> NPC RPG interaction -> VocabularyLearn -> Practice MiniGame -> Back
        activityRule.waitUntil(timeoutMillis = 5_000L) {
            activityRule.onAllNodesWithTag("station_chip_npc").fetchSemanticsNodes().isNotEmpty()
        }
        activityRule.onNodeWithTag("station_chip_npc").performClick()
        activityRule.waitUntil(timeoutMillis = 5_000L) {
            activityRule.onAllNodesWithTag("npc_reply_correct").fetchSemanticsNodes().isNotEmpty()
        }
        activityRule.onNodeWithTag("npc_reply_correct").performClick()
        activityRule.waitUntil(timeoutMillis = 5_000L) {
            activityRule.onAllNodesWithTag("npc_go_learn_button").fetchSemanticsNodes().isNotEmpty()
        }
        activityRule.onNodeWithTag("npc_go_learn_button").performClick()

        activityRule.waitUntil(timeoutMillis = 5_000L) {
            activityRule.onAllNodesWithTag("toggle_harakat_chip").fetchSemanticsNodes().isNotEmpty()
        }
        activityRule.onNodeWithTag("toggle_harakat_chip").performClick()
        activityRule.onNodeWithTag("vocab_go_practice_button").performScrollTo().performClick()
        activityRule.waitUntil(timeoutMillis = 5_000L) {
            activityRule.onAllNodesWithTag("top_back_button").fetchSemanticsNodes().isNotEmpty()
        }
        activityRule.onNodeWithTag("top_back_button").performClick()
    }
}
