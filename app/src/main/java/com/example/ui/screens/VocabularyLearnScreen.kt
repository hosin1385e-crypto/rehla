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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.engine.ArabicEducationalEngine
import com.example.data.local.VocabMasteryEntity
import com.example.data.model.LessonData
import com.example.ui.components.ArabicScriptCard
import com.example.ui.components.AudioPlayPill
import com.example.ui.components.GeometricTileBackground
import com.example.ui.components.RihlaPrimaryButton
import com.example.ui.components.RihlaTopBar
import com.example.ui.theme.arabicScriptStyle

@Composable
fun VocabularyLearnScreen(
    lesson: LessonData?,
    vocabMastery: List<VocabMasteryEntity>,
    showHarakat: Boolean,
    textScale: Float,
    onBack: () -> Unit,
    onMarkLearned: (String, Int) -> Unit,
    onRecordVocabReview: (String, String, Boolean) -> Unit,
    onSpeakArabic: (String, String) -> Boolean,
    onOpenGrammar: (String) -> Unit,
    onOpenConversation: (String) -> Unit,
    onProceedToPractice: (String) -> Unit
) {
    val rawVocabList = lesson?.vocabulary.orEmpty()
    val masteryMap = remember(vocabMastery) { vocabMastery.associateBy { it.vocabId } }
    var onlyDueForReview by remember { mutableStateOf(false) }

    val vocabList = remember(rawVocabList, masteryMap, onlyDueForReview) {
        val sorted = ArabicEducationalEngine.sortVocabForReview(rawVocabList, masteryMap)
        if (onlyDueForReview) {
            val due = sorted.filter { ArabicEducationalEngine.isWordDueForReview(masteryMap[it.id]) }
            due.ifEmpty { sorted }
        } else {
            rawVocabList
        }
    }

    val dueCount = remember(rawVocabList, masteryMap) {
        rawVocabList.count { ArabicEducationalEngine.isWordDueForReview(masteryMap[it.id]) }
    }

    var currentIndex by remember(onlyDueForReview, lesson?.lessonId) { mutableIntStateOf(0) }
    var useHarakat by remember(showHarakat) { mutableStateOf(showHarakat) }
    var audioNote by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(lesson?.lessonId) {
        if (lesson != null) {
            onMarkLearned(lesson.lessonId, lesson.locationIndex)
        }
    }

    Scaffold(
        topBar = {
            RihlaTopBar(
                title = "آموزش واژگان",
                subtitle = lesson?.lessonTitle,
                onBack = onBack,
                actions = {
                    AssistChip(
                        onClick = { useHarakat = !useHarakat },
                        label = { Text(if (useHarakat) "با حرکت" else "بدون حرکت") },
                        modifier = Modifier.padding(end = 8.dp).testTag("toggle_harakat_chip")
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (vocabList.isEmpty()) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "این ایستگاه بر مرور جامع یا متن‌خوانی تمرکز دارد.",
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                            if (lesson != null) {
                                RihlaPrimaryButton(
                                    text = "رفتن به تمرین تعاملی",
                                    onClick = { onProceedToPractice(lesson.lessonId) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                } else {
                    val item = vocabList[currentIndex.coerceIn(0, vocabList.lastIndex)]
                    val itemMastery = masteryMap[item.id]
                    val masteryLevel = itemMastery?.masteryLevel ?: 0
                    val displayWord = if (useHarakat) item.arabicVocalized else item.arabicWord

                    // Spaced-repetition filter toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !onlyDueForReview,
                            onClick = { onlyDueForReview = false },
                            label = { Text("همه واژگان (${rawVocabList.size})") },
                            modifier = Modifier.testTag("vocab_filter_all")
                        )
                        FilterChip(
                            selected = onlyDueForReview,
                            onClick = { onlyDueForReview = true },
                            label = { Text("مرور هوشمند ($dueCount)") },
                            modifier = Modifier.testTag("vocab_filter_due")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "دسته: ${item.category}",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Surface(
                                color = if (masteryLevel >= 3) MaterialTheme.colorScheme.tertiaryContainer
                                else MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = ArabicEducationalEngine.masteryLabel(masteryLevel),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    color = if (masteryLevel >= 3) MaterialTheme.colorScheme.onTertiaryContainer
                                    else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Text(
                            text = "واژه ${currentIndex + 1} از ${vocabList.size}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    LinearProgressIndicator(
                        progress = { (currentIndex + 1).toFloat() / vocabList.size.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )

                    ArabicScriptCard(
                        arabicText = displayWord,
                        persianTranslation = item.persianMeaning,
                        sizeSp = 36f,
                        textScale = textScale,
                        onPlayAudio = {
                            val spoke = onSpeakArabic(item.arabicVocalized, item.audioAssetPath)
                            audioNote = if (spoke) null else "تلفظ آفلاین آماده است؛ در صورت نبود صدای عربی در دستگاه، متنِ اعراب‌گذاری‌شده را بخوانید: ${item.arabicVocalized}"
                        }
                    )

                    if (audioNote != null) {
                        Text(
                            text = audioNote!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    if (item.exampleArabic.isNotBlank()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "مثال در جمله:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = item.exampleArabic,
                                    style = arabicScriptStyle(sizeSp = 22f, scale = textScale)
                                )
                                Text(
                                    text = item.examplePersian,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                AudioPlayPill(
                                    label = "شنیدن جمله مثال",
                                    onClick = { onSpeakArabic(item.exampleArabic, "") }
                                )
                            }
                        }
                    }

                    fun advanceOrFinish() {
                        if (currentIndex < vocabList.lastIndex) {
                            currentIndex++
                        } else if (lesson != null) {
                            onMarkLearned(lesson.lessonId, lesson.locationIndex)
                            when {
                                lesson.grammarTopics.isNotEmpty() -> onOpenGrammar(lesson.lessonId)
                                lesson.dialogues.isNotEmpty() || lesson.readingPassages.isNotEmpty() -> onOpenConversation(lesson.lessonId)
                                else -> onProceedToPractice(lesson.lessonId)
                            }
                        }
                    }

                    // Spaced-repetition self-rating buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                lesson?.let { onRecordVocabReview(item.id, it.lessonId, false) }
                                advanceOrFinish()
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.weight(1f).height(52.dp).testTag("vocab_repeat_button")
                        ) {
                            Text("نیاز به تکرار")
                        }
                        RihlaPrimaryButton(
                            text = if (currentIndex < vocabList.lastIndex) "یاد گرفتم، بعدی" else "تکمیل واژگان",
                            onClick = {
                                lesson?.let { onRecordVocabReview(item.id, it.lessonId, true) }
                                advanceOrFinish()
                            },
                            modifier = Modifier.weight(1.3f).testTag("vocab_next_button")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { if (currentIndex > 0) currentIndex-- },
                            enabled = currentIndex > 0,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("vocab_prev_button")
                        ) {
                            Text("واژه قبلی")
                        }
                        if (itemMastery != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "مرور: ${itemMastery.reviewCount} • درست: ${itemMastery.correctCount}",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    if (lesson != null) {
                        if (lesson.grammarTopics.isNotEmpty()) {
                            OutlinedButton(
                                onClick = { onOpenGrammar(lesson.lessonId) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("رفتن به بخش قواعد این درس")
                            }
                        }
                        if (lesson.dialogues.isNotEmpty() || lesson.readingPassages.isNotEmpty()) {
                            OutlinedButton(
                                onClick = { onOpenConversation(lesson.lessonId) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("رفتن به بخش مکالمه و متن")
                            }
                        }
                        OutlinedButton(
                            onClick = { onProceedToPractice(lesson.lessonId) },
                            modifier = Modifier.fillMaxWidth().testTag("vocab_go_practice_button")
                        ) {
                            Text("شروع تمرین مینی‌گیم")
                        }
                    }
                }
            }
        }
    }
}
