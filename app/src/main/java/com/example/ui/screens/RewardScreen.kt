package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LocationType
import com.example.ui.RewardSummary
import com.example.ui.components.GeometricTileBackground
import com.example.ui.components.ManuscriptStarRow
import com.example.ui.components.RihlaPrimaryButton
import com.example.ui.components.RihlaTopBar

@Composable
fun RewardScreen(
    reward: RewardSummary?,
    masteryThreshold: Int,
    onRetryPractice: (String) -> Unit,
    onStartChallenge: (String, Int) -> Unit,
    onBackToWorldMap: () -> Unit
) {
    val location = LocationType.fromIndex(reward?.locationIndex ?: 0)

    Scaffold(
        topBar = {
            RihlaTopBar(
                title = if (reward?.isPracticeOnly == true) "پایان تمرین" else "نتیجه مأموریت و پاداش",
                subtitle = location.persianName,
                onBack = onBackToWorldMap
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            GeometricTileBackground()

            if (reward == null) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("نتیجه‌ای ثبت نشده است.")
                    Spacer(Modifier.height(12.dp))
                    RihlaPrimaryButton(text = "بازگشت به نقشه", onClick = onBackToWorldMap)
                }
            } else {
                val outcome = reward.outcome
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .align(Alignment.Center)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (!reward.isPracticeOnly && outcome.passed) {
                        Image(
                            painter = painterResource(id = R.drawable.img_manuscript_relic),
                            contentDescription = "برگ بازیابی‌شده نسخه گمشده",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(185.dp)
                                .clip(RoundedCornerShape(24.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = when {
                                    reward.isPracticeOnly -> "تمرین با موفقیت انجام شد!"
                                    outcome.passed -> "آفرین! مأموریت با پیروزی کامل شد!"
                                    else -> "تلاش ارزشمندی بود! نزدیک هدف هستی"
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = if (outcome.passed) MaterialTheme.colorScheme.tertiary
                                else MaterialTheme.colorScheme.secondary
                            )

                            ManuscriptStarRow(stars = outcome.starsEarned, starSize = 32.dp)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(
                                        text = "امتیاز: ${outcome.scorePercent}٪",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                    )
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(
                                        text = "+${outcome.xpEarned} XP",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                    )
                                }
                            }

                            if (!reward.isPracticeOnly && outcome.passed) {
                                Text(
                                    text = "پاداش ویژه: ${location.fragmentName} به کلکسیون تو اضافه شد!",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                outcome.unlockedNextLocation?.let { nextLoc ->
                                    Text(
                                        text = "سرزمین جدید باز شد: ${nextLoc.persianName} (${nextLoc.arabicName})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else if (!reward.isPracticeOnly && !outcome.passed) {
                                Text(
                                    text = "برای گشودن سرزمین بعدی به حداقل $masteryThreshold٪ تسلط نیاز است. اشتباهات زیر را مرور کن و بدون نگرانی دوباره امتحان کن؛ امتیاز و دستاوردهای قبلی تو محفوظ مانده‌اند!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (reward.mistakes.isNotEmpty()) {
                        Text(
                            text = "مرور نکات و اشتباهات (${reward.mistakes.size} مورد)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth()
                        )
                        reward.mistakes.forEach { m ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(m.promptPersian, fontWeight = FontWeight.Bold)
                                    Text("پاسخ شما: ${m.chosenAnswer}", color = MaterialTheme.colorScheme.error)
                                    Text("پاسخ درست: ${m.correctAnswer}", color = MaterialTheme.colorScheme.tertiary)
                                    if (m.explanationPersian.isNotBlank()) {
                                        Text(
                                            m.explanationPersian,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (reward.isPracticeOnly && reward.lessonId.isNotBlank()) {
                        RihlaPrimaryButton(
                            text = "ورود به آزمون چالش (${masteryThreshold}٪ برای عبور)",
                            onClick = { onStartChallenge(reward.lessonId, reward.locationIndex) },
                            containerColor = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.fillMaxWidth().testTag("reward_start_challenge_button")
                        )
                    } else if (reward.isPracticeOnly) {
                        RihlaPrimaryButton(
                            text = "مرور دوباره نقاط ضعف",
                            onClick = { onRetryPractice("") },
                            containerColor = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.fillMaxWidth().testTag("reward_retry_smart_button")
                        )
                    } else if (!outcome.passed) {
                        RihlaPrimaryButton(
                            text = "تمرین هدفمند و تلاش دوباره",
                            onClick = { onRetryPractice(reward.lessonId) },
                            modifier = Modifier.fillMaxWidth().testTag("reward_retry_button")
                        )
                    }

                    OutlinedButton(
                        onClick = onBackToWorldMap,
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("reward_world_map_button")
                    ) {
                        Text("بازگشت به نقشه جهان")
                    }
                }
            }
        }
    }
}
