package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.engine.SkillDomain
import com.example.ui.RihlaViewModel
import com.example.ui.navigation.AssessmentRoute
import com.example.ui.navigation.ContentManagementRoute
import com.example.ui.navigation.ConversationRoute
import com.example.ui.navigation.DashboardRoute
import com.example.ui.navigation.ExplorationRoute
import com.example.ui.navigation.GradeSelectionRoute
import com.example.ui.navigation.GrammarLearnRoute
import com.example.ui.navigation.MiniGameRoute
import com.example.ui.navigation.MissionHubRoute
import com.example.ui.navigation.ProfileSetupRoute
import com.example.ui.navigation.RewardRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.navigation.SplashRoute
import com.example.ui.navigation.StoryIntroRoute
import com.example.ui.navigation.VocabularyLearnRoute
import com.example.ui.navigation.WorldMapRoute
import com.example.ui.screens.ContentManagementScreen
import com.example.ui.screens.ConversationScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExplorationScreen
import com.example.ui.screens.GradeSelectionScreen
import com.example.ui.screens.GrammarLearnScreen
import com.example.ui.screens.MiniGameScreen
import com.example.ui.screens.MissionHubScreen
import com.example.ui.screens.ProfileSetupScreen
import com.example.ui.screens.RewardScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StoryIntroScreen
import com.example.ui.screens.VocabularyLearnScreen
import com.example.ui.screens.WorldMapScreen
import com.example.ui.theme.RihlaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: RihlaViewModel = viewModel()
            val settings by vm.settings.collectAsStateWithLifecycle()
            val profile by vm.profile.collectAsStateWithLifecycle()
            val curricula by vm.curricula.collectAsStateWithLifecycle()
            val allProgress by vm.allLessonProgress.collectAsStateWithLifecycle()
            val vocabMastery by vm.allVocabMastery.collectAsStateWithLifecycle()
            val quizAttempts by vm.quizAttempts.collectAsStateWithLifecycle()
            val achievements by vm.achievements.collectAsStateWithLifecycle()
            val unlockedLocs by vm.currentGradeUnlockedLocations.collectAsStateWithLifecycle()
            val isReady by vm.isReady.collectAsStateWithLifecycle()
            val lastReward by vm.lastReward.collectAsStateWithLifecycle()
            val statusBanner by vm.statusBanner.collectAsStateWithLifecycle()

            RihlaTheme(
                themeMode = settings.themeMode,
                textScale = settings.textScale
            ) {
                val navController = rememberNavController()
                val currentGrade = profile?.currentGrade ?: 7

                NavHost(
                    navController = navController,
                    startDestination = SplashRoute,
                    enterTransition = {
                        fadeIn(tween(260)) + slideInVertically(tween(280)) { it / 14 }
                    },
                    exitTransition = {
                        fadeOut(tween(200))
                    },
                    popEnterTransition = {
                        fadeIn(tween(240)) + scaleIn(initialScale = 0.96f, animationSpec = tween(240))
                    },
                    popExitTransition = {
                        fadeOut(tween(200)) + slideOutVertically(tween(220)) { it / 12 }
                    }
                ) {
                    composable<SplashRoute> {
                        SplashScreen(
                            isReady = isReady,
                            onboardingCompleted = profile?.onboardingCompleted == true,
                            onNavigateNext = { completed ->
                                navController.navigate(if (completed) WorldMapRoute else StoryIntroRoute) {
                                    popUpTo<SplashRoute> { inclusive = true }
                                }
                            }
                        )
                    }

                    composable<StoryIntroRoute> {
                        StoryIntroScreen(
                            onContinue = {
                                vm.playTap()
                                navController.navigate(ProfileSetupRoute(isEditing = false))
                            }
                        )
                    }

                    composable<ProfileSetupRoute> { entry ->
                        val args = entry.toRoute<ProfileSetupRoute>()
                        ProfileSetupScreen(
                            initialNickname = profile?.nickname ?: "رهجو",
                            initialAvatarId = profile?.avatarId ?: "scholar_turquoise",
                            initialGrade = currentGrade,
                            isEditing = args.isEditing,
                            onBack = if (args.isEditing) {
                                { navController.popBackStack() }
                            } else null,
                            onSave = { nick, avatar, grade ->
                                vm.saveProfile(nick, avatar, grade)
                                if (args.isEditing) {
                                    navController.popBackStack()
                                } else {
                                    navController.navigate(GradeSelectionRoute) {
                                        popUpTo<StoryIntroRoute> { inclusive = true }
                                    }
                                }
                            }
                        )
                    }

                    composable<GradeSelectionRoute> {
                        GradeSelectionScreen(
                            currentGrade = currentGrade,
                            allProgress = allProgress,
                            onBack = if (profile?.onboardingCompleted == true) {
                                { navController.popBackStack() }
                            } else null,
                            onSelectGrade = { gradeId ->
                                vm.selectGrade(gradeId)
                                navController.navigate(WorldMapRoute) {
                                    popUpTo<GradeSelectionRoute> { inclusive = true }
                                }
                            }
                        )
                    }

                    composable<WorldMapRoute> {
                        WorldMapScreen(
                            profile = profile,
                            curriculum = curricula[currentGrade],
                            lessonProgress = allProgress,
                            unlockedLocations = unlockedLocs,
                            onEditProfile = {
                                vm.playTap()
                                navController.navigate(ProfileSetupRoute(isEditing = true))
                            },
                            onChangeGrade = {
                                vm.playTap()
                                navController.navigate(GradeSelectionRoute)
                            },
                            onEnterLocation = { locIdx ->
                                vm.playTap()
                                navController.navigate(ExplorationRoute(locIdx))
                            },
                            onOpenDashboard = {
                                vm.playTap()
                                navController.navigate(DashboardRoute)
                            },
                            onOpenContentManager = {
                                vm.playTap()
                                navController.navigate(ContentManagementRoute)
                            },
                            onOpenSettings = {
                                vm.playTap()
                                navController.navigate(SettingsRoute)
                            }
                        )
                    }

                    composable<ExplorationRoute> { entry ->
                        val args = entry.toRoute<ExplorationRoute>()
                        val lesson = vm.getLessonForLocation(args.locationIndex)
                        val progress = lesson?.let { l ->
                            allProgress.firstOrNull { it.gradeId == currentGrade && it.lessonId == l.lessonId }
                        }
                        ExplorationScreen(
                            locationIndex = args.locationIndex,
                            lesson = lesson,
                            progress = progress,
                            avatarId = profile?.avatarId ?: "scholar_turquoise",
                            nickname = profile?.nickname ?: "رهجو",
                            animationsEnabled = settings.animationsEnabled,
                            onBack = { navController.popBackStack() },
                            onStageExplored = { lId, locIdx -> vm.markExplored(lId, locIdx) },
                            onDiscoverClue = { xp -> vm.awardDiscoveryXp(xp) },
                            onPlayStep = { vm.playStep() },
                            onSpeakArabic = { txt -> vm.speakArabic(txt) },
                            onOpenMissionHub = {
                                navController.navigate(MissionHubRoute(args.locationIndex))
                            },
                            onOpenLearn = { lId ->
                                val l = vm.getLessonById(lId)
                                when {
                                    l?.vocabulary?.isNotEmpty() == true -> navController.navigate(VocabularyLearnRoute(lId))
                                    l?.grammarTopics?.isNotEmpty() == true -> navController.navigate(GrammarLearnRoute(lId))
                                    else -> navController.navigate(ConversationRoute(lId))
                                }
                            },
                            onOpenPractice = { lId ->
                                navController.navigate(MiniGameRoute(lId, "PRACTICE"))
                            },
                            onOpenChallenge = { lId ->
                                navController.navigate(AssessmentRoute(lId, args.locationIndex))
                            }
                        )
                    }

                    composable<MissionHubRoute> { entry ->
                        val args = entry.toRoute<MissionHubRoute>()
                        val lesson = vm.getLessonForLocation(args.locationIndex)
                        val progress = lesson?.let { l ->
                            allProgress.firstOrNull { it.gradeId == currentGrade && it.lessonId == l.lessonId }
                        }
                        MissionHubScreen(
                            locationIndex = args.locationIndex,
                            lesson = lesson,
                            progress = progress,
                            masteryThreshold = settings.masteryThresholdPercent,
                            onBack = { navController.popBackStack() },
                            onOpenVocab = { navController.navigate(VocabularyLearnRoute(it)) },
                            onOpenGrammar = { navController.navigate(GrammarLearnRoute(it)) },
                            onOpenConversation = { navController.navigate(ConversationRoute(it)) },
                            onOpenPractice = { navController.navigate(MiniGameRoute(lessonId = it, mode = "PRACTICE")) },
                            onOpenSkillPractice = { lId, domain ->
                                navController.navigate(
                                    MiniGameRoute(
                                        lessonId = lId,
                                        mode = "SKILL",
                                        skillDomainName = domain.name
                                    )
                                )
                            },
                            onOpenAssessment = { lId, locIdx ->
                                navController.navigate(AssessmentRoute(lId, locIdx))
                            }
                        )
                    }

                    composable<VocabularyLearnRoute> { entry ->
                        val args = entry.toRoute<VocabularyLearnRoute>()
                        val lesson = vm.getLessonById(args.lessonId)
                        VocabularyLearnScreen(
                            lesson = lesson,
                            vocabMastery = vocabMastery,
                            showHarakat = settings.showHarakat,
                            textScale = settings.textScale,
                            onBack = { navController.popBackStack() },
                            onMarkLearned = { lId, locIdx -> vm.markLearned(lId, locIdx) },
                            onRecordVocabReview = { vId, lId, ok -> vm.recordVocabReview(vId, lId, ok) },
                            onSpeakArabic = { txt, path -> vm.speakArabic(txt, path) },
                            onOpenGrammar = { navController.navigate(GrammarLearnRoute(it)) },
                            onOpenConversation = { navController.navigate(ConversationRoute(it)) },
                            onProceedToPractice = { navController.navigate(MiniGameRoute(lessonId = it, mode = "PRACTICE")) }
                        )
                    }

                    composable<GrammarLearnRoute> { entry ->
                        val args = entry.toRoute<GrammarLearnRoute>()
                        val lesson = vm.getLessonById(args.lessonId)
                        GrammarLearnScreen(
                            lesson = lesson,
                            textScale = settings.textScale,
                            onBack = { navController.popBackStack() },
                            onMarkLearned = { lId, locIdx -> vm.markLearned(lId, locIdx) },
                            onSpeakArabic = { txt, path -> vm.speakArabic(txt, path) },
                            onOpenConversation = { navController.navigate(ConversationRoute(it)) },
                            onProceedToPractice = { navController.navigate(MiniGameRoute(it, "PRACTICE")) }
                        )
                    }

                    composable<ConversationRoute> { entry ->
                        val args = entry.toRoute<ConversationRoute>()
                        val lesson = vm.getLessonById(args.lessonId)
                        ConversationScreen(
                            lesson = lesson,
                            textScale = settings.textScale,
                            onBack = { navController.popBackStack() },
                            onMarkLearned = { lId, locIdx -> vm.markLearned(lId, locIdx) },
                            onSpeakArabic = { txt, path -> vm.speakArabic(txt, path) },
                            onProceedToPractice = { navController.navigate(MiniGameRoute(it, "PRACTICE")) }
                        )
                    }

                    composable<MiniGameRoute> { entry ->
                        val args = entry.toRoute<MiniGameRoute>()
                        val lesson = if (args.lessonId.isNotBlank()) vm.getLessonById(args.lessonId) else null
                        val domain = SkillDomain.fromKey(args.skillDomainName)
                        val exercisesOverride = when (args.mode) {
                            "WEAKNESS_REVIEW" -> vm.getTargetedExercises(null)
                            "SKILL" -> {
                                if (lesson != null && domain != null) {
                                    lesson.exercises.filter { SkillDomain.fromCategory(it.category) == domain }
                                } else {
                                    vm.getTargetedExercises(args.skillDomainName)
                                }
                            }
                            else -> null
                        }
                        val customTitle = when (args.mode) {
                            "WEAKNESS_REVIEW" -> "مرور هوشمند نقاط ضعف"
                            "SKILL" -> "تمرین مهارت: ${domain?.persianTitle ?: "اختصاصی"}"
                            else -> null
                        }
                        MiniGameScreen(
                            lesson = lesson,
                            exercisesOverride = exercisesOverride,
                            customTitle = customTitle,
                            isAssessmentMode = false,
                            difficultyLevel = settings.difficultyLevel,
                            textScale = settings.textScale,
                            onBack = { navController.popBackStack() },
                            onPlaySuccess = { vm.playSuccess() },
                            onPlayWrong = { vm.playWrong() },
                            onSpeakArabic = { txt, path -> vm.speakArabic(txt, path) },
                            onExerciseEvaluated = { ex, ok ->
                                vm.recordVocabOutcomesForExercise(args.lessonId, ex, ok)
                            },
                            onFinishSession = { correct, total, catStats, mistakes ->
                                vm.submitPracticeComplete(
                                    lessonId = args.lessonId,
                                    locationIndex = lesson?.locationIndex ?: 0,
                                    correctCount = correct,
                                    totalCount = total,
                                    categoryStats = catStats,
                                    mistakes = mistakes
                                )
                                navController.navigate(RewardRoute) {
                                    popUpTo<MiniGameRoute> { inclusive = true }
                                }
                            }
                        )
                    }

                    composable<AssessmentRoute> { entry ->
                        val args = entry.toRoute<AssessmentRoute>()
                        val lesson = vm.getLessonById(args.lessonId)
                        MiniGameScreen(
                            lesson = lesson,
                            isAssessmentMode = true,
                            difficultyLevel = settings.difficultyLevel,
                            textScale = settings.textScale,
                            onBack = { navController.popBackStack() },
                            onPlaySuccess = { vm.playSuccess() },
                            onPlayWrong = { vm.playWrong() },
                            onSpeakArabic = { txt, path -> vm.speakArabic(txt, path) },
                            onExerciseEvaluated = { ex, ok ->
                                vm.recordVocabOutcomesForExercise(args.lessonId, ex, ok)
                            },
                            onFinishSession = { correct, total, catStats, mistakes ->
                                vm.submitChallengeOrAssessment(
                                    lessonId = args.lessonId,
                                    locationIndex = args.locationIndex,
                                    category = "CHAPTER_ASSESSMENT",
                                    correctCount = correct,
                                    totalCount = total,
                                    categoryStats = catStats,
                                    mistakes = mistakes,
                                    onRecorded = {
                                        navController.navigate(RewardRoute) {
                                            popUpTo<AssessmentRoute> { inclusive = true }
                                        }
                                    }
                                )
                            }
                        )
                    }

                    composable<RewardRoute> {
                        RewardScreen(
                            reward = lastReward,
                            masteryThreshold = settings.masteryThresholdPercent,
                            onRetryPractice = { lId ->
                                val mode = if (lId.isBlank()) "WEAKNESS_REVIEW" else "PRACTICE"
                                navController.navigate(MiniGameRoute(lessonId = lId, mode = mode)) {
                                    popUpTo<RewardRoute> { inclusive = true }
                                }
                            },
                            onStartChallenge = { lId, locIdx ->
                                if (lId.isBlank()) {
                                    navController.navigate(WorldMapRoute) {
                                        popUpTo<WorldMapRoute> { inclusive = true }
                                    }
                                } else {
                                    navController.navigate(AssessmentRoute(lId, locIdx)) {
                                        popUpTo<RewardRoute> { inclusive = true }
                                    }
                                }
                            },
                            onBackToWorldMap = {
                                navController.navigate(WorldMapRoute) {
                                    popUpTo<WorldMapRoute> { inclusive = true }
                                }
                            }
                        )
                    }

                    composable<DashboardRoute> {
                        DashboardScreen(
                            profile = profile,
                            curriculum = curricula[currentGrade],
                            lessonProgress = allProgress,
                            vocabMastery = vocabMastery,
                            quizAttempts = quizAttempts,
                            achievements = achievements,
                            onStartSmartReview = {
                                vm.playTap()
                                navController.navigate(MiniGameRoute(lessonId = "", mode = "WEAKNESS_REVIEW"))
                            },
                            onStartSkillPractice = { domain ->
                                vm.playTap()
                                navController.navigate(
                                    MiniGameRoute(
                                        lessonId = "",
                                        mode = "SKILL",
                                        skillDomainName = domain.name
                                    )
                                )
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable<SettingsRoute> {
                        SettingsScreen(
                            settings = settings,
                            onBack = { navController.popBackStack() },
                            onSfxVolumeChange = vm::updateSfxVolume,
                            onMusicVolumeChange = vm::updateMusicVolume,
                            onTextScaleChange = vm::updateTextScale,
                            onAnimationsChange = vm::updateAnimations,
                            onDifficultyChange = vm::updateDifficulty,
                            onMasteryThresholdChange = vm::updateMasteryThreshold,
                            onShowHarakatChange = vm::updateShowHarakat,
                            onThemeModeChange = vm::updateThemeMode,
                            onOpenContentManager = { navController.navigate(ContentManagementRoute) }
                        )
                    }

                    composable<ContentManagementRoute> {
                        ContentManagementScreen(
                            curricula = curricula,
                            hasCustomImport = vm::hasCustomImport,
                            statusBanner = statusBanner,
                            onClearBanner = vm::clearStatusBanner,
                            onBack = { navController.popBackStack() },
                            onImportCurriculumJson = vm::importCurriculumJson,
                            onCreateCurriculumTemplateJson = vm::createCurriculumTemplateJson,
                            onRestoreDefaultCurriculum = vm::restoreDefaultCurriculum,
                            onCreateBackupJson = vm::createBackupJson,
                            onRestoreBackupJson = vm::restoreBackupJson,
                            onResetProgress = vm::resetProgress
                        )
                    }
                }
            }
        }
    }
}
