package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemeMode {
    DARK,
    LIGHT,
    SYSTEM
}

private val DarkColorScheme = darkColorScheme(
    primary = EmberGold,
    onPrimary = Color(0xFF1A1204),
    primaryContainer = DeepEmberContainer,
    onPrimaryContainer = SoftGoldText,
    secondary = WarmAmber,
    onSecondary = Color(0xFF231804),
    secondaryContainer = SlateSurfaceVariant,
    onSecondaryContainer = IvoryText,
    tertiary = SteelAccent,
    onTertiary = Color(0xFF0E1629),
    tertiaryContainer = SteelContainer,
    onTertiaryContainer = Color(0xFFDCE5FF),
    background = ObsidianBackground,
    onBackground = IvoryText,
    surface = SlateSurface,
    onSurface = IvoryText,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = MutedAshText,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateSurfaceVariant,
    surfaceContainerHigh = Color(0xFF262D3B),
    outline = SlateOutline,
    outlineVariant = SlateOutlineSubtle,
    error = CrimsonAlert,
    onError = Color.White,
    errorContainer = CrimsonContainerDark,
    onErrorContainer = Color(0xFFFFD8DA)
)

private val LightColorScheme = lightColorScheme(
    primary = BronzeGold,
    onPrimary = Color.White,
    primaryContainer = LightGoldContainer,
    onPrimaryContainer = DarkBronzeText,
    secondary = Color(0xFF475569),
    onSecondary = Color.White,
    secondaryContainer = StoneSurfaceVariant,
    onSecondaryContainer = CharcoalText,
    tertiary = Color(0xFF3959A8),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0E7FF),
    onTertiaryContainer = Color(0xFF12234F),
    background = AlabasterBackground,
    onBackground = CharcoalText,
    surface = StoneSurface,
    onSurface = CharcoalText,
    surfaceVariant = StoneSurfaceVariant,
    onSurfaceVariant = SlateMutedText,
    surfaceContainerLow = StoneSurface,
    surfaceContainer = Color(0xFFF1EDE4),
    surfaceContainerHigh = StoneSurfaceVariant,
    outline = StoneOutline,
    outlineVariant = Color(0xFFE7E2D6),
    error = Color(0xFFD9383E),
    onError = Color.White,
    errorContainer = CrimsonContainerLight,
    onErrorContainer = Color(0xFF6B0B10)
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MayansTrackTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
