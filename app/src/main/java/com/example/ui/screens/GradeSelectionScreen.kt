package com.example.ui.screens

import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.LessonProgressEntity
import com.example.data.model.LocationType
import com.example.ui.components.GeometricTileBackground
import com.example.ui.components.RihlaTopBar
import com.example.ui.theme.arabicScriptStyle

@Composable
fun GradeSelectionScreen(
    currentGrade: Int,
    allProgress: List<LessonProgressEntity>,
    onBack: (() -> Unit)?,
    onSelectGrade: (Int) -> Unit
) {
    val grades = listOf(
        Triple(7, "پایه هفتم متوسطه اول", "الصَّفُّ السَّابِعُ") to "آشنایی، واژگان پایه، اسم اشاره، مفرد و مثنی، احوال‌پرسی و اعداد",
        Triple(8, "پایه هشتم متوسطه اول", "الصَّفُّ الثَّامِنُ") to "فعل ماضی و مضارع، ضمایر متصل، مکالمه خرید، ساعت‌ها و مشاغل",
        Triple(9, "پایه نهم متوسطه اول", "الصَّفُّ التَّاسِعُ") to "فعل امر و نهی، زمان آینده (مستقبل)، ریشه‌شناسی و درک متون ادبی"
    )

    Scaffold(
        topBar = {
            RihlaTopBar(
                title = "انتخاب پایه تحصیلی",
                subtitle = "برنامه درسی عربی متوسطه اول",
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
                Text(
                    text = "کدام پایه را می‌خواهی کاوش کنی؟",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "هر پایه ۶ سرزمین مستقل، درس‌ها، مینی‌گیم‌ها و ۶ برگ نسخه گمشده مخصوص به خود دارد و هر زمان می‌توانی بین پایه‌ها جابه‌جا شوی.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                grades.forEachIndexed { idx, (meta, desc) ->
                    val (gradeId, titleFa, titleAr) = meta
                    val completedCount = allProgress.count { it.gradeId == gradeId && it.fragmentCollected }
                    val total = LocationType.entries.size
                    val ratio = completedCount.toFloat() / total.toFloat()
                    val isSelected = gradeId == currentGrade
                    val icon = when (idx) {
                        0 -> Icons.Filled.MenuBook
                        1 -> Icons.Filled.School
                        else -> Icons.Filled.WorkspacePremium
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.large)
                            .clickable { onSelectGrade(gradeId) }
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                shape = MaterialTheme.shapes.large
                            )
                            .testTag("grade_card_$gradeId"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected)
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = titleFa,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = titleFa,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = titleAr,
                                        style = arabicScriptStyle(sizeSp = 20f),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "پیشرفت برگ‌های نسخه",
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    text = "$completedCount از $total برگ",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(MaterialTheme.shapes.small)
                            )
                        }
                    }
                }
            }
        }
    }
}
