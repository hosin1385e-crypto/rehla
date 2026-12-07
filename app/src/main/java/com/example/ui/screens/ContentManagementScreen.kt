package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.GradeCurriculum
import com.example.ui.components.GeometricTileBackground
import com.example.ui.components.RihlaPrimaryButton
import com.example.ui.components.RihlaTopBar
import kotlinx.coroutines.launch

@Composable
fun ContentManagementScreen(
    curricula: Map<Int, GradeCurriculum>,
    hasCustomImport: (Int) -> Boolean,
    statusBanner: String?,
    onClearBanner: () -> Unit,
    onBack: () -> Unit,
    onImportCurriculumJson: (String) -> Unit,
    onCreateCurriculumTemplateJson: () -> String,
    onRestoreDefaultCurriculum: (Int) -> Unit,
    onCreateBackupJson: suspend () -> String,
    onRestoreBackupJson: (String) -> Unit,
    onResetProgress: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showResetConfirm by remember { mutableStateOf(false) }

    val curriculumPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                it.readText()
            }
            if (text != null) {
                onImportCurriculumJson(text)
            }
        }
    }

    val templateExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val template = onCreateCurriculumTemplateJson()
            context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use {
                it.write(template)
            }
        }
    }

    val backupExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val payload = onCreateBackupJson()
                context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use {
                    it.write(payload)
                }
            }
        }
    }

    val backupImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                it.readText()
            }
            if (text != null) {
                onRestoreBackupJson(text)
            }
        }
    }

    Scaffold(
        topBar = {
            RihlaTopBar(
                title = "مدیریت محتوا و پشتیبان‌گیری",
                subtitle = "بسته‌های آموزشی JSON و ذخیره محلی",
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
                    .widthIn(max = 660.dp)
                    .align(Alignment.Center)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (!statusBanner.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(statusBanner, modifier = Modifier.weight(1f))
                            TextButton(onClick = onClearBanner) { Text("بستن") }
                        }
                    }
                }

                // Curriculum Packs Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "بسته‌های آموزشی آفلاین (JSON)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "می‌توانید فایل JSON محتوای درسی رسمی یا تکمیلی جدید را بدون دست‌خوردن پیشرفت دانش‌آموز وارد کنید.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        listOf(7, 8, 9).forEach { gradeId ->
                            val grade = curricula[gradeId]
                            val lessonCount = grade?.chapters?.sumOf { it.lessons.size } ?: 0
                            val vocabCount = grade?.chapters?.flatMap { it.lessons }?.sumOf { it.vocabulary.size } ?: 0
                            val custom = hasCustomImport(gradeId)

                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "پایه $gradeId ${if (custom) "(بسته سفارشی)" else "(بسته پیش‌فرض)"}",
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "$lessonCount درس • $vocabCount واژه",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                    if (custom) {
                                        TextButton(onClick = { onRestoreDefaultCurriculum(gradeId) }) {
                                            Text("بازگشت به پیش‌فرض")
                                        }
                                    }
                                }
                            }
                        }

                        RihlaPrimaryButton(
                            text = "وارد کردن بسته درسی JSON از حافظه دستگاه",
                            onClick = { curriculumPicker.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier.fillMaxWidth().testTag("import_curriculum_button")
                        )

                        OutlinedButton(
                            onClick = { templateExportLauncher.launch("rihla_curriculum_template.json") },
                            modifier = Modifier.fillMaxWidth().testTag("export_curriculum_template_button")
                        ) {
                            Text("دریافت الگوی ساختار JSON برای ویرایش یا تولید درس")
                        }
                    }
                }

                // Local Backup & Restore Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "پشتیبان‌گیری و بازیابی دستی پیشرفت",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "تمام امتیازها، ستاره‌ها، واژگان مرور شده و برگ‌های نسخه گمشده را در یک فایل JSON ذخیره یا بازیابی کنید.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        RihlaPrimaryButton(
                            text = "ذخیره فایل پشتیبان پیشرفت (JSON)",
                            onClick = {
                                backupExportLauncher.launch("rihla_progress_backup.json")
                            },
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.fillMaxWidth().testTag("export_backup_button")
                        )

                        OutlinedButton(
                            onClick = { backupImportLauncher.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier.fillMaxWidth().testTag("import_backup_button")
                        ) {
                            Text("بازیابی پیشرفت از فایل پشتیبان")
                        }
                    }
                }

                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth().testTag("reset_progress_button")
                ) {
                    Text("پاک کردن پیشرفت محلی و شروع دوباره")
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("بازنشانی پیشرفت", fontWeight = FontWeight.Bold) },
            text = { Text("آیا مطمئن هستید که می‌خواهید تمام پیشرفت محلی، ستاره‌ها و برگ‌های جمع‌آوری‌شده را پاک کنید؟") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("بله، پاک شود")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("انصراف") }
            }
        )
    }
}
