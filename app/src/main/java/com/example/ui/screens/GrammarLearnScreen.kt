package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
fun GrammarLearnScreen(
    lesson: LessonData?,
    textScale: Float,
    onBack: () -> Unit,
    onMarkLearned: (String, Int) -> Unit,
    onSpeakArabic: (String, String) -> Boolean,
    onOpenConversation: (String) -> Unit,
    onProceedToPractice: (String) -> Unit
) {
    LaunchedEffect(lesson?.lessonId) {
        if (lesson != null) {
            onMarkLearned(lesson.lessonId, lesson.locationIndex)
        }
    }

    Scaffold(
        topBar = {
            RihlaTopBar(
                title = "آموزش قواعد (النحو والصرف)",
                subtitle = lesson?.lessonTitle,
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val topics = lesson?.grammarTopics.orEmpty()
                if (topics.isEmpty()) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "در این درس تمرکز اصلی بر مهارت واژگان، گفتگو یا درک متن است.",
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                } else {
                    topics.forEach { topic ->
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
                                    text = topic.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = topic.persianExplanation,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                if (topic.ruleSummary.isNotBlank()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                        shape = MaterialTheme.shapes.medium
                                    ) {
                                        Text(
                                            text = topic.ruleSummary,
                                            style = arabicScriptStyle(sizeSp = 20f, scale = textScale),
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp)
                                        )
                                    }
                                }
                                if (topic.arabicExamples.isNotEmpty()) {
                                    HorizontalDivider()
                                    Text(
                                        text = "نمونه‌های کاربردی:",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    topic.arabicExamples.forEachIndexed { idx, exAr ->
                                        val exFa = topic.persianTranslations.getOrNull(idx).orEmpty()
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                            shape = MaterialTheme.shapes.medium
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = exAr,
                                                    style = arabicScriptStyle(sizeSp = 22f, scale = textScale)
                                                )
                                                if (exFa.isNotBlank()) {
                                                    Text(
                                                        text = exFa,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                AudioPlayPill(
                                                    label = "پخش جمله",
                                                    onClick = { onSpeakArabic(exAr, "") }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (lesson != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    if (lesson.dialogues.isNotEmpty() || lesson.readingPassages.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { onOpenConversation(lesson.lessonId) },
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            Text("ادامه به مکالمه و متن")
                        }
                    }
                    RihlaPrimaryButton(
                        text = "ورود به مرحله تمرین (مینی‌گیم‌ها)",
                        onClick = { onProceedToPractice(lesson.lessonId) },
                        modifier = Modifier.fillMaxWidth().testTag("grammar_go_practice_button")
                    )
                }
            }
        }
    }
}
