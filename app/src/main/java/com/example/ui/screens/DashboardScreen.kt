package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.engine.ArabicEducationalEngine
import com.example.data.engine.SkillDomain
import com.example.data.local.AchievementEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.StudentProfileEntity
import com.example.data.local.VocabMasteryEntity
import com.example.data.model.GradeCurriculum
import com.example.data.model.LocationType
import com.example.ui.components.AvatarBadge
import com.example.ui.components.GeometricTileBackground
import com.example.ui.components.RihlaPrimaryButton
import com.example.ui.components.RihlaTopBar

@Composable
fun DashboardScreen(
    profile: StudentProfileEntity?,
    curriculum: GradeCurriculum?,
    lessonProgress: List<LessonProgressEntity>,
    vocabMastery: List<VocabMasteryEntity>,
    quizAttempts: List<QuizAttemptEntity>,
    achievements: List<AchievementEntity>,
    onStartSmartReview: () -> Unit,
    onStartSkillPractice: (SkillDomain) -> Unit,
    onBack: () -> Unit
) {
    val xp = profile?.xp ?: 0
    val level = (xp / 100) + 1
    val masteredVocab = vocabMastery.count { it.masteryLevel >= 1 }
    val avgQuizScore = if (quizAttempts.isEmpty()) 0 else quizAttempts.map { it.scorePercent }.average().toInt()
    val currentGrade = profile?.currentGrade ?: 7
    val gradeFragments = lessonProgress.count { it.gradeId == currentGrade && it.fragmentCollected }

    val skillStats = remember(curriculum, lessonProgress, vocabMastery, quizAttempts) {
        ArabicEducationalEngine.computeSkillMastery(
            curriculum = curriculum,
            lessonProgress = lessonProgress,
            vocabMastery = vocabMastery,
            quizAttempts = quizAttempts
        )
    }
    val weakestDomain = remember(skillStats) { ArabicEducationalEngine.findWeakestDomain(skillStats) }
    val dueWordsCount = remember(curriculum, vocabMastery) {
        ArabicEducationalEngine.countDueVocabularyInGrade(curriculum, vocabMastery)
    }

    Scaffold(
        topBar = {
            RihlaTopBar(
                title = "داشبورد پیشرفت شخصی",
                subtitle = "کارنامه و کلکسیون نسخه گمشده",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            GeometricTileBackground()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .align(Alignment.Center)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Profile Level Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AvatarBadge(avatarId = profile?.avatarId ?: "scholar_turquoise", badgeSize = 68.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile?.nickname ?: "رهجو",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "سطح کاوشگر $level • پایه $currentGrade",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (xp % 100) / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(MaterialTheme.shapes.small)
                            )
                            Text(
                                text = "$xp XP • ${profile?.stars ?: 0} ستاره • تداوم ${profile?.streakDays ?: 1} روز",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Mastery Gauges Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GaugeStatCard(
                        title = "برگ‌های نسخه (پایه $currentGrade)",
                        valueText = "$gradeFragments / 6",
                        progress = gradeFragments / 6f,
                        ringColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    GaugeStatCard(
                        title = "میانگین آزمون‌ها",
                        valueText = "$avgQuizScore٪",
                        progress = avgQuizScore / 100f,
                        ringColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }

                // 6-Pillar Arabic Mastery Breakdown + Smart Review Launcher
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Psychology,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "تحلیل ۶ مهارت عربی (پایه $currentGrade)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "اولویت پیشنهادی: ${weakestDomain.persianTitle} • $dueWordsCount واژه نیازمند مرور (برای تمرین روی هر مهارت بزنید)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        skillStats.forEach { stat ->
                            val isWeakest = stat.domain == weakestDomain
                            Surface(
                                color = if (isWeakest) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable(enabled = stat.totalExercisesInGrade > 0) {
                                        onStartSkillPractice(stat.domain)
                                    }
                                    .testTag("skill_row_${stat.domain.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stat.domain.persianTitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${stat.masteryPercent}٪ (${stat.statusLabel})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (stat.masteryPercent >= 80) MaterialTheme.colorScheme.tertiary
                                            else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { stat.masteryPercent / 100f },
                                        color = if (stat.masteryPercent >= 80) MaterialTheme.colorScheme.tertiary
                                        else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(MaterialTheme.shapes.small)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))
                        RihlaPrimaryButton(
                            text = "تمرین هوشمند نقاط ضعف و مرور",
                            onClick = onStartSmartReview,
                            enabled = curriculum != null,
                            modifier = Modifier.fillMaxWidth().testTag("dashboard_smart_review_button")
                        )
                    }
                }

                // Grade-wise Progress
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "پیشرفت بر اساس پایه تحصیلی",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        listOf(7, 8, 9).forEach { g ->
                            val count = lessonProgress.count { it.gradeId == g && it.isCompleted }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("پایه $g", style = MaterialTheme.typography.bodyMedium)
                                Text("$count از ۶ سرزمین", style = MaterialTheme.typography.labelLarge)
                            }
                            LinearProgressIndicator(
                                progress = { count / 6f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(MaterialTheme.shapes.small)
                            )
                        }
                        Text(
                            text = "واژگان مرور شده: $masteredVocab واژه • تعداد آزمون‌های ثبت‌شده: ${quizAttempts.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Manuscript Fragments Collection
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "کلکسیون برگ‌های نسخه گمشده (پایه $currentGrade)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        LocationType.entries.forEach { loc ->
                            val collected = lessonProgress.any {
                                it.gradeId == currentGrade && it.locationIndex == loc.index && it.fragmentCollected
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (collected) Icons.Filled.Verified else Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = if (collected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                                )
                                Text(
                                    text = loc.fragmentName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (collected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                // Achievements
                Text(
                    text = "دستاوردها و نشان‌ها",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                achievements.forEach { ach ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = if (ach.isUnlocked) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = if (ach.isUnlocked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ach.titlePersian, fontWeight = FontWeight.Bold)
                                Text(
                                    ach.descriptionPersian,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GaugeStatCard(
    title: String,
    valueText: String,
    progress: Float,
    ringColor: Color,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(84.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 12f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress.coerceIn(0f, 1f),
                        useCenter = false,
                        style = Stroke(width = 12f, cap = StrokeCap.Round)
                    )
                }
                Text(valueText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Text(title, style = MaterialTheme.typography.labelLarge)
        }
    }
}
