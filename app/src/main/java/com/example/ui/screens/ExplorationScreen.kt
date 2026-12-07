package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.local.LessonProgressEntity
import com.example.data.model.AvailableAvatars
import com.example.data.model.LessonData
import com.example.data.model.LocationType
import com.example.ui.components.AudioPlayPill
import com.example.ui.components.AvatarBadge
import com.example.ui.theme.arabicScriptStyle
import kotlinx.coroutines.delay
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private data class DiscoveredClue(
    val title: String,
    val arabicText: String,
    val persianText: String
)

@Composable
fun ExplorationScreen(
    locationIndex: Int,
    lesson: LessonData?,
    progress: LessonProgressEntity?,
    avatarId: String,
    nickname: String,
    animationsEnabled: Boolean,
    onBack: () -> Unit,
    onStageExplored: (String, Int) -> Unit,
    onDiscoverClue: (Int) -> Unit,
    onPlayStep: () -> Unit,
    onSpeakArabic: (String) -> Unit,
    onOpenMissionHub: () -> Unit,
    onOpenLearn: (String) -> Unit,
    onOpenPractice: (String) -> Unit,
    onOpenChallenge: (String) -> Unit
) {
    val location = LocationType.fromIndex(locationIndex)
    val avatarOption = AvailableAvatars.firstOrNull { it.id == avatarId } ?: AvailableAvatars.first()

    LaunchedEffect(lesson?.lessonId) {
        if (lesson != null) {
            onStageExplored(lesson.lessonId, locationIndex)
        }
    }

    // 2.5D World coordinates (0..WORLD_WIDTH, 0..WORLD_HEIGHT)
    var playerX by remember { mutableFloatStateOf(0.70f) }
    var playerY by remember { mutableFloatStateOf(0.96f) }
    var camX by remember { mutableFloatStateOf(0.70f) }
    var camY by remember { mutableFloatStateOf(0.76f) }
    var walkTarget by remember { mutableStateOf<Offset?>(null) }

    var joyVecX by remember { mutableFloatStateOf(0f) }
    var joyVecY by remember { mutableFloatStateOf(0f) }
    var walkPhase by remember { mutableFloatStateOf(0f) }
    var facingRight by remember { mutableStateOf(true) }
    var isCurrentlyMoving by remember { mutableStateOf(false) }

    var clue1Collected by remember { mutableStateOf(false) }
    var clue2Collected by remember { mutableStateOf(false) }
    var npcGreeted by remember { mutableStateOf(false) }
    var activeNpcTurn by remember { mutableIntStateOf(-1) } // -1 = closed, 0 = greeting + choices, 1 = mission clue
    var npcFeedback by remember { mutableStateOf<String?>(null) }
    var discoveredClueCard by remember { mutableStateOf<DiscoveredClue?>(null) }
    var gateReminderText by remember { mutableStateOf<String?>(null) }
    var pulseTime by remember { mutableFloatStateOf(0f) }
    val dustParticles = remember { mutableStateListOf<DustParticle>() }

    val interactables = remember(locationIndex, clue1Collected, clue2Collected) {
        buildList {
            add(WorldInteractable(WorldTargetType.NPC, 0.32f, 0.72f, "گفتگو با ${location.npcName}", location.npcName, Color(0xFF0EA5E9)))
            add(WorldInteractable(WorldTargetType.LEARN_STATION, 1.06f, 0.68f, "ایستگاه یادگیری", "ایستگاه یادگیری", Color(0xFFF59E0B)))
            add(WorldInteractable(WorldTargetType.PRACTICE_STATION, 0.36f, 0.40f, "محراب تمرین", "محراب تمرین", Color(0xFF10B981)))
            add(WorldInteractable(WorldTargetType.CHALLENGE_GATE, 1.04f, 0.34f, "دروازه مأموریت", "دروازه چالش", Color(0xFFEC4899)))
            if (!clue1Collected) {
                add(WorldInteractable(WorldTargetType.SCROLL_CLUE_1, 0.70f, 0.58f, "کشف طومار دانایی ۱", "طومار سرنخ ۱", Color(0xFFFACC15)))
            }
            if (!clue2Collected) {
                add(WorldInteractable(WorldTargetType.SCROLL_CLUE_2, 1.18f, 0.90f, "کشف طومار دانایی ۲", "طومار سرنخ ۲", Color(0xFFFBBF24)))
            }
        }
    }

    val hasNoStudySections = lesson != null &&
        lesson.vocabulary.isEmpty() &&
        lesson.grammarTopics.isEmpty() &&
        lesson.dialogues.isEmpty() &&
        lesson.readingPassages.isEmpty()
    val learnedDone = progress?.stageLearned == true || hasNoStudySections
    val practicedDone = progress?.stagePracticed == true

    // Active quest target guiding the student
    val activeObjectiveType = when {
        !npcGreeted && !learnedDone -> WorldTargetType.NPC
        !learnedDone -> WorldTargetType.LEARN_STATION
        !practicedDone -> WorldTargetType.PRACTICE_STATION
        else -> WorldTargetType.CHALLENGE_GATE
    }

    val activeObjectiveHint = when (activeObjectiveType) {
        WorldTargetType.NPC -> "با ${location.npcName} گفتگو کن و مأموریت را دریافت کن"
        WorldTargetType.LEARN_STATION -> "به ایستگاه یادگیری برو و درس را بیاموز"
        WorldTargetType.PRACTICE_STATION -> "در محراب تمرین مهارتت را تقویت کن"
        else -> "به دروازه مأموریت برو و برگ نسخه را فتح کن!"
    }

    val sceneCache = remember { SceneDrawCache() }
    val sortedInteractables = remember(interactables) { interactables.sortedBy { it.worldY } }

    // 60fps simulation loop: joystick + tap-to-walk + smooth camera + dust particles
    LaunchedEffect(animationsEnabled) {
        var stepTimer = 0f
        var dustTimer = 0f
        while (true) {
            val isIdle = !animationsEnabled && !isCurrentlyMoving && walkTarget == null && dustParticles.isEmpty()
            delay(if (isIdle) 120L else 16L)
            if (animationsEnabled) {
                pulseTime += 0.055f
            }

            var vx = joyVecX
            var vy = joyVecY
            val joyMag = hypot(vx, vy)
            if (joyMag > 0.08f) {
                walkTarget = null
            } else {
                walkTarget?.let { target ->
                    val dx = target.x - playerX
                    val dy = target.y - playerY
                    val d = hypot(dx, dy)
                    if (d < 0.025f) {
                        walkTarget = null
                        vx = 0f
                        vy = 0f
                    } else {
                        vx = dx / d
                        vy = dy / d
                    }
                }
            }

            val moveMag = hypot(vx, vy)
            isCurrentlyMoving = moveMag > 0.08f
            if (isCurrentlyMoving) {
                val speed = 0.0072f
                playerX = (playerX + vx * speed).coerceIn(0.10f, WorldBounds.WORLD_WIDTH - 0.10f)
                playerY = (playerY + vy * speed).coerceIn(0.24f, WorldBounds.WORLD_HEIGHT - 0.08f)
                if (vx > 0.05f) facingRight = true else if (vx < -0.05f) facingRight = false
                walkPhase += 0.27f
                stepTimer += 0.016f
                dustTimer += 0.016f
                if (stepTimer > 0.30f) {
                    stepTimer = 0f
                    onPlayStep()
                }
                if (dustTimer > 0.14f && animationsEnabled) {
                    dustTimer = 0f
                    if (dustParticles.size >= 16) {
                        dustParticles.removeAt(0)
                    }
                    dustParticles.add(DustParticle(playerX, playerY + 0.02f, 1f))
                }
            }

            // Smooth camera follow
            val targetCamX = playerX.coerceIn(0.44f, WorldBounds.WORLD_WIDTH - 0.44f)
            val targetCamY = playerY.coerceIn(0.44f, WorldBounds.WORLD_HEIGHT - 0.44f)
            camX += (targetCamX - camX) * 0.10f
            camY += (targetCamY - camY) * 0.10f

            // Update dust particles
            for (i in dustParticles.lastIndex downTo 0) {
                val nextLife = dustParticles[i].life - 0.045f
                if (nextLife <= 0f) dustParticles.removeAt(i)
                else dustParticles[i] = dustParticles[i].copy(life = nextLife)
            }
        }
    }

    val nearest = remember(playerX, playerY, interactables) {
        var best: WorldInteractable? = null
        var bestDist = 0.21f
        for (item in interactables) {
            val dist = hypot(item.worldX - playerX, item.worldY - playerY)
            if (dist < bestDist) {
                bestDist = dist
                best = item
            }
        }
        best
    }

    fun triggerInteraction(target: WorldInteractable) {
        val lId = lesson?.lessonId ?: return
        when (target.type) {
            WorldTargetType.NPC -> {
                onSpeakArabic(location.arabicName)
                npcFeedback = null
                activeNpcTurn = 0
            }
            WorldTargetType.LEARN_STATION -> onOpenLearn(lId)
            WorldTargetType.PRACTICE_STATION -> {
                if (learnedDone) onOpenPractice(lId)
                else gateReminderText = "ابتدا به «ایستگاه یادگیری» برو و درس این سرزمین را مرور کن تا محراب تمرین فعال شود!"
            }
            WorldTargetType.CHALLENGE_GATE -> {
                when {
                    !learnedDone -> gateReminderText = "قبل از چالش، ابتدا در «ایستگاه یادگیری» مطالب درس را بیاموز."
                    !practicedDone -> gateReminderText = "آفرین! حالا یک بار در «محراب تمرین» آماده شو، سپس دروازه مأموریت باز می‌شود."
                    else -> onOpenChallenge(lId)
                }
            }
            WorldTargetType.SCROLL_CLUE_1 -> {
                clue1Collected = true
                onDiscoverClue(10)
                val firstVocab = lesson.vocabulary.firstOrNull()
                discoveredClueCard = if (firstVocab != null) {
                    onSpeakArabic(firstVocab.arabicVocalized)
                    DiscoveredClue(
                        title = "طومار واژه کشف شد! (+۱۰ XP)",
                        arabicText = firstVocab.arabicVocalized,
                        persianText = "${firstVocab.persianMeaning} — مثال: ${firstVocab.exampleArabic}"
                    )
                } else {
                    onSpeakArabic(location.arabicName)
                    DiscoveredClue(
                        title = "طومار دانایی کشف شد! (+۱۰ XP)",
                        arabicText = location.arabicName,
                        persianText = "نام عربی این سرزمین: ${location.persianName}"
                    )
                }
            }
            WorldTargetType.SCROLL_CLUE_2 -> {
                clue2Collected = true
                onDiscoverClue(10)
                val grammar = lesson.grammarTopics.firstOrNull()
                val secondVocab = lesson.vocabulary.getOrNull(1)
                discoveredClueCard = when {
                    grammar != null -> {
                        val ex = grammar.arabicExamples.firstOrNull() ?: location.arabicName
                        onSpeakArabic(ex)
                        DiscoveredClue(
                            title = "طومار دستور کشف شد! (+۱۰ XP)",
                            arabicText = grammar.ruleSummary.ifBlank { ex },
                            persianText = "${grammar.title}: ${grammar.persianExplanation}"
                        )
                    }
                    secondVocab != null -> {
                        onSpeakArabic(secondVocab.arabicVocalized)
                        DiscoveredClue(
                            title = "طومار واژه کشف شد! (+۱۰ XP)",
                            arabicText = secondVocab.arabicVocalized,
                            persianText = secondVocab.persianMeaning
                        )
                    }
                    else -> {
                        onSpeakArabic("العِلْمُ نُورٌ")
                        DiscoveredClue(
                            title = "طومار حکمت کشف شد! (+۱۰ XP)",
                            arabicText = "اَلْعِلْمُ نُورٌ",
                            persianText = "دانش روشنایی راه کاوشگر است."
                        )
                    }
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val screenW = with(density) { maxWidth.toPx() }
        val screenH = with(density) { maxHeight.toPx() }
        val labelHalfWPx = with(density) { 44.dp.toPx() }
        val labelOffsetYPx = with(density) { 78.dp.toPx() }
        val minMarginPx = with(density) { 12.dp.toPx() }
        val topHudSafePx = with(density) { 124.dp.toPx() }
        val bottomControlSafePx = with(density) { 130.dp.toPx() }

        // 2.5D Interactive Canvas World
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(camX, camY) {
                    detectTapGestures { offset ->
                        val worldTarget = screenToWorld(offset.x, offset.y, camX, camY, size.width.toFloat(), size.height.toFloat())
                        walkTarget = worldTarget
                        facingRight = worldTarget.x >= playerX
                        onPlayStep()
                    }
                }
        ) {
            drawLocationBackdropAndArchitecture(locationIndex, camX, camY, pulseTime, animationsEnabled, sceneCache)

            // Draw tap-to-walk target ring
            walkTarget?.let { target ->
                val tp = projectToScreen(target.x, target.y, camX, camY, size.width, size.height)
                drawOval(
                    color = Color(0xCCFDE047),
                    topLeft = Offset(tp.x - 22f, tp.y - 9f),
                    size = Size(44f, 18f),
                    style = Stroke(3f)
                )
            }

            // Draw dust particles
            for (d in dustParticles) {
                val dp = projectToScreen(d.worldX, d.worldY, camX, camY, size.width, size.height)
                drawCircle(
                    color = Color(0x88FFFBEB).copy(alpha = d.life * 0.6f),
                    radius = (1f - d.life) * 14f + 4f,
                    center = dp
                )
            }

            // Depth-sort stations + player by worldY so character can walk in front of and behind props!
            var playerDrawn = false

            for (item in sortedInteractables) {
                if (!playerDrawn && playerY < item.worldY) {
                    val pScreen = projectToScreen(playerX, playerY, camX, camY, size.width, size.height)
                    drawCartoonPlayer(pScreen, avatarOption, isCurrentlyMoving, walkPhase, facingRight, animationsEnabled, sceneCache)
                    playerDrawn = true
                }
                val sp = projectToScreen(item.worldX, item.worldY, camX, camY, size.width, size.height)
                val done = when (item.type) {
                    WorldTargetType.NPC -> npcGreeted
                    WorldTargetType.LEARN_STATION -> learnedDone
                    WorldTargetType.PRACTICE_STATION -> practicedDone
                    WorldTargetType.CHALLENGE_GATE -> progress?.fragmentCollected == true
                    else -> false
                }
                drawWorldInteractable(
                    item = item,
                    screenPos = sp,
                    isCompleted = done,
                    isGateReady = learnedDone && practicedDone,
                    isActiveObjective = item.type == activeObjectiveType,
                    pulseTime = pulseTime,
                    animationsEnabled = animationsEnabled,
                    cache = sceneCache
                )
            }
            if (!playerDrawn) {
                val pScreen = projectToScreen(playerX, playerY, camX, camY, size.width, size.height)
                drawCartoonPlayer(pScreen, avatarOption, isCurrentlyMoving, walkPhase, facingRight, animationsEnabled, sceneCache)
            }
        }

        // Dynamic Projected Floating Station Labels (density-independent & clamped)
        interactables.forEach { item ->
            val sp = projectToScreen(item.worldX, item.worldY, camX, camY, screenW, screenH)
            if (sp.x in minMarginPx..(screenW - minMarginPx) && sp.y in topHudSafePx..(screenH - bottomControlSafePx)) {
                val isGoal = item.type == activeObjectiveType
                val clampedX = (sp.x - labelHalfWPx).coerceIn(minMarginPx, (screenW - labelHalfWPx * 2f - minMarginPx).coerceAtLeast(minMarginPx))
                val clampedY = (sp.y - labelOffsetYPx).coerceIn(topHudSafePx, (screenH - bottomControlSafePx).coerceAtLeast(topHudSafePx))
                Surface(
                    color = if (isGoal) Color(0xEB92400E) else Color(0xCC0E1B2A),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .offset { IntOffset(clampedX.roundToInt(), clampedY.roundToInt()) }
                        .clickable {
                            walkTarget = Offset(item.worldX, item.worldY + 0.08f)
                            if (hypot(item.worldX - playerX, item.worldY - playerY) < 0.22f) {
                                triggerInteraction(item)
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isGoal) {
                            Icon(Icons.Filled.Explore, contentDescription = null, tint = Color(0xFFFDE047), modifier = Modifier.size(13.dp))
                        }
                        Text(
                            text = item.shortTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Top HUD: Back, Location Info, Active Quest Banner, Minimap Radar, Quick Station Chips
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xDC0E1B2A),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("explore_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت به نقشه", tint = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = location.persianName,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$nickname • $activeObjectiveHint",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFBBF24),
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                // Mini-Map Radar
                Surface(
                    color = Color(0xD80E1B2A),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .size(58.dp)
                        .border(1.5.dp, Color(0x88FBBF24), RoundedCornerShape(14.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                        interactables.forEach { item ->
                            val mx = (item.worldX / WorldBounds.WORLD_WIDTH) * size.width
                            val my = (item.worldY / WorldBounds.WORLD_HEIGHT) * size.height
                            drawCircle(item.color, radius = 3.5f, center = Offset(mx, my))
                        }
                        val pmx = (playerX / WorldBounds.WORLD_WIDTH) * size.width
                        val pmy = (playerY / WorldBounds.WORLD_HEIGHT) * size.height
                        drawCircle(Color.White, radius = 4.5f, center = Offset(pmx, pmy))
                    }
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    color = MaterialTheme.colorScheme.secondary,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenMissionHub)
                        .minimumInteractiveComponentSize()
                        .testTag("explore_mission_hub_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Text("مأموریت", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }

            // Stage Progress Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QuickStationChip(
                    label = "۱. استاد",
                    done = npcGreeted,
                    icon = Icons.Filled.Forum,
                    onClick = { triggerInteraction(interactables.first { it.type == WorldTargetType.NPC }) },
                    modifier = Modifier.weight(1f).testTag("station_chip_npc")
                )
                QuickStationChip(
                    label = "۲. یادگیری",
                    done = learnedDone,
                    icon = Icons.Filled.AutoStories,
                    onClick = { triggerInteraction(interactables.first { it.type == WorldTargetType.LEARN_STATION }) },
                    modifier = Modifier.weight(1f).testTag("station_chip_learn")
                )
                QuickStationChip(
                    label = "۳. تمرین",
                    done = practicedDone,
                    icon = Icons.Filled.Extension,
                    onClick = { triggerInteraction(interactables.first { it.type == WorldTargetType.PRACTICE_STATION }) },
                    modifier = Modifier.weight(1f).testTag("station_chip_practice")
                )
                QuickStationChip(
                    label = "۴. چالش",
                    done = progress?.fragmentCollected == true,
                    icon = Icons.Filled.EmojiEvents,
                    onClick = { triggerInteraction(interactables.first { it.type == WorldTargetType.CHALLENGE_GATE }) },
                    modifier = Modifier.weight(1f).testTag("station_chip_challenge")
                )
            }
        }

        // Bottom Controls: Left Virtual Joystick + Right Contextual Action Button
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                VirtualJoystick(
                    onVectorChanged = { vx, vy ->
                        joyVecX = vx
                        joyVecY = vy
                    },
                    modifier = Modifier.testTag("virtual_joystick")
                )

                AnimatedVisibility(visible = nearest != null && activeNpcTurn < 0) {
                    nearest?.let { target ->
                        Surface(
                            color = target.color,
                            shape = RoundedCornerShape(22.dp),
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { triggerInteraction(target) }
                                .minimumInteractiveComponentSize()
                                .testTag("contextual_interact_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.TouchApp, contentDescription = null, tint = Color.White)
                                Text(
                                    text = target.labelPersian,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Multi-Turn Interactive RPG NPC Dialogue Overlay
        AnimatedVisibility(
            visible = activeNpcTurn >= 0,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AvatarBadge(avatarId = "scribe_gold", badgeSize = 48.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(location.npcName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(location.npcTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        AudioPlayPill(
                            label = "شنیدن",
                            onClick = { onSpeakArabic("أَهْلاً بِكَ فِي ${location.arabicName}") }
                        )
                    }

                    if (activeNpcTurn == 0) {
                        Text(
                            text = "«أَهْلاً وَسَهْلاً يَا $nickname! كَيْفَ حَالُكَ؟»",
                            style = arabicScriptStyle(sizeSp = 21f),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "به ${location.persianName} خوش آمدی! پیش از ورود به ایستگاه یادگیری، با کدام عبارت عربی پاسخ می‌دهی؟",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        npcFeedback?.let { fb ->
                            Text(fb, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    npcGreeted = true
                                    onSpeakArabic("أَنَا بِخَيْرٍ، شُكْراً")
                                    activeNpcTurn = 1
                                },
                                modifier = Modifier.weight(1f).testTag("npc_reply_correct")
                            ) {
                                Text("أَنَا بِخَيْرٍ، شُكْراً")
                            }
                            OutlinedButton(
                                onClick = {
                                    npcFeedback = "دقت کن! برای پاسخ به «کَیْفَ حَالُكَ؟» از «أَنَا بِخَيْرٍ، شُكْراً» استفاده می‌کنیم."
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("إِلَى اللِّقَاءِ")
                            }
                        }
                    } else {
                        Text(
                            text = "آفرین! پاسخ بسیار مؤدبانه و فصیحی بود. برای به دست آوردن «${location.fragmentName}»، ابتدا طومارهای پنهان محیط را جمع‌آوری کن و درس «${lesson?.lessonTitle ?: location.domainPersian}» را در ایستگاه یادگیری بیاموز.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { activeNpcTurn = -1 },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("کاوش در محیط")
                            }
                            Button(
                                onClick = {
                                    activeNpcTurn = -1
                                    lesson?.lessonId?.let { onOpenLearn(it) }
                                },
                                modifier = Modifier.weight(1.3f).testTag("npc_go_learn_button")
                            ) {
                                Text("ورود به ایستگاه یادگیری")
                            }
                        }
                    }
                }
            }
        }
    }

    // In-World Collectible Scroll Discovery Modal
    discoveredClueCard?.let { clue ->
        AlertDialog(
            onDismissRequest = { discoveredClueCard = null },
            icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary) },
            title = { Text(clue.title, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = clue.arabicText,
                        style = arabicScriptStyle(sizeSp = 24f),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(clue.persianText, style = MaterialTheme.typography.bodyMedium)
                    AudioPlayPill(
                        label = "پخش تلفظ طومار",
                        onClick = { onSpeakArabic(clue.arabicText) }
                    )
                }
            },
            confirmButton = {
                Button(onClick = { discoveredClueCard = null }) {
                    Text("ذخیره در دفترچه سفر")
                }
            }
        )
    }

    // Gate Prerequisite Reminder Modal
    gateReminderText?.let { msg ->
        AlertDialog(
            onDismissRequest = { gateReminderText = null },
            title = { Text("راهنمای کاوشگر", fontWeight = FontWeight.Bold) },
            text = { Text(msg) },
            confirmButton = {
                Button(onClick = { gateReminderText = null }) {
                    Text("متوجه شدم")
                }
            }
        )
    }
}

@Composable
private fun QuickStationChip(
    label: String,
    done: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (done) Color(0xE60F8B6D) else Color(0xCC0E1B2A),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
        }
    }
}

@Composable
private fun VirtualJoystick(
    onVectorChanged: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val outerRadiusPx = 110f
    var knobOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .size(116.dp)
            .clip(CircleShape)
            .background(Color(0x550E1B2A))
            .border(2.dp, Color(0x99FBBF24), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onVectorChanged(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onVectorChanged(0f, 0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val next = knobOffset + dragAmount
                        val dist = hypot(next.x, next.y)
                        val clamped = if (dist > outerRadiusPx) {
                            val angle = atan2(next.y, next.x)
                            Offset(cos(angle) * outerRadiusPx, sin(angle) * outerRadiusPx)
                        } else {
                            next
                        }
                        knobOffset = clamped
                        onVectorChanged(clamped.x / outerRadiusPx, clamped.y / outerRadiusPx)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(knobOffset.x.roundToInt(), knobOffset.y.roundToInt()) }
                .size(46.dp)
                .clip(CircleShape)
                .background(Color(0xE6F59E0B))
                .border(2.dp, Color.White, CircleShape)
        )
    }
}
