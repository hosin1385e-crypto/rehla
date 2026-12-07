package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val RihlaLightColors = lightColorScheme(
    primary = LapisTurquoise,
    onPrimary = Color.White,
    primaryContainer = LapisTurquoiseLight,
    onPrimaryContainer = LapisTurquoiseDark,
    secondary = IlluminatedGold,
    onSecondary = Color.White,
    secondaryContainer = IlluminatedGoldLight,
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = OasisEmerald,
    onTertiary = Color.White,
    tertiaryContainer = OasisEmeraldLight,
    onTertiaryContainer = Color(0xFF064E3B),
    background = ParchmentBackground,
    onBackground = InkCharcoal,
    surface = ParchmentSurface,
    onSurface = InkCharcoal,
    surfaceVariant = Color(0xFFEDE2CC),
    onSurfaceVariant = InkMuted,
    error = CoralError,
    errorContainer = CoralErrorSoft,
    outline = Color(0xFFD0C3A8)
)

private val RihlaDarkColors = darkColorScheme(
    primary = LuminousTeal,
    onPrimary = Color(0xFF062536),
    primaryContainer = Color(0xFF0F3D56),
    onPrimaryContainer = Color(0xFFCFFAFE),
    secondary = LuminousGold,
    onSecondary = Color(0xFF3E2400),
    secondaryContainer = Color(0xFF543606),
    onSecondaryContainer = Color(0xFFFEF3C7),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF022C22),
    tertiaryContainer = Color(0xFF064E3B),
    onTertiaryContainer = Color(0xFFD1FAE5),
    background = MidnightSky,
    onBackground = ParchmentTextLight,
    surface = MidnightSurface,
    onSurface = ParchmentTextLight,
    surfaceVariant = MidnightCard,
    onSurfaceVariant = Color(0xFFB4C5D9),
    error = Color(0xFFF87171),
    errorContainer = Color(0xFF7F1D1D),
    outline = Color(0xFF334B68)
)

val RihlaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun RihlaTheme(
    themeMode: String = "SYSTEM",
    textScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        "DARK" -> true
        "LIGHT" -> false
        else -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) RihlaDarkColors else RihlaLightColors

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildRihlaTypography(textScale),
            shapes = RihlaShapes,
            content = content
        )
    }
}
