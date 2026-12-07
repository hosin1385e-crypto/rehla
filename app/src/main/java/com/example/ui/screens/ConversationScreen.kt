package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.LessonData
import com.example.ui.components.AudioPlayPill
import com.example.ui.components.GeometricTileBackground
import com.example.ui.components.RihlaPrimaryButton
import com.example.ui.components.RihlaTopBar
import com.example.ui.theme.arabicScriptStyle

@Composable
fun ConversationScreen(
    lesson: LessonData?,
    textScale: Float,
    onBack: () -> Unit,
    onMarkLearned: (String, Int) -> Unit,
    onSpeakArabic: (String, String) -> Boolean,
    onProceedToPractice: (String) -> Unit
) {
    var showTranslations by remember { mutableStateOf(true) }
    val selectedReadingAnswers = remember { mutableStateMapOf<String, Int>() }

    LaunchedEffect(lesson?.lessonId) {
        if (lesson != null) {
            onMarkLearned(lesson.lessonId, lesson.locationIndex)
        }
    }

    Scaffold(
        topBar = {
            RihlaTopBar(
                title = if (lesson?.readingPassages?.isNotEmpty() == true) "متن‌خوانی و درک مطلب" else "مکالمه فصیح",
                subtitle = lesson?.lessonTitle,
                onBack = onBack,
                actions = {
                    AssistChip(
                        onClick = { showTranslations = !showTranslations },
                        label = { Text(if (showTranslations) "پنهان ترجمه" else "نمایش ترجمه") },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                lesson?.dialogues?.forEach { dialogue ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = dialogue.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = dialogue.contextPersian,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            dialogue.lines.forEachIndexed { idx, line ->
                                val isOdd = idx % 2 == 1
                                Surface(
                                    color = if (isOdd) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                                    else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${line.speakerName} (${line.speakerRole})",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            text = line.arabicLine,
                                            style = arabicScriptStyle(sizeSp = 22f, scale = textScale)
                                        )
                                        if (showTranslations) {
                                            Text(
                                                text = line.persianTranslation,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        AudioPlayPill(
                                            label = "شنیدن جمله",
                                            onClick = { onSpeakArabic(line.arabicLine, line.audioAssetPath) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                lesson?.readingPassages?.forEach { passage ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = passage.title,
                                style = arabicScriptStyle(sizeSp = 24f, scale = textScale),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text(
                                    text = passage.arabicText,
                                    style = arabicScriptStyle(sizeSp = 22f, scale = textScale),
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                            AudioPlayPill(
                                label = "شنیدن متن عربی",
                                onClick = { onSpeakArabic(passage.arabicText, passage.audioAssetPath) }
                            )
                            if (showTranslations) {
                                Text(
                                    text = "ترجمه و خلاصه: ${passage.persianSummary}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            passage.questions.forEach { q ->
                                val chosen = selectedReadingAnswers[q.id]
                                Text(
                                    text = q.questionPersian,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                q.options.forEachIndexed { optIdx, opt ->
                                    val isChosen = chosen == optIdx
                                    val isCorrect = optIdx == q.correctIndex
                                    OutlinedButton(
                                        onClick = { selectedReadingAnswers[q.id] = optIdx },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = opt + when {
                                                chosen == null -> ""
                                                isCorrect -> " ✓"
                                                isChosen -> " ✗"
                                                else -> ""
                                            }
                                        )
                                    }
                                }
                                if (chosen != null) {
                                    Text(
                                        text = q.explanationPersian,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (chosen == q.correctIndex) MaterialTheme.colorScheme.tertiary
                                        else MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }

                if (lesson != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    RihlaPrimaryButton(
                        text = "ادامه به مرحله تمرین و مینی‌گیم",
                        onClick = { onProceedToPractice(lesson.lessonId) },
                        modifier = Modifier.fillMaxWidth().testTag("conversation_go_practice_button")
                    )
                }
            }
        }
    }
}
