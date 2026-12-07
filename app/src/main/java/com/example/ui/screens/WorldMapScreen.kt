package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LessonProgressEntity
import com.example.data.local.StudentProfileEntity
import com.example.data.local.UnlockedLocationEntity
import com.example.data.model.GradeCurriculum
import com.example.data.model.LocationType
import com.example.ui.components.AvatarBadge
import com.example.ui.components.GeometricTileBackground
import com.example.ui.components.ManuscriptStarRow
import com.example.ui.theme.arabicScriptStyle

@Composable
fun WorldMapScreen(
    profile: StudentProfileEntity?,
    curriculum: GradeCurriculum?,
    lessonProgress: List<LessonProgressEntity>,
    unlockedLocations: List<UnlockedLocationEntity>,
    onEditProfile: () -> Unit,
    onChangeGrade: () -> Unit,
    onEnterLocation: (Int) -> Unit,
    onOpenDashboard: () -> Unit,
    onOpenContentManager: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val gradeId = profile?.currentGrade ?: 7
    val gradeProgress = lessonProgress.filter { it.gradeId == gradeId }
    val collectedFragments = gradeProgress.count { it.fragmentCollected }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        NavigationBarItem(
                            selected = true,
                            onClick = {},
                            icon = { Icon(Icons.Filled.Explore, contentDescription = "نقشه جهان") },
                            label = { Text("نقشه جهان") },
                            modifier = Modifier.testTag("nav_world")
                        )
                        NavigationBarItem(
                            selected = false,
                            onClick = onOpenDashboard,
                            icon = { Icon(Icons.Filled.BarChart, contentDescription = "پیشرفت") },
                            label = { Text("داشبورد") },
                            modifier = Modifier.testTag("nav_dashboard")
                        )
                        NavigationBarItem(
                            selected = false,
                            onClick = onOpenContentManager,
                            icon = { Icon(Icons.Filled.FolderZip, contentDescription = "محتوا") },
                            label = { Text("محتوا") },
                            modifier = Modifier.testTag("nav_content")
                        )
                        NavigationBarItem(
                            selected = false,
                            onClick = onOpenSettings,
                            icon = { Icon(Icons.Filled.Settings, contentDescription = "تنظیمات") },
                            label = { Text("تنظیمات") },
                            modifier = Modifier.testTag("nav_settings")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .testTag("world_navigation_rail")
                    ) {
                        Spacer(Modifier.height(12.dp))
                        NavigationRailItem(
                            selected = true,
                            onClick = {},
                            icon = { Icon(Icons.Filled.Explore, contentDescription = "نقشه جهان") },
                            label = { Text("نقشه") },
                            modifier = Modifier.testTag("nav_world")
                        )
                        NavigationRailItem(
                            selected = false,
                            onClick = onOpenDashboard,
                            icon = { Icon(Icons.Filled.BarChart, contentDescription = "پیشرفت") },
                            label = { Text("داشبورد") },
                            modifier = Modifier.testTag("nav_dashboard")
                        )
                        NavigationRailItem(
                            selected = false,
                            onClick = onOpenContentManager,
                            icon = { Icon(Icons.Filled.FolderZip, contentDescription = "محتوا") },
                            label = { Text("محتوا") },
                            modifier = Modifier.testTag("nav_content")
                        )
                        NavigationRailItem(
                            selected = false,
                            onClick = onOpenSettings,
                            icon = { Icon(Icons.Filled.Settings, contentDescription = "تنظیمات") },
                            label = { Text("تنظیمات") },
                            modifier = Modifier.testTag("nav_settings")
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    GeometricTileBackground()

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                            .align(Alignment.Center),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                // Player & Grade Ribbon
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AvatarBadge(
                                avatarId = profile?.avatarId ?: "scholar_turquoise",
                                badgeSize = 54.dp,
                                modifier = Modifier
                                    .clickable(onClick = onEditProfile)
                                    .testTag("world_avatar_button")
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "سلام، ${profile?.nickname ?: "رهجو"}!",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text("${profile?.xp ?: 0} XP", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text("${profile?.stars ?: 0}", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = Color(0xFFEA580C),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text("${profile?.streakDays ?: 1} روز", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                            AssistChip(
                                onClick = onChangeGrade,
                                label = { Text("پایه $gradeId") },
                                modifier = Modifier.testTag("world_change_grade_chip")
                            )
                        }
                    }
                }

                // Illustrated Adventure World Map Banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(MaterialTheme.shapes.large)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_world_map_bg),
                            contentDescription = "نقشه جهان ماجراجویی رحلة العربية",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0x220E1B2A), Color(0xCC0E1B2A))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "راز نسخه گمشده — ${curriculum?.gradeTitlePersian ?: "پایه $gradeId"}",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "برگ‌های بازیابی‌شده: $collectedFragments از ۶ برگ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFFBBF24)
                            )
                        }
                    }
                }

                // 6 Adventure Locations
                items(LocationType.entries) { loc ->
                    val unlocked = loc.index == 0 ||
                        (unlockedLocations.firstOrNull { it.locationIndex == loc.index }?.isUnlocked == true)
                    val chapter = curriculum?.chapters?.firstOrNull { it.locationIndex == loc.index }
                    val lesson = chapter?.lessons?.firstOrNull()
                    val progress = gradeProgress.firstOrNull { it.locationIndex == loc.index }

                    LocationMapCard(
                        location = loc,
                        lessonTitle = lesson?.lessonTitle ?: loc.domainPersian,
                        storySnippet = chapter?.storyIntroPersian ?: loc.domainPersian,
                        isUnlocked = unlocked,
                        progress = progress,
                        onClick = { if (unlocked) onEnterLocation(loc.index) }
                    )
                }
            }
                }
            }
        }
    }
}

@Composable
private fun LocationMapCard(
    location: LocationType,
    lessonTitle: String,
    storySnippet: String,
    isUnlocked: Boolean,
    progress: LessonProgressEntity?,
    onClick: () -> Unit
) {
    val isCompleted = progress?.fragmentCollected == true
    val cardAlpha = if (isUnlocked) 1f else 0.68f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(cardAlpha)
            .clip(MaterialTheme.shapes.large)
            .clickable(enabled = isUnlocked, onClick = onClick)
            .border(
                width = if (isCompleted) 2.dp else 1.dp,
                color = when {
                    isCompleted -> MaterialTheme.colorScheme.secondary
                    isUnlocked -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                },
                shape = MaterialTheme.shapes.large
            )
            .testTag("location_card_${location.index}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) MaterialTheme.colorScheme.surface
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isCompleted -> MaterialTheme.colorScheme.secondaryContainer
                            isUnlocked -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (!isUnlocked) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "قفل",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "${location.index + 1}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isCompleted) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = location.persianName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = location.arabicName,
                        style = arabicScriptStyle(sizeSp = 17f),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = lessonTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isUnlocked) storySnippet else "برای گشودن این سرزمین، مأموریت قبلی را با موفقیت به پایان برسانید.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
                if (isUnlocked) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ManuscriptStarRow(stars = progress?.starsEarned ?: 0, starSize = 18.dp)
                        Surface(
                            color = if (isCompleted) MaterialTheme.colorScheme.tertiaryContainer
                            else MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = if (isCompleted) MaterialTheme.colorScheme.onTertiaryContainer else Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (isCompleted) "کاوش مجدد" else "ورود به سرزمین",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCompleted) MaterialTheme.colorScheme.onTertiaryContainer else Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
