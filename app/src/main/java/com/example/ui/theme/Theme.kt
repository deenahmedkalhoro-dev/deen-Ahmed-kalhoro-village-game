package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val SindhiAdventureColorScheme = darkColorScheme(
    primary = SindhGold,
    onPrimary = AjrakIndigoDark,
    primaryContainer = SindhGoldContainer,
    onPrimaryContainer = SindhGoldSoft,
    secondary = AjrakCrimsonBright,
    onSecondary = WheatCream,
    secondaryContainer = AjrakCrimsonContainer,
    onSecondaryContainer = Color(0xFFFFD9DC),
    tertiary = IndusTealLight,
    onTertiary = AjrakIndigoDark,
    tertiaryContainer = Color(0xFF103E42),
    onTertiaryContainer = Color(0xFFBDF2F5),
    background = AjrakIndigoDark,
    onBackground = WheatCream,
    surface = SurfaceCardDark,
    onSurface = WheatCream,
    surfaceVariant = SurfaceCardElevated,
    onSurfaceVariant = SandMuted,
    outline = OutlineGold,
    outlineVariant = OutlineSubtle,
    error = HealthLowRed,
    onError = Color.White
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HajiJawanKalhoroTheme(
    isSindhi: Boolean = false,
    content: @Composable () -> Unit
) {
    val layoutDirection = if (isSindhi) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = SindhiAdventureColorScheme,
            typography = appTypography(isSindhi),
            shapes = AppShapes,
            content = content
        )
    }
}
