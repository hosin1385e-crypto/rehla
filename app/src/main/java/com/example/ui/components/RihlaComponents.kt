package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.AvailableAvatars
import com.example.ui.theme.arabicScriptStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RihlaTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            titleContentColor = MaterialTheme.colorScheme.onSurface
        ),
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                }
            }
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("top_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "بازگشت"
                    )
                }
            }
        },
        actions = { actions() }
    )
}

@Composable
fun AudioPlayPill(
    label: String = "شنیدن تلفظ",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag("audio_play_button"),
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = "پخش تلفظ عربی",
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun ArabicScriptCard(
    arabicText: String,
    persianTranslation: String? = null,
    sizeSp: Float = 26f,
    textScale: Float = 1.0f,
    onPlayAudio: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = arabicText,
                style = arabicScriptStyle(sizeSp = sizeSp, scale = textScale),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            if (!persianTranslation.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = persianTranslation,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            if (onPlayAudio != null) {
                Spacer(modifier = Modifier.height(14.dp))
                AudioPlayPill(onClick = onPlayAudio)
            }
        }
    }
}

@Composable
fun AvatarBadge(
    avatarId: String,
    badgeSize: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val option = AvailableAvatars.firstOrNull { it.id == avatarId } ?: AvailableAvatars.first()
    val primary = Color(option.primaryColorHex)
    val accent = Color(option.accentColorHex)

    Box(
        modifier = modifier
            .size(badgeSize)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.35f), primary)
                )
            )
            .border(2.5.dp, accent, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val canvasSize = this.size
            val cx = canvasSize.width / 2f
            val cy = canvasSize.height / 2f
            // Cartoon adventurer silhouette: head + scarf/collar + compass star
            drawCircle(
                color = Color(0xFFFFDFC4),
                radius = canvasSize.minDimension * 0.24f,
                center = Offset(cx, cy * 0.72f)
            )
            // Hair / cap arc
            drawArc(
                color = Color(0xFF2B2118),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - canvasSize.minDimension * 0.26f, cy * 0.32f),
                size = androidx.compose.ui.geometry.Size(
                    canvasSize.minDimension * 0.52f,
                    canvasSize.minDimension * 0.34f
                )
            )
            // Shoulders / tunic
            val tunicPath = Path().apply {
                moveTo(cx - canvasSize.minDimension * 0.34f, canvasSize.height * 0.96f)
                quadraticTo(
                    cx, canvasSize.height * 0.58f,
                    cx + canvasSize.minDimension * 0.34f, canvasSize.height * 0.96f
                )
                close()
            }
            drawPath(tunicPath, color = accent)
            // Eyes
            drawCircle(Color(0xFF1A2332), radius = 2.4f, center = Offset(cx - 7f, cy * 0.74f))
            drawCircle(Color(0xFF1A2332), radius = 2.4f, center = Offset(cx + 7f, cy * 0.74f))
        }
    }
}

@Composable
fun ManuscriptStarRow(
    stars: Int,
    maxStars: Int = 3,
    starSize: Dp = 22.dp
) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (i in 1..maxStars) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = if (i <= stars) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                modifier = Modifier.size(starSize)
            )
        }
    }
}

@Composable
fun RihlaPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primary
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(54.dp)
            .minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun GeometricTileBackground(modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
    Canvas(modifier = modifier.fillMaxSize()) {
        val step = 72.dp.toPx()
        var x = 0f
        while (x < size.width + step) {
            var y = 0f
            while (y < size.height + step) {
                drawCircle(
                    color = lineColor,
                    radius = step * 0.36f,
                    center = Offset(x, y),
                    style = Stroke(width = 1.5f)
                )
                y += step
            }
            x += step
        }
    }
}
