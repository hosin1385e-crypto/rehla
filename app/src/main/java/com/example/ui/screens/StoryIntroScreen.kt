package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.GeometricTileBackground
import com.example.ui.components.RihlaPrimaryButton

private data class StorySlide(
    val title: String,
    val arabicQuote: String,
    val body: String,
    val drawableRes: Int
)

@Composable
fun StoryIntroScreen(
    onContinue: () -> Unit
) {
    val slides = remember {
        listOf(
            StorySlide(
                title = "افسانه نسخه گمشده",
                arabicQuote = "اَلْعِلْمُ كَنْزٌ لَا يَفْنَى",
                body = "در دل سرزمین‌های کهن دانش، نسخه ارزشمندی از زبان عربی به ۶ برگ تقسیم شده و در مکان‌های اسرارآمیز پنهان گشته است.",
                drawableRes = R.drawable.img_hero_manuscript
            ),
            StorySlide(
                title = "اول یاد بگیر، سپس ماجراجویی کن!",
                arabicQuote = "تَعَلَّمْ، ثُمَّ انْطَلِقْ!",
                body = "در هر ایستگاه، ابتدا با استادان سرزمین گفتگو می‌کنی، واژگان و قواعد عربی را می‌آموزی، تمرین می‌کنی و سپس با پیروزی در چالش، برگ تازه را به دست می‌آوری.",
                drawableRes = R.drawable.img_world_map_bg
            ),
            StorySlide(
                title = "همیشه و همه‌جا، کاملاً آفلاین",
                arabicQuote = "مَعاً نَسْتَكْشِفُ الأَسْرَارَ",
                body = "بدون نیاز به اینترنت یا حساب کاربری؛ تمام پیشرفت، امتیازها، ستاره‌ها و دستاوردهای تو به‌صورت امن در دستگاهت ذخیره می‌شود.",
                drawableRes = R.drawable.img_manuscript_relic
            )
        )
    }

    var page by remember { mutableIntStateOf(0) }
    val current = slides[page]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
    ) {
        GeometricTileBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .clip(RoundedCornerShape(26.dp))
                ) {
                    Image(
                        painter = painterResource(id = current.drawableRes),
                        contentDescription = current.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color(0xB80E1B2A))
                                )
                            )
                    )
                    Text(
                        text = current.arabicQuote,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFFBBF24),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = current.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = current.body,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    slides.indices.forEach { idx ->
                        Box(
                            modifier = Modifier
                                .size(width = if (idx == page) 28.dp else 10.dp, height = 10.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx == page) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (page > 0) {
                        OutlinedButton(
                            onClick = { page-- },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("story_prev_button"),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text("قبلی")
                        }
                    } else {
                        OutlinedButton(
                            onClick = onContinue,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("story_skip_button"),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text("رد کردن")
                        }
                    }

                    RihlaPrimaryButton(
                        text = if (page < slides.lastIndex) "ادامه داستان" else "شروع ماجراجویی",
                        onClick = {
                            if (page < slides.lastIndex) page++ else onContinue()
                        },
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("story_next_button")
                    )
                }
            }
        }
    }
}
