package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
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

enum class ThemeMode(val id: String) {
    SYSTEM("SYSTEM"),
    LIGHT("LIGHT"),
    DARK("DARK");

    companion object {
        fun fromId(raw: String?): ThemeMode =
            entries.firstOrNull { it.id == raw } ?: SYSTEM
    }
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private fun buildLightScheme(palette: AccentPalette): ColorScheme = lightColorScheme(
    primary = palette.lightPrimary,
    onPrimary = palette.lightOnPrimary,
    primaryContainer = palette.lightPrimaryContainer,
    onPrimaryContainer = palette.lightOnPrimaryContainer,
    secondary = palette.lightSecondary,
    onSecondary = Color.White,
    secondaryContainer = palette.lightSecondaryContainer,
    onSecondaryContainer = palette.lightOnSecondaryContainer,
    tertiary = GoldAccent,
    onTertiary = Color(0xFF281D03),
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = ErrorRedLight,
    onError = Color.White,
)

private fun buildDarkScheme(palette: AccentPalette): ColorScheme = darkColorScheme(
    primary = palette.darkPrimary,
    onPrimary = palette.darkOnPrimary,
    primaryContainer = palette.darkPrimaryContainer,
    onPrimaryContainer = palette.darkOnPrimaryContainer,
    secondary = palette.darkSecondary,
    onSecondary = Color(0xFF2D1F04),
    secondaryContainer = palette.darkSecondaryContainer,
    onSecondaryContainer = palette.darkOnSecondaryContainer,
    tertiary = GoldAccent,
    onTertiary = Color(0xFF241A02),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = ErrorRedDark,
    onError = Color(0xFF601410),
)

@Composable
fun AIIslamTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentPalette: AccentPalette = AccentPalette.EMERALD,
    fontScale: Float = 1.0f,
    isRtl: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = if (darkTheme) buildDarkScheme(accentPalette) else buildLightScheme(accentPalette)
    val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildAppTypography(isRtlScript = isRtl, scale = fontScale),
            shapes = AppShapes,
            content = content
        )
    }
}
