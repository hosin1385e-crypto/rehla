package com.example.ui.screens

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.model.AvatarOption
import kotlin.math.cos
import kotlin.math.sin

internal enum class WorldTargetType {
    NPC,
    LEARN_STATION,
    PRACTICE_STATION,
    CHALLENGE_GATE,
    SCROLL_CLUE_1,
    SCROLL_CLUE_2
}

internal data class WorldInteractable(
    val type: WorldTargetType,
    val worldX: Float,
    val worldY: Float,
    val labelPersian: String,
    val shortTitle: String,
    val color: Color
)

internal data class DustParticle(
    val worldX: Float,
    val worldY: Float,
    val life: Float // 1f -> 0f
)

internal object WorldBounds {
    const val WORLD_WIDTH = 1.40f
    const val WORLD_HEIGHT = 1.24f
    const val VIEW_SPAN_X = 0.88f
    const val VIEW_SPAN_Y = 0.88f
}

internal fun projectToScreen(
    worldX: Float,
    worldY: Float,
    camX: Float,
    camY: Float,
    screenWidth: Float,
    screenHeight: Float
): Offset {
    val sx = ((worldX - camX) / WorldBounds.VIEW_SPAN_X + 0.5f) * screenWidth
    val sy = ((worldY - camY) / WorldBounds.VIEW_SPAN_Y + 0.5f) * screenHeight
    return Offset(sx, sy)
}

internal fun screenToWorld(
    screenX: Float,
    screenY: Float,
    camX: Float,
    camY: Float,
    screenWidth: Float,
    screenHeight: Float
): Offset {
    val wx = camX + (screenX / screenWidth - 0.5f) * WorldBounds.VIEW_SPAN_X
    val wy = camY + (screenY / screenHeight - 0.5f) * WorldBounds.VIEW_SPAN_Y
    return Offset(
        wx.coerceIn(0.10f, WorldBounds.WORLD_WIDTH - 0.10f),
        wy.coerceIn(0.24f, WorldBounds.WORLD_HEIGHT - 0.08f)
    )
}

internal class SceneDrawCache(
    val roadPath: Path = Path(),
    val crystalPath: Path = Path(),
    val capePath: Path = Path()
)

private val LIB_SHELF_POSITIONS = arrayOf(Offset(0.18f, 0.34f), Offset(0.70f, 0.32f), Offset(1.22f, 0.42f))
private val LIB_BOOK_COLORS = arrayOf(Color(0xFF0EA5E9), Color(0xFFF59E0B), Color(0xFF10B981), Color(0xFFEF4444))
private val ACADEMY_PILLARS = arrayOf(Offset(0.16f, 0.36f), Offset(0.70f, 0.30f), Offset(1.24f, 0.36f))
private val MARKET_STALLS = arrayOf(Offset(0.18f, 0.42f), Offset(0.72f, 0.30f), Offset(1.20f, 0.44f))
private val GARDEN_PALMS = arrayOf(Offset(0.16f, 0.36f), Offset(1.22f, 0.36f), Offset(0.20f, 0.92f))
private val OBSERVATORY_DOMES = arrayOf(Offset(0.18f, 0.36f), Offset(1.22f, 0.36f))
private val CHAMBER_PILLARS = arrayOf(Offset(0.20f, 0.34f), Offset(1.20f, 0.34f), Offset(0.20f, 0.86f), Offset(1.20f, 0.86f))

private val SKY_PALETTES = arrayOf(
    listOf(Color(0xFF14243D), Color(0xFF284866), Color(0xFFD8B077)),
    listOf(Color(0xFF0E3A4A), Color(0xFF1A6A7A), Color(0xFFE7C697)),
    listOf(Color(0xFF6B2D1F), Color(0xFFB45309), Color(0xFFFDE68A)),
    listOf(Color(0xFF064E3B), Color(0xFF0F766E), Color(0xFFA7F3D0)),
    listOf(Color(0xFF080C24), Color(0xFF1B1947), Color(0xFF312E81)),
    listOf(Color(0xFF2E1065), Color(0xFF78350F), Color(0xFFF59E0B))
)

private val GROUND_GREEN = listOf(Color(0xFF6EE7B7), Color(0xFF047857))
private val GROUND_SLATE = listOf(Color(0xFF334155), Color(0xFF1E293B))
private val GROUND_GOLD = listOf(Color(0xFFF5D08A), Color(0xFFB45309))
private val GROUND_SAND = listOf(Color(0xFFE8CFA0), Color(0xFFC09559))

internal fun DrawScope.drawLocationBackdropAndArchitecture(
    locationIndex: Int,
    camX: Float,
    camY: Float,
    pulseTime: Float,
    animationsEnabled: Boolean,
    cache: SceneDrawCache
) {
    val w = size.width
    val h = size.height
    val horizonScreenY = projectToScreen(0f, 0.22f, camX, camY, w, h).y.coerceIn(h * 0.14f, h * 0.42f)

    val skyPalette = SKY_PALETTES[locationIndex.coerceIn(0, SKY_PALETTES.lastIndex)]

    // 1. Parallax Sky
    drawRect(
        brush = Brush.verticalGradient(skyPalette, startY = 0f, endY = horizonScreenY + 40f),
        size = Size(w, horizonScreenY + 40f)
    )

    val parallaxShiftX = (0.7f - camX) * w * 0.25f

    // Celestial orb or twinkling stars
    if (locationIndex == 4) {
        for (i in 0..22) {
            val sx = ((i * 97 + 40) % 1000) / 1000f * w + parallaxShiftX * 0.4f
            val sy = ((i * 53 + 20) % 1000) / 1000f * (horizonScreenY * 0.85f)
            val tw = if (animationsEnabled) 2.5f + sin(pulseTime * 2f + i) * 1.4f else 3f
            drawCircle(Color(0xFFE0F2FE), radius = tw, center = Offset(sx, sy))
        }
        drawCircle(Color(0xFFFDE68A), radius = w * 0.055f, center = Offset(w * 0.72f + parallaxShiftX, horizonScreenY * 0.45f))
    } else {
        drawCircle(
            color = Color(0x55FDE68A),
            radius = w * 0.13f,
            center = Offset(w * 0.50f + parallaxShiftX, horizonScreenY * 0.48f)
        )
        drawCircle(
            color = Color(0xFFFDE047),
            radius = w * 0.06f,
            center = Offset(w * 0.50f + parallaxShiftX, horizonScreenY * 0.48f)
        )
    }

    // Parallax domes & arches
    for (i in -1..5) {
        val ax = i * (w * 0.26f) + parallaxShiftX * 0.65f
        drawRoundRect(
            color = Color(0x2E0B1524),
            topLeft = Offset(ax, horizonScreenY - h * 0.15f),
            size = Size(w * 0.22f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
        )
    }

    // 2. Perspective Ground Plane
    val groundColors = when (locationIndex) {
        3 -> GROUND_GREEN
        4 -> GROUND_SLATE
        5 -> GROUND_GOLD
        else -> GROUND_SAND
    }
    drawRect(
        brush = Brush.verticalGradient(groundColors, startY = horizonScreenY, endY = h),
        topLeft = Offset(0f, horizonScreenY),
        size = Size(w, h - horizonScreenY)
    )

    // World-anchored stone floor tiles
    val tileColor = if (locationIndex == 4) Color(0x2E93C5FD) else Color(0x243E2723)
    for (gx in 0..14) {
        val wx = gx * 0.10f
        val topPt = projectToScreen(wx, 0.22f, camX, camY, w, h)
        val botPt = projectToScreen(wx, WorldBounds.WORLD_HEIGHT, camX, camY, w, h)
        drawLine(tileColor, topPt, botPt, strokeWidth = 2f)
    }
    for (gy in 2..12) {
        val wy = gy * 0.10f
        val leftPt = projectToScreen(0f, wy, camX, camY, w, h)
        val rightPt = projectToScreen(WorldBounds.WORLD_WIDTH, wy, camX, camY, w, h)
        drawLine(tileColor, leftPt, rightPt, strokeWidth = 2f)
    }

    // Winding adventure stone path in world space (reusing cached Path)
    val pStart = projectToScreen(0.70f, 1.05f, camX, camY, w, h)
    val pNpc = projectToScreen(0.32f, 0.72f, camX, camY, w, h)
    val pLearn = projectToScreen(1.06f, 0.68f, camX, camY, w, h)
    val pPractice = projectToScreen(0.36f, 0.40f, camX, camY, w, h)
    val pGate = projectToScreen(1.04f, 0.34f, camX, camY, w, h)
    val road = cache.roadPath
    road.reset()
    road.moveTo(pStart.x, pStart.y)
    road.quadraticTo(pStart.x - 140f, pNpc.y + 80f, pNpc.x, pNpc.y)
    road.quadraticTo((pNpc.x + pLearn.x) * 0.5f, pNpc.y + 30f, pLearn.x, pLearn.y)
    road.quadraticTo((pLearn.x + pPractice.x) * 0.5f, pPractice.y + 80f, pPractice.x, pPractice.y)
    road.lineTo(pGate.x, pGate.y)
    drawPath(road, color = Color(0x55FFFBEB), style = Stroke(width = 38f))

    // 3. Location-specific 3D Cartoon Environmental Props
    drawLocationProps(locationIndex, camX, camY, w, h, pulseTime, animationsEnabled)
}

private fun DrawScope.drawLocationProps(
    locationIndex: Int,
    camX: Float,
    camY: Float,
    w: Float,
    h: Float,
    pulseTime: Float,
    animationsEnabled: Boolean
) {
    val sway = if (animationsEnabled) sin(pulseTime) * 4f else 0f
    when (locationIndex) {
        0 -> {
            // Ancient Library: Carved bookshelves & floating amber lanterns
            for (wp in LIB_SHELF_POSITIONS) {
                val sp = projectToScreen(wp.x, wp.y, camX, camY, w, h)
                drawOval(Color(0x380E1B2A), Offset(sp.x - 42f, sp.y + 10f), Size(84f, 22f))
                drawRoundRect(Color(0xFF78350F), Offset(sp.x - 38f, sp.y - 78f), Size(76f, 94f), CornerRadius(12f, 12f))
                for (row in 0..2) {
                    for (col in 0..3) {
                        drawRoundRect(
                            color = LIB_BOOK_COLORS[(row + col) % LIB_BOOK_COLORS.size],
                            topLeft = Offset(sp.x - 30f + col * 16f, sp.y - 68f + row * 26f),
                            size = Size(12f, 20f),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                    }
                }
            }
        }
        1 -> {
            // Grammar Academy: Classical sandstone columns
            for (wp in ACADEMY_PILLARS) {
                val sp = projectToScreen(wp.x, wp.y, camX, camY, w, h)
                drawOval(Color(0x380E1B2A), Offset(sp.x - 28f, sp.y + 8f), Size(56f, 18f))
                drawRoundRect(Color(0xFFF5EFE6), Offset(sp.x - 16f, sp.y - 84f), Size(32f, 96f), CornerRadius(8f, 8f))
                drawRoundRect(Color(0xFFD97706), Offset(sp.x - 24f, sp.y - 92f), Size(48f, 16f), CornerRadius(6f, 6f))
            }
        }
        2 -> {
            // Marketplace: Striped bazaar awnings & spice baskets
            for (wp in MARKET_STALLS) {
                val sp = projectToScreen(wp.x, wp.y, camX, camY, w, h)
                drawOval(Color(0x380E1B2A), Offset(sp.x - 46f, sp.y + 8f), Size(92f, 24f))
                drawRoundRect(Color(0xFF92400E), Offset(sp.x - 36f, sp.y - 46f), Size(72f, 56f), CornerRadius(8f, 8f))
                drawRoundRect(Color(0xFFDC2626), Offset(sp.x - 44f, sp.y - 72f), Size(88f, 30f), CornerRadius(14f, 14f))
                drawRoundRect(Color(0xFFFDE68A), Offset(sp.x - 24f, sp.y - 72f), Size(16f, 30f), CornerRadius(4f, 4f))
                drawRoundRect(Color(0xFFFDE68A), Offset(sp.x + 8f, sp.y - 72f), Size(16f, 30f), CornerRadius(4f, 4f))
            }
        }
        3 -> {
            // Mystery Garden: Shimmering center fountain & layered palm trees
            val fp = projectToScreen(0.70f, 0.58f, camX, camY, w, h)
            drawOval(Color(0xFF0E7490), Offset(fp.x - 62f, fp.y - 26f), Size(124f, 54f))
            drawOval(Color(0xFF38BDF8), Offset(fp.x - 48f, fp.y - 18f), Size(96f, 38f))
            drawCircle(Color(0xAAFFFFFF), radius = 10f + sway * 0.5f, center = Offset(fp.x, fp.y - 4f), style = Stroke(3f))

            for (wp in GARDEN_PALMS) {
                val sp = projectToScreen(wp.x, wp.y, camX, camY, w, h)
                drawRoundRect(Color(0xFF78350F), Offset(sp.x - 9f, sp.y - 68f), Size(18f, 76f), CornerRadius(8f, 8f))
                drawCircle(Color(0xFF059669), radius = 34f, center = Offset(sp.x + sway, sp.y - 76f))
                drawCircle(Color(0xFF10B981), radius = 26f, center = Offset(sp.x - 16f + sway, sp.y - 64f))
                drawCircle(Color(0xFF34D399), radius = 24f, center = Offset(sp.x + 18f + sway, sp.y - 64f))
            }
        }
        4 -> {
            // Observatory: Brass astrolabe rings & starry floor compass
            val cp = projectToScreen(0.70f, 0.58f, camX, camY, w, h)
            drawOval(Color(0x55FBBF24), Offset(cp.x - 74f, cp.y - 34f), Size(148f, 68f), style = Stroke(4f))
            drawOval(Color(0x4438BDF8), Offset(cp.x - 48f, cp.y - 22f), Size(96f, 44f), style = Stroke(3f))
            for (wp in OBSERVATORY_DOMES) {
                val sp = projectToScreen(wp.x, wp.y, camX, camY, w, h)
                drawRoundRect(Color(0xFF475569), Offset(sp.x - 26f, sp.y - 54f), Size(52f, 64f), CornerRadius(24f, 24f))
                drawCircle(Color(0xFFFBBF24), radius = 14f, center = Offset(sp.x, sp.y - 64f + sway * 0.5f), style = Stroke(3f))
            }
        }
        else -> {
            // Manuscript Chamber: Golden pillars & rising light beams
            for (wp in CHAMBER_PILLARS) {
                val sp = projectToScreen(wp.x, wp.y, camX, camY, w, h)
                drawOval(Color(0x400E1B2A), Offset(sp.x - 30f, sp.y + 8f), Size(60f, 18f))
                drawRoundRect(Color(0xFFB45309), Offset(sp.x - 16f, sp.y - 82f), Size(32f, 94f), CornerRadius(10f, 10f))
                drawCircle(Color(0xFFFDE047), radius = 12f, center = Offset(sp.x, sp.y - 90f + sway * 0.5f))
            }
        }
    }
}

internal fun DrawScope.drawWorldInteractable(
    item: WorldInteractable,
    screenPos: Offset,
    isCompleted: Boolean,
    isGateReady: Boolean,
    isActiveObjective: Boolean,
    pulseTime: Float,
    animationsEnabled: Boolean,
    cache: SceneDrawCache
) {
    val ix = screenPos.x
    val iy = screenPos.y
    val pulse = if (animationsEnabled) sin(pulseTime + item.worldX * 5f) * 6f else 0f

    // Ground soft shadow
    drawOval(
        color = Color(0x450E1B2A),
        topLeft = Offset(ix - 40f, iy + 16f),
        size = Size(80f, 26f)
    )

    // Beacon ring (brighter if active objective)
    drawOval(
        color = if (isActiveObjective) Color(0xCCFDE047) else item.color.copy(alpha = 0.42f),
        topLeft = Offset(ix - 48f - pulse * 0.5f, iy + 8f),
        size = Size(96f + pulse, 34f),
        style = Stroke(width = if (isActiveObjective) 5.5f else 3.5f)
    )

    when (item.type) {
        WorldTargetType.NPC -> {
            // 3D-shaded Sage NPC
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0284C7), Color(0xFF075985))),
                topLeft = Offset(ix - 22f, iy - 38f),
                size = Size(44f, 56f),
                cornerRadius = CornerRadius(20f, 20f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFEAD7), Color(0xFFE7B893)),
                    center = Offset(ix - 4f, iy - 58f),
                    radius = 22f
                ),
                radius = 18f,
                center = Offset(ix, iy - 52f)
            )
            drawOval(
                color = Color(0xFFFBBF24),
                topLeft = Offset(ix - 22f, iy - 76f),
                size = Size(44f, 22f)
            )
            // Floating quest marker
            if (isActiveObjective) {
                drawCircle(Color(0xFFF59E0B), radius = 11f, center = Offset(ix, iy - 96f + pulse * 0.4f))
            }
        }
        WorldTargetType.LEARN_STATION -> {
            drawRoundRect(
                color = Color(0xFF92400E),
                topLeft = Offset(ix - 26f, iy - 18f),
                size = Size(52f, 38f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            drawRoundRect(
                brush = Brush.linearGradient(listOf(Color(0xFFFDE047), Color(0xFFD97706))),
                topLeft = Offset(ix - 24f, iy - 50f + pulse * 0.6f),
                size = Size(48f, 28f),
                cornerRadius = CornerRadius(8f, 8f)
            )
        }
        WorldTargetType.PRACTICE_STATION -> {
            val crystal = cache.crystalPath
            crystal.reset()
            crystal.moveTo(ix, iy - 68f + pulse * 0.7f)
            crystal.lineTo(ix + 26f, iy - 22f)
            crystal.lineTo(ix, iy + 14f)
            crystal.lineTo(ix - 26f, iy - 22f)
            crystal.close()
            drawPath(
                crystal,
                brush = Brush.linearGradient(
                    colors = if (isCompleted) listOf(Color(0xFF6EE7B7), Color(0xFF059669))
                    else listOf(Color(0xFF34D399), Color(0xFF047857))
                )
            )
            drawPath(crystal, color = Color(0xFFD1FAE5), style = Stroke(width = 3f))
        }
        WorldTargetType.CHALLENGE_GATE -> {
            drawRoundRect(
                color = Color(0xFF831843),
                topLeft = Offset(ix - 36f, iy - 80f),
                size = Size(72f, 98f),
                cornerRadius = CornerRadius(36f, 36f)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = if (isGateReady) listOf(Color(0xFFFEF08A), Color(0xFFF59E0B))
                    else listOf(Color(0xFF475569), Color(0xFF1E293B))
                ),
                topLeft = Offset(ix - 24f, iy - 64f),
                size = Size(48f, 80f),
                cornerRadius = CornerRadius(24f, 24f)
            )
        }
        WorldTargetType.SCROLL_CLUE_1, WorldTargetType.SCROLL_CLUE_2 -> {
            drawCircle(
                color = Color(0x55FDE047),
                radius = 30f + pulse,
                center = Offset(ix, iy - 26f + pulse * 0.5f)
            )
            drawRoundRect(
                brush = Brush.linearGradient(listOf(Color(0xFFFEF3C7), Color(0xFFF59E0B))),
                topLeft = Offset(ix - 18f, iy - 38f + pulse * 0.5f),
                size = Size(36f, 24f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = Color(0xFF92400E),
                topLeft = Offset(ix - 20f, iy - 40f + pulse * 0.5f),
                size = Size(40f, 6f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }
    }
}

internal fun DrawScope.drawCartoonPlayer(
    screenPos: Offset,
    avatarOption: AvatarOption,
    isMoving: Boolean,
    walkPhase: Float,
    facingRight: Boolean,
    animationsEnabled: Boolean,
    cache: SceneDrawCache
) {
    val px = screenPos.x
    val py = screenPos.y
    val bob = if (isMoving && animationsEnabled) sin(walkPhase) * 5.5f else 0f
    val armSwing = if (isMoving && animationsEnabled) cos(walkPhase) * 7f else 0f

    val primary = Color(avatarOption.primaryColorHex)
    val accent = Color(avatarOption.accentColorHex)

    // Soft Ground Shadow
    drawOval(
        color = Color(0x550E1B2A),
        topLeft = Offset(px - 30f, py + 12f),
        size = Size(60f, 22f)
    )

    // Flowing Adventurer Cape / Scarf behind body (reusing cached Path)
    val capeDir = if (facingRight) -1f else 1f
    val capePath = cache.capePath
    capePath.reset()
    capePath.moveTo(px, py - 38f + bob)
    capePath.quadraticTo(
        px + capeDir * (26f + if (isMoving) 10f else 2f),
        py - 16f + bob,
        px + capeDir * (22f + if (isMoving) 12f else 0f),
        py + 6f
    )
    capePath.lineTo(px, py - 6f + bob)
    capePath.close()
    drawPath(capePath, color = accent.copy(alpha = 0.88f))

    // Legs
    drawRoundRect(
        color = Color(0xFF1E293B),
        topLeft = Offset(px - 14f, py - 8f + bob * 0.5f),
        size = Size(11f, 25f),
        cornerRadius = CornerRadius(5f, 5f)
    )
    drawRoundRect(
        color = Color(0xFF1E293B),
        topLeft = Offset(px + 3f, py - 8f - bob * 0.5f),
        size = Size(11f, 25f),
        cornerRadius = CornerRadius(5f, 5f)
    )

    // Swinging Back Arm
    drawRoundRect(
        color = primary.copy(alpha = 0.85f),
        topLeft = Offset(px + if (facingRight) 14f else -24f, py - 36f + bob + armSwing * 0.6f),
        size = Size(10f, 24f),
        cornerRadius = CornerRadius(5f, 5f)
    )

    // 3D Shaded Tunic Body
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(primary.copy(alpha = 0.9f), primary),
            center = Offset(px - 6f, py - 28f + bob),
            radius = 40f
        ),
        topLeft = Offset(px - 22f, py - 44f + bob),
        size = Size(44f, 42f),
        cornerRadius = CornerRadius(17f, 17f)
    )

    // Satchel Badge
    drawCircle(
        color = accent,
        radius = 8.5f,
        center = Offset(px + if (facingRight) -10f else 10f, py - 20f + bob)
    )

    // Swinging Front Arm
    drawRoundRect(
        color = primary,
        topLeft = Offset(px + if (facingRight) -24f else 14f, py - 36f + bob - armSwing * 0.6f),
        size = Size(10f, 24f),
        cornerRadius = CornerRadius(5f, 5f)
    )

    // 3D Shaded Head
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFECD9), Color(0xFFF3C59F)),
            center = Offset(px - 5f, py - 66f + bob),
            radius = 22f
        ),
        radius = 19f,
        center = Offset(px, py - 62f + bob)
    )

    // Hair / Cap
    drawArc(
        color = Color(0xFF2B2118),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(px - 20f, py - 83f + bob),
        size = Size(40f, 26f)
    )

    // Expressive Eyes
    val eyeShift = if (facingRight) 4.5f else -4.5f
    drawCircle(Color(0xFF0F172A), radius = 2.8f, center = Offset(px - 5f + eyeShift, py - 61f + bob))
    drawCircle(Color(0xFF0F172A), radius = 2.8f, center = Offset(px + 6f + eyeShift, py - 61f + bob))
}
