package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class AccentPalette(
    val id: String,
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightPrimaryContainer: Color,
    val lightOnPrimaryContainer: Color,
    val lightSecondary: Color,
    val lightSecondaryContainer: Color,
    val lightOnSecondaryContainer: Color,
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkPrimaryContainer: Color,
    val darkOnPrimaryContainer: Color,
    val darkSecondary: Color,
    val darkSecondaryContainer: Color,
    val darkOnSecondaryContainer: Color,
    val swatch: Color
) {
    EMERALD(
        id = "EMERALD",
        lightPrimary = Color(0xFF0C5B44),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFCDEEE0),
        lightOnPrimaryContainer = Color(0xFF042B1F),
        lightSecondary = Color(0xFF9C7830),
        lightSecondaryContainer = Color(0xFFF6E9CA),
        lightOnSecondaryContainer = Color(0xFF3A2906),
        darkPrimary = Color(0xFF5FD3AE),
        darkOnPrimary = Color(0xFF003828),
        darkPrimaryContainer = Color(0xFF0D4E3B),
        darkOnPrimaryContainer = Color(0xFFCDEEE0),
        darkSecondary = Color(0xFFE6C37A),
        darkSecondaryContainer = Color(0xFF473715),
        darkOnSecondaryContainer = Color(0xFFFBE9BE),
        swatch = Color(0xFF0C5B44)
    ),
    ROYAL_BLUE(
        id = "ROYAL_BLUE",
        lightPrimary = Color(0xFF1E4E79),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFD2E6F8),
        lightOnPrimaryContainer = Color(0xFF07233D),
        lightSecondary = Color(0xFF8C6D32),
        lightSecondaryContainer = Color(0xFFF5EAD0),
        lightOnSecondaryContainer = Color(0xFF332305),
        darkPrimary = Color(0xFF8CC5F8),
        darkOnPrimary = Color(0xFF003255),
        darkPrimaryContainer = Color(0xFF173E63),
        darkOnPrimaryContainer = Color(0xFFD2E6F8),
        darkSecondary = Color(0xFFE0C07E),
        darkSecondaryContainer = Color(0xFF423214),
        darkOnSecondaryContainer = Color(0xFFF7E7C4),
        swatch = Color(0xFF1E4E79)
    ),
    WARM_GOLD(
        id = "WARM_GOLD",
        lightPrimary = Color(0xFF865D14),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFF9E6BE),
        lightOnPrimaryContainer = Color(0xFF2E1E00),
        lightSecondary = Color(0xFF2F6351),
        lightSecondaryContainer = Color(0xFFD3EAE0),
        lightOnSecondaryContainer = Color(0xFF0C2A1F),
        darkPrimary = Color(0xFFEDCA7D),
        darkOnPrimary = Color(0xFF422C00),
        darkPrimaryContainer = Color(0xFF5D4006),
        darkOnPrimaryContainer = Color(0xFFF9E6BE),
        darkSecondary = Color(0xFF83CBB2),
        darkSecondaryContainer = Color(0xFF194537),
        darkOnSecondaryContainer = Color(0xFFD3EAE0),
        swatch = Color(0xFFC29132)
    ),
    BURGUNDY(
        id = "BURGUNDY",
        lightPrimary = Color(0xFF7B2D3E),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFF8D8DF),
        lightOnPrimaryContainer = Color(0xFF330A13),
        lightSecondary = Color(0xFF8D6C3A),
        lightSecondaryContainer = Color(0xFFF3E7D2),
        lightOnSecondaryContainer = Color(0xFF302009),
        darkPrimary = Color(0xFFF1A3B4),
        darkOnPrimary = Color(0xFF490E1C),
        darkPrimaryContainer = Color(0xFF621E2D),
        darkOnPrimaryContainer = Color(0xFFF8D8DF),
        darkSecondary = Color(0xFFDDBB80),
        darkSecondaryContainer = Color(0xFF423015),
        darkOnSecondaryContainer = Color(0xFFF3E7D2),
        swatch = Color(0xFF7B2D3E)
    ),
    TEAL(
        id = "TEAL",
        lightPrimary = Color(0xFF0E6068),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFCBECEE),
        lightOnPrimaryContainer = Color(0xFF002A2E),
        lightSecondary = Color(0xFF987336),
        lightSecondaryContainer = Color(0xFFF5E9D3),
        lightOnSecondaryContainer = Color(0xFF342204),
        darkPrimary = Color(0xFF70D2DB),
        darkOnPrimary = Color(0xFF00363B),
        darkPrimaryContainer = Color(0xFF0E4D53),
        darkOnPrimaryContainer = Color(0xFFCBECEE),
        darkSecondary = Color(0xFFE3C082),
        darkSecondaryContainer = Color(0xFF453314),
        darkOnSecondaryContainer = Color(0xFFF5E9D3),
        swatch = Color(0xFF0E6068)
    ),
    SLATE(
        id = "SLATE",
        lightPrimary = Color(0xFF2E3A46),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFDCE4EC),
        lightOnPrimaryContainer = Color(0xFF101922),
        lightSecondary = Color(0xFF12634B),
        lightSecondaryContainer = Color(0xFFCDEEE0),
        lightOnSecondaryContainer = Color(0xFF042B1F),
        darkPrimary = Color(0xFFBAC8D6),
        darkOnPrimary = Color(0xFF1D2731),
        darkPrimaryContainer = Color(0xFF35424F),
        darkOnPrimaryContainer = Color(0xFFDCE4EC),
        darkSecondary = Color(0xFF6CD3B0),
        darkSecondaryContainer = Color(0xFF0F4C3A),
        darkOnSecondaryContainer = Color(0xFFCDEEE0),
        swatch = Color(0xFF2E3A46)
    );

    companion object {
        fun fromId(raw: String?): AccentPalette =
            entries.firstOrNull { it.id == raw } ?: EMERALD
    }
}

// Neutral architectural editorial surfaces (warm ivory light / deep obsidian charcoal dark)
val LightBackground = Color(0xFFF9F9F6)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF0F1EC)
val LightSurfaceContainerLow = Color(0xFFF4F4F0)
val LightSurfaceContainer = Color(0xFFEEEEE9)
val LightSurfaceContainerHigh = Color(0xFFE6E6E0)
val LightOnBackground = Color(0xFF161B18)
val LightOnSurface = Color(0xFF161B18)
val LightOnSurfaceVariant = Color(0xFF4F5953)
val LightOutline = Color(0xFFC4CBC5)
val LightOutlineVariant = Color(0xFFDCE1DC)

val DarkBackground = Color(0xFF101412)
val DarkSurface = Color(0xFF161C19)
val DarkSurfaceVariant = Color(0xFF202824)
val DarkSurfaceContainerLow = Color(0xFF171D1A)
val DarkSurfaceContainer = Color(0xFF1D2420)
val DarkSurfaceContainerHigh = Color(0xFF262E2A)
val DarkOnBackground = Color(0xFFEEF2EE)
val DarkOnSurface = Color(0xFFEEF2EE)
val DarkOnSurfaceVariant = Color(0xFFAAB5AE)
val DarkOutline = Color(0xFF434D47)
val DarkOutlineVariant = Color(0xFF2B342F)

val GoldAccent = Color(0xFFD4AD55)
val ErrorRedLight = Color(0xFFB3261E)
val ErrorRedDark = Color(0xFFF2B8B5)
