package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettings
import com.example.ui.components.GeometricTileBackground
import com.example.ui.components.RihlaTopBar
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onSfxVolumeChange: (Float) -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onTextScaleChange: (Float) -> Unit,
    onAnimationsChange: (Boolean) -> Unit,
    onDifficultyChange: (Int) -> Unit,
    onMasteryThresholdChange: (Int) -> Unit,
    onShowHarakatChange: (Boolean) -> Unit,
    onThemeModeChange: (String) -> Unit,
    onOpenContentManager: () -> Unit
) {
    Scaffold(
        topBar = {
            RihlaTopBar(
                title = "تنظیمات بازی و آموزش",
                subtitle = "شخصی‌سازی صدا، متن و دشواری",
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
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("تنظیمات صدا", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("صدای جلوه‌ها و تلفظ (${(settings.sfxVolume * 100).roundToInt()}٪)")
                        Slider(
                            value = settings.sfxVolume,
                            onValueChange = onSfxVolumeChange,
                            modifier = Modifier.testTag("settings_sfx_slider")
                        )
                        Text("حجم موسیقی زمینه (${(settings.musicVolume * 100).roundToInt()}٪)")
                        Slider(
                            value = settings.musicVolume,
                            onValueChange = onMusicVolumeChange,
                            modifier = Modifier.testTag("settings_music_slider")
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("نمایش و خوانایی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("اندازه متن (${(settings.textScale * 100).roundToInt()}٪)")
                        Slider(
                            value = settings.textScale,
                            onValueChange = onTextScaleChange,
                            valueRange = 0.85f..1.35f,
                            modifier = Modifier.testTag("settings_text_scale_slider")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("نمایش پیش‌فرض اعراب (تَشْکِیل)")
                            Switch(
                                checked = settings.showHarakat,
                                onCheckedChange = onShowHarakatChange,
                                modifier = Modifier.testTag("settings_harakat_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("انیمیشن‌های محیط سه‌بعدی")
                            Switch(
                                checked = settings.animationsEnabled,
                                onCheckedChange = onAnimationsChange,
                                modifier = Modifier.testTag("settings_animations_switch")
                            )
                        }

                        Text("حالت رنگ (تم):", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("SYSTEM" to "خودکار", "LIGHT" to "روشن", "DARK" to "تیره").forEach { (key, label) ->
                                FilterChip(
                                    selected = settings.themeMode == key,
                                    onClick = { onThemeModeChange(key) },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("تنظیمات آموزشی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("سطح دشواری تمرین‌ها:")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1 to "آسان", 2 to "استاندارد", 3 to "پیشرفته").forEach { (lvl, label) ->
                                FilterChip(
                                    selected = settings.difficultyLevel == lvl,
                                    onClick = { onDifficultyChange(lvl) },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Text("حد نصاب تسلط برای گشودن مرحله بعد: ${settings.masteryThresholdPercent}٪")
                        Slider(
                            value = settings.masteryThresholdPercent.toFloat(),
                            onValueChange = { onMasteryThresholdChange(it.roundToInt()) },
                            valueRange = 60f..95f,
                            steps = 6,
                            modifier = Modifier.testTag("settings_mastery_slider")
                        )
                    }
                }

                OutlinedButton(
                    onClick = onOpenContentManager,
                    modifier = Modifier.fillMaxWidth().testTag("settings_open_content_button")
                ) {
                    Text("مدیریت محتوای JSON و پشتیبان‌گیری محلی")
                }
            }
        }
    }
}
