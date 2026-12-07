package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.engine.SkillDomain
import com.example.data.local.LessonProgressEntity
import com.example.data.model.LessonData
import com.example.data.model.LocationType
import com.example.ui.components.GeometricTileBackground
import com.example.ui.components.RihlaPrimaryButton
import com.example.ui.components.RihlaTopBar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MissionHubScreen(
    locationIndex: Int,
    lesson: LessonData?,
    progress: LessonProgressEntity?,
    masteryThreshold: Int,
    onBack: () -> Unit,
    onOpenVocab: (String) -> Unit,
    onOpenGrammar: (String) -> Unit,
    onOpenConversation: (String) -> Unit,
    onOpenPractice: (String) -> Unit,
    onOpenSkillPractice: (String, SkillDomain) -> Unit,
    onOpenAssessment: (String, Int) -> Unit
) {
    val location = LocationType.fromIndex(locationIndex)
    val lessonId = lesson?.lessonId ?: ""
    val hasNoStudySections = lesson != null &&
        lesson.vocabulary.isEmpty() &&
        lesson.grammarTopics.isEmpty() &&
        lesson.dialogues.isEmpty() &&
        lesson.readingPassages.isEmpty()

    val learnedDone = progress?.stageLearned == true || hasNoStudySections
    val practicedDone = progress?.stagePracticed == true
    val completedDone = progress?.fragmentCollected == true

    val availableDomains = remember(lesson?.lessonId) {
        lesson?.exercises
            ?.map { SkillDomain.fromCategory(it.category) }
            ?.distinct()
            ?.sortedBy { it.ordinal }
            .orEmpty()
    }

    Scaffold(
        topBar = {
            RihlaTopBar(
                title = "مأموریت: ${location.persianName}",
                subtitle = lesson?.lessonTitle ?: location.domainPersian,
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
                    .widthIn(max = 640.dp)
                    .align(Alignment.Center)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "مسیر پیشرفت در این سرزمین (یادگیری پیش از عبور)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                StageRowCard(
                    stepLabel = "مرحله A — کاوش محیط و گفتگو با ${location.npcName}",
                    done = progress?.stageExplored == true || learnedDone,
                    unlocked = true
                )
                StageRowCard(
                    stepLabel = "مرحله B — یادگیری واژگان، قواعد یا گفتگو",
                    done = learnedDone,
                    unlocked = true
                )
                StageRowCard(
                    stepLabel = "مرحله C — تمرین هدایت‌شده با راهنما",
                    done = practicedDone,
                    unlocked = learnedDone
                )
                StageRowCard(
                    stepLabel = "مرحله D و E — چالش نهایی (حد نصاب $masteryThreshold٪) و دریافت برگ نسخه",
                    done = completedDone,
                    unlocked = practicedDone
                )

                if (lesson != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ابزارهای یادگیری این درس",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    if (lesson.vocabulary.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { onOpenVocab(lessonId) },
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("hub_vocab_button")
                        ) {
                            Text("آموزش واژگان (${lesson.vocabulary.size} کلمه)")
                        }
                    }

                    if (lesson.grammarTopics.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { onOpenGrammar(lessonId) },
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("hub_grammar_button")
                        ) {
                            Text("آموزش قواعد و ساختار (${lesson.grammarTopics.size} مبحث)")
                        }
                    }

                    if (lesson.dialogues.isNotEmpty() || lesson.readingPassages.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { onOpenConversation(lessonId) },
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("hub_dialogue_button")
                        ) {
                            Text(
                                if (lesson.dialogues.isNotEmpty()) "مکالمه و گفتگوی فصیح"
                                else "خواندن متن و درک مطلب"
                            )
                        }
                    }

                    if (availableDomains.isNotEmpty()) {
                        Text(
                            text = "تمرین مهارتی تفکیک‌شده:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            availableDomains.forEach { domain ->
                                AssistChip(
                                    onClick = { onOpenSkillPractice(lessonId, domain) },
                                    enabled = learnedDone,
                                    label = { Text(domain.persianTitle) },
                                    modifier = Modifier.testTag("hub_skill_${domain.name.lowercase()}")
                                )
                            }
                        }
                    }

                    RihlaPrimaryButton(
                        text = "شروع تمرین تعاملی جامع (مینی‌گیم‌ها)",
                        onClick = { onOpenPractice(lessonId) },
                        enabled = learnedDone,
                        modifier = Modifier.fillMaxWidth().testTag("hub_practice_button")
                    )

                    RihlaPrimaryButton(
                        text = if (completedDone) "تکرار آزمون مأموریت" else "آزمون چالش و گشودن مرحله بعد",
                        onClick = { onOpenAssessment(lessonId, locationIndex) },
                        enabled = practicedDone,
                        containerColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.fillMaxWidth().testTag("hub_assessment_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun StageRowCard(
    stepLabel: String,
    done: Boolean,
    unlocked: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (done) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = when {
                    done -> Icons.Filled.CheckCircle
                    unlocked -> Icons.Filled.RadioButtonUnchecked
                    else -> Icons.Filled.Lock
                },
                contentDescription = null,
                tint = when {
                    done -> MaterialTheme.colorScheme.tertiary
                    unlocked -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.outline
                }
            )
            Text(
                text = stepLabel,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (done) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}
