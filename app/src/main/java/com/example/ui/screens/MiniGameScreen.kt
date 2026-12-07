package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.engine.ArabicEducationalEngine
import com.example.data.engine.MistakeDiagnosis
import com.example.data.model.ExerciseCategory
import com.example.data.model.ExerciseItem
import com.example.data.model.LessonData
import com.example.ui.MistakeDetail
import com.example.ui.components.AudioPlayPill
import com.example.ui.components.GeometricTileBackground
import com.example.ui.components.RihlaPrimaryButton
import com.example.ui.components.RihlaTopBar
import com.example.ui.theme.arabicScriptStyle

private data class QueuedExercise(
    val queueKey: String,
    val exercise: ExerciseItem,
    val isRetryRound: Boolean = false
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MiniGameScreen(
    lesson: LessonData?,
    exercisesOverride: List<ExerciseItem>? = null,
    customTitle: String? = null,
    isAssessmentMode: Boolean,
    difficultyLevel: Int,
    textScale: Float,
    onBack: () -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayWrong: () -> Unit,
    onSpeakArabic: (String, String) -> Boolean,
    onExerciseEvaluated: (ExerciseItem, Boolean) -> Unit = { _, _ -> },
    onFinishSession: (
        correctCount: Int,
        totalCount: Int,
        categoryStats: Map<ExerciseCategory, Pair<Int, Int>>,
        mistakes: List<MistakeDetail>
    ) -> Unit
) {
    val initialExercises = remember(lesson?.lessonId, exercisesOverride, difficultyLevel) {
        val raw = exercisesOverride ?: lesson?.exercises.orEmpty()
        if (raw.isEmpty()) emptyList()
        else {
            when (difficultyLevel) {
                1 -> raw.sortedBy { it.difficulty }
                3 -> raw.sortedByDescending { it.difficulty }
                else -> raw
            }
        }
    }

    val sessionQueue = remember(initialExercises) {
        mutableStateListOf<QueuedExercise>().apply {
            initialExercises.forEach { ex ->
                add(QueuedExercise(queueKey = "orig_${ex.id}", exercise = ex, isRetryRound = false))
            }
        }
    }
    val requeuedIds = remember(initialExercises) { mutableStateListOf<String>() }

    var currentIdx by remember(initialExercises) { mutableIntStateOf(0) }
    var firstTryCorrectCount by remember(initialExercises) { mutableIntStateOf(0) }
    val mistakes = remember(initialExercises) { mutableStateListOf<MistakeDetail>() }
    val categoryStats = remember(initialExercises) {
        mutableStateMapOf<ExerciseCategory, Pair<Int, Int>>()
    }

    var revealedHintsCount by remember { mutableIntStateOf(0) }
    var feedbackVisible by remember { mutableStateOf(false) }
    var lastWasCorrect by remember { mutableStateOf(false) }
    var lastChosenAnswer by remember { mutableStateOf("") }
    var lastCorrectAnswer by remember { mutableStateOf("") }
    var lastExplanation by remember { mutableStateOf("") }
    var lastDiagnosis by remember { mutableStateOf<MistakeDiagnosis?>(null) }
    val scrollState = rememberScrollState()

    androidx.compose.runtime.LaunchedEffect(currentIdx) {
        scrollState.scrollTo(0)
    }

    Scaffold(
        topBar = {
            RihlaTopBar(
                title = customTitle ?: if (isAssessmentMode) "چالش و آزمون مأموریت" else "تمرین تعاملی و مینی‌گیم",
                subtitle = lesson?.lessonTitle ?: if (exercisesOverride != null) "تمرین هدفمند و تقویت مهارت" else null,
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

            if (sessionQueue.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("تمرینی برای این بخش یافت نشد.")
                }
            } else {
                val queued = sessionQueue[currentIdx.coerceIn(0, sessionQueue.lastIndex)]
                val exercise = queued.exercise

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .align(Alignment.Center)
                        .verticalScroll(scrollState)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header Progress
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = categoryLabel(exercise.category),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            if (queued.isRetryRound) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Replay,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        Text(
                                            text = "تکرار برای تثبیت",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = "مرحله ${currentIdx + 1} از ${sessionQueue.size}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    LinearProgressIndicator(
                        progress = { (currentIdx + 1).toFloat() / sessionQueue.size.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )

                    // Prompt Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = exercise.promptPersian,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )

                            if (exercise.category == ExerciseCategory.LISTENING_IDENTIFY) {
                                AudioPlayPill(
                                    label = "پخش فایل صوتی سؤال",
                                    onClick = { onSpeakArabic(exercise.promptArabic, exercise.audioAssetPath) }
                                )
                                Text(
                                    text = "برای بررسی شنیداری، دکمه پخش را بزنید.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else if (exercise.promptArabic.isNotBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = exercise.promptArabic,
                                        style = arabicScriptStyle(sizeSp = 24f, scale = textScale),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }

                            if (!isAssessmentMode && exercise.hints.isNotEmpty() && !feedbackVisible) {
                                val totalHints = exercise.hints.size
                                val hintButtonText = when {
                                    revealedHintsCount == 0 -> "نمایش راهنما (۱ از $totalHints)"
                                    revealedHintsCount < totalHints -> "راهنمای بعدی (${revealedHintsCount + 1} از $totalHints)"
                                    else -> "همه راهنماها نمایش داده شد"
                                }
                                AssistChip(
                                    onClick = {
                                        if (revealedHintsCount < totalHints) {
                                            revealedHintsCount++
                                        }
                                    },
                                    leadingIcon = { Icon(Icons.Filled.Lightbulb, contentDescription = null) },
                                    label = { Text(hintButtonText) },
                                    modifier = Modifier.testTag("minigame_hint_button")
                                )
                                if (revealedHintsCount > 0) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        exercise.hints.take(revealedHintsCount).forEachIndexed { hIdx, hint ->
                                            Text(
                                                text = "راهنمای ${hIdx + 1}: $hint",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.secondary,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Interactive Mechanic Body
                    fun completeStep(isCorrect: Boolean, chosenDesc: String, correctDesc: String) {
                        if (feedbackVisible) return
                        feedbackVisible = true
                        lastWasCorrect = isCorrect
                        lastChosenAnswer = chosenDesc
                        lastCorrectAnswer = correctDesc
                        lastExplanation = exercise.explanationPersian

                        onExerciseEvaluated(exercise, isCorrect)

                        if (!queued.isRetryRound) {
                            val prev = categoryStats[exercise.category] ?: (0 to 0)
                            categoryStats[exercise.category] = (prev.first + if (isCorrect) 1 else 0) to (prev.second + 1)
                        }

                        if (isCorrect) {
                            if (!queued.isRetryRound) {
                                firstTryCorrectCount++
                            }
                            lastDiagnosis = null
                            onPlaySuccess()
                        } else {
                            onPlayWrong()
                            lastDiagnosis = ArabicEducationalEngine.analyzeMistake(exercise, chosenDesc, correctDesc)
                            if (!queued.isRetryRound) {
                                mistakes.add(
                                    MistakeDetail(
                                        promptPersian = exercise.promptPersian,
                                        chosenAnswer = chosenDesc,
                                        correctAnswer = correctDesc,
                                        explanationPersian = exercise.explanationPersian
                                    )
                                )
                            }
                            // In Practice / Skill / Weakness mode, re-queue missed items once at the end for spaced reinforcement
                            if (!isAssessmentMode && exercise.id !in requeuedIds) {
                                requeuedIds.add(exercise.id)
                                sessionQueue.add(
                                    QueuedExercise(
                                        queueKey = "retry_${exercise.id}",
                                        exercise = exercise,
                                        isRetryRound = true
                                    )
                                )
                            }
                        }
                    }

                    when (exercise.category) {
                        ExerciseCategory.VOCAB_MATCH -> {
                            MatchPairsGame(
                                queueKey = queued.queueKey,
                                exercise = exercise,
                                enabled = !feedbackVisible,
                                textScale = textScale,
                                onComplete = { allGood ->
                                    completeStep(
                                        allGood,
                                        if (allGood) "همه جفت‌ها درست" else "برخی جفت‌ها با خطا وصل شدند",
                                        exercise.pairs.joinToString(" | ") { "${it.arabic} = ${it.persian}" }
                                    )
                                }
                            )
                        }

                        ExerciseCategory.VOCAB_MEMORY -> {
                            MemoryCardGame(
                                queueKey = queued.queueKey,
                                exercise = exercise,
                                enabled = !feedbackVisible,
                                onComplete = {
                                    completeStep(
                                        true,
                                        "تمام کارت‌ها پیدا شدند",
                                        exercise.pairs.joinToString(" | ") { "${it.arabic} = ${it.persian}" }
                                    )
                                }
                            )
                        }

                        ExerciseCategory.GRAMMAR_SENTENCE_ORDER,
                        ExerciseCategory.TRANSLATION_FA_TO_AR -> {
                            SentenceOrderGame(
                                queueKey = queued.queueKey,
                                exercise = exercise,
                                enabled = !feedbackVisible,
                                textScale = textScale,
                                onSubmit = { built ->
                                    val expected = exercise.answers
                                    val ok = built == expected
                                    completeStep(ok, built.joinToString(" "), expected.joinToString(" "))
                                }
                            )
                        }

                        else -> {
                            MultipleChoiceGame(
                                queueKey = queued.queueKey,
                                exercise = exercise,
                                enabled = !feedbackVisible,
                                textScale = textScale,
                                onSelect = { chosen ->
                                    val expected = exercise.answers.firstOrNull().orEmpty()
                                    completeStep(chosen == expected, chosen, expected)
                                }
                            )
                        }
                    }

                    // Immediate Feedback, Mistake Analysis & Next Button
                    if (feedbackVisible) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (lastWasCorrect)
                                    MaterialTheme.colorScheme.tertiaryContainer
                                else MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = when {
                                        lastWasCorrect && queued.isRetryRound -> "آفرین! در تکرار مسلط شدی."
                                        lastWasCorrect -> "آفرین! پاسخ کاملاً درست بود."
                                        else -> "تحلیل پاسخ و رفع اشکال:"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                if (!lastWasCorrect) {
                                    Text(
                                        text = "انتخاب شما: $lastChosenAnswer",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    Text(
                                        text = "پاسخ درست: $lastCorrectAnswer",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                    lastDiagnosis?.let { diag ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                                            shape = MaterialTheme.shapes.small,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = diag.titlePersian,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = diag.diagnosticTipPersian,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            }
                                        }
                                    }
                                    if (!isAssessmentMode) {
                                        Text(
                                            text = "این سؤال برای تثبیت یادگیری در انتهای تمرین یک بار دیگر تکرار می‌شود.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }

                                if (lastExplanation.isNotBlank()) {
                                    Text(
                                        text = "توضیح: $lastExplanation",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }

                                val speakableText = exercise.promptArabic.ifBlank {
                                    if (exercise.category == ExerciseCategory.TRANSLATION_FA_TO_AR ||
                                        exercise.category == ExerciseCategory.GRAMMAR_SENTENCE_ORDER
                                    ) exercise.answers.joinToString(" ") else ""
                                }
                                if (speakableText.isNotBlank()) {
                                    AudioPlayPill(
                                        label = "شنیدن تلفظ صحیح عربی",
                                        onClick = { onSpeakArabic(speakableText, exercise.audioAssetPath) }
                                    )
                                }

                                RihlaPrimaryButton(
                                    text = if (currentIdx < sessionQueue.lastIndex) "مرحله بعدی" else "مشاهده نتیجه",
                                    onClick = {
                                        if (currentIdx < sessionQueue.lastIndex) {
                                            currentIdx++
                                            feedbackVisible = false
                                            revealedHintsCount = 0
                                            lastDiagnosis = null
                                        } else {
                                            onFinishSession(
                                                firstTryCorrectCount,
                                                initialExercises.size.coerceAtLeast(1),
                                                categoryStats.toMap(),
                                                mistakes.toList()
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("minigame_next_button")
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
private fun MultipleChoiceGame(
    queueKey: String,
    exercise: ExerciseItem,
    enabled: Boolean,
    textScale: Float,
    onSelect: (String) -> Unit
) {
    val shuffled = remember(queueKey) { exercise.options.shuffled() }
    var chosenOption by remember(queueKey) { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        shuffled.forEachIndexed { idx, opt ->
            val isSelected = chosenOption == opt
            val isCorrect = opt == exercise.answers.firstOrNull()
            val borderColor = when {
                chosenOption == null -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                isCorrect -> MaterialTheme.colorScheme.tertiary
                isSelected -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(enabled = enabled && chosenOption == null) {
                        chosenOption = opt
                        onSelect(opt)
                    }
                    .testTag("choice_option_$idx"),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(2.dp, borderColor),
                color = MaterialTheme.colorScheme.surface
            ) {
                Text(
                    text = opt,
                    style = arabicScriptStyle(sizeSp = 19f, scale = textScale),
                    modifier = Modifier.padding(16.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun MatchPairsGame(
    queueKey: String,
    exercise: ExerciseItem,
    enabled: Boolean,
    textScale: Float,
    onComplete: (Boolean) -> Unit
) {
    val leftWords = remember(queueKey) { exercise.pairs.map { it.arabic }.shuffled() }
    val rightWords = remember(queueKey) { exercise.pairs.map { it.persian }.shuffled() }
    var selectedArabic by remember(queueKey) { mutableStateOf<String?>(null) }
    val matchedPairs = remember(queueKey) { mutableStateMapOf<String, String>() }
    var hadMistake by remember(queueKey) { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "ابتدا یک واژه عربی و سپس معنای فارسی آن را انتخاب کنید (${matchedPairs.size} از ${exercise.pairs.size})",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                leftWords.forEach { ar ->
                    val isMatched = matchedPairs.containsKey(ar)
                    val isSelected = selectedArabic == ar
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(enabled = enabled && !isMatched) {
                                selectedArabic = ar
                            },
                        color = when {
                            isMatched -> MaterialTheme.colorScheme.tertiaryContainer
                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            1.5.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(
                            text = ar,
                            style = arabicScriptStyle(sizeSp = 20f, scale = textScale),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rightWords.forEach { fa ->
                    val isMatched = matchedPairs.containsValue(fa)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(enabled = enabled && !isMatched && selectedArabic != null) {
                                val ar = selectedArabic ?: return@clickable
                                val expectedFa = exercise.pairs.firstOrNull { it.arabic == ar }?.persian
                                if (expectedFa == fa) {
                                    matchedPairs[ar] = fa
                                    selectedArabic = null
                                    if (matchedPairs.size == exercise.pairs.size) {
                                        onComplete(!hadMistake)
                                    }
                                } else {
                                    hadMistake = true
                                    selectedArabic = null
                                }
                            },
                        color = if (isMatched) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(
                            text = fa,
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}

private data class MemoryCardTile(
    val uid: Int,
    val pairIndex: Int,
    val text: String
)

@Composable
private fun MemoryCardGame(
    queueKey: String,
    exercise: ExerciseItem,
    enabled: Boolean,
    onComplete: () -> Unit
) {
    val tiles = remember(queueKey) {
        exercise.pairs.flatMapIndexed { idx, pair ->
            listOf(
                MemoryCardTile(idx * 2, idx, pair.arabic),
                MemoryCardTile(idx * 2 + 1, idx, pair.persian)
            )
        }.shuffled()
    }
    val matchedIndices = remember(queueKey) { mutableStateListOf<Int>() }
    var firstOpenUid by remember(queueKey) { mutableStateOf<Int?>(null) }
    var secondOpenUid by remember(queueKey) { mutableStateOf<Int?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "جفت‌های هم‌معنی را از میان کارت‌ها پیدا کنید (${matchedIndices.size} از ${exercise.pairs.size})",
            style = MaterialTheme.typography.labelLarge
        )
        tiles.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { tile ->
                    val isMatched = tile.pairIndex in matchedIndices
                    val isRevealed = isMatched || tile.uid == firstOpenUid || tile.uid == secondOpenUid
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(74.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(enabled = enabled && !isMatched && tile.uid != firstOpenUid) {
                                when {
                                    firstOpenUid == null -> firstOpenUid = tile.uid
                                    secondOpenUid == null -> {
                                        secondOpenUid = tile.uid
                                        val firstTile = tiles.first { it.uid == firstOpenUid }
                                        if (firstTile.pairIndex == tile.pairIndex) {
                                            matchedIndices.add(tile.pairIndex)
                                            firstOpenUid = null
                                            secondOpenUid = null
                                            if (matchedIndices.size == exercise.pairs.size) {
                                                onComplete()
                                            }
                                        }
                                    }
                                    else -> {
                                        firstOpenUid = tile.uid
                                        secondOpenUid = null
                                    }
                                }
                            },
                        color = when {
                            isMatched -> MaterialTheme.colorScheme.tertiaryContainer
                            isRevealed -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.primary
                        },
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                            if (isRevealed) {
                                Text(
                                    text = tile.text,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                    contentDescription = "کارت پنهان",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceOrderGame(
    queueKey: String,
    exercise: ExerciseItem,
    enabled: Boolean,
    textScale: Float,
    onSubmit: (List<String>) -> Unit
) {
    val scrambled = remember(queueKey) { exercise.options.shuffled() }
    val selectedTokens = remember(queueKey) { mutableStateListOf<String>() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "کلمات را به ترتیب درست انتخاب کنید تا جمله ساخته شود:",
            style = MaterialTheme.typography.labelLarge
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (selectedTokens.isEmpty()) {
                    Text(
                        text = "روی واژه‌های زیر بزنید...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    selectedTokens.forEachIndexed { idx, token ->
                        AssistChip(
                            onClick = { if (enabled) selectedTokens.removeAt(idx) },
                            label = {
                                Text(token, style = arabicScriptStyle(sizeSp = 19f, scale = textScale))
                            }
                        )
                    }
                }
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            scrambled.forEach { token ->
                val alreadyUsed = token in selectedTokens
                OutlinedButton(
                    onClick = { if (enabled && !alreadyUsed) selectedTokens.add(token) },
                    enabled = enabled && !alreadyUsed
                ) {
                    Text(token, style = arabicScriptStyle(sizeSp = 19f, scale = textScale))
                }
            }
        }

        RihlaPrimaryButton(
            text = "بررسی جمله ساخته‌شده",
            onClick = { onSubmit(selectedTokens.toList()) },
            enabled = enabled && selectedTokens.size == exercise.answers.size,
            modifier = Modifier.fillMaxWidth().testTag("sentence_submit_button")
        )
    }
}

private fun categoryLabel(category: ExerciseCategory): String = when (category) {
    ExerciseCategory.VOCAB_MATCH -> "بازی اتصال واژگان"
    ExerciseCategory.VOCAB_MEMORY -> "بازی حافظه کارت‌ها"
    ExerciseCategory.VOCAB_MISSING_LETTERS -> "تکمیل حرف جاافتاده"
    ExerciseCategory.VOCAB_GROUPING -> "دسته‌بندی واژگان"
    ExerciseCategory.GRAMMAR_ROLE -> "شناخت نقش دستوری"
    ExerciseCategory.GRAMMAR_PRONOUN_VERB -> "هماهنگی ضمیر و فعل"
    ExerciseCategory.GRAMMAR_SENTENCE_ORDER -> "چیدن جمله‌ عربی"
    ExerciseCategory.GRAMMAR_NUMBER_FORM -> "مفرد، مثنی و جمع"
    ExerciseCategory.CONVERSATION_RESPONSE -> "پاسخ در مکالمه"
    ExerciseCategory.CONVERSATION_FILL -> "تکمیل گفتگو"
    ExerciseCategory.READING_COMPREHENSION -> "درک مطلب"
    ExerciseCategory.LISTENING_IDENTIFY -> "چالش شنیداری"
    ExerciseCategory.TRANSLATION_AR_TO_FA -> "ترجمه عربی به فارسی"
    ExerciseCategory.TRANSLATION_FA_TO_AR -> "ترجمه فارسی به عربی"
}
