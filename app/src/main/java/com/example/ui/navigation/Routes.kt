package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable object SplashRoute
@Serializable object StoryIntroRoute
@Serializable data class ProfileSetupRoute(val isEditing: Boolean = false)
@Serializable object GradeSelectionRoute
@Serializable object WorldMapRoute
@Serializable data class ExplorationRoute(val locationIndex: Int)
@Serializable data class MissionHubRoute(val locationIndex: Int)
@Serializable data class VocabularyLearnRoute(val lessonId: String)
@Serializable data class GrammarLearnRoute(val lessonId: String)
@Serializable data class ConversationRoute(val lessonId: String)
@Serializable data class MiniGameRoute(
    val lessonId: String = "",
    val mode: String = "PRACTICE", // PRACTICE, SKILL, WEAKNESS_REVIEW
    val skillDomainName: String = ""
)
@Serializable data class AssessmentRoute(val lessonId: String, val locationIndex: Int)
@Serializable object RewardRoute
@Serializable object DashboardRoute
@Serializable object SettingsRoute
@Serializable object ContentManagementRoute
