package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light Palette - Warm Scholarly Oasis
val LightBackground = Color(0xFFFAF8F4)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1EEF7)
val LightPrimary = Color(0xFF4338CA)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFE0E7FF)
val LightOnPrimaryContainer = Color(0xFF1E1B4B)
val LightSecondary = Color(0xFF059669)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFD1FAE5)
val LightOnSecondaryContainer = Color(0xFF064E3B)
val LightTertiary = Color(0xFFD97706)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFFEF3C7)
val LightOnTertiaryContainer = Color(0xFF78350F)
val LightOnBackground = Color(0xFF1B192E)
val LightOnSurface = Color(0xFF1B192E)
val LightOnSurfaceVariant = Color(0xFF635E7A)
val LightOutline = Color(0xFFE2DDF0)
val LightError = Color(0xFFDC2626)

// Dark Palette - Midnight Study Sanctuary
val DarkBackground = Color(0xFF110F1E)
val DarkSurface = Color(0xFF1B182E)
val DarkSurfaceVariant = Color(0xFF25213D)
val DarkPrimary = Color(0xFF818CF8)
val DarkOnPrimary = Color(0xFF14112E)
val DarkPrimaryContainer = Color(0xFF2E2A5E)
val DarkOnPrimaryContainer = Color(0xFFE0E7FF)
val DarkSecondary = Color(0xFF34D399)
val DarkOnSecondary = Color(0xFF052E1F)
val DarkSecondaryContainer = Color(0xFF0F4432)
val DarkOnSecondaryContainer = Color(0xFFA7F3D0)
val DarkTertiary = Color(0xFFFBBF24)
val DarkOnTertiary = Color(0xFF3D2200)
val DarkTertiaryContainer = Color(0xFF4D3208)
val DarkOnTertiaryContainer = Color(0xFFFEF3C7)
val DarkOnBackground = Color(0xFFF3F1FC)
val DarkOnSurface = Color(0xFFF3F1FC)
val DarkOnSurfaceVariant = Color(0xFFA39DC0)
val DarkOutline = Color(0xFF312C4D)
val DarkError = Color(0xFFF87171)

@Immutable
data class StudyPalette(
    val subjectColors: List<Color>,
    val difficultyUnset: Color,
    val difficultyEasy: Color,
    val difficultyMedium: Color,
    val difficultyHard: Color,
    val gold: Color,
    val emerald: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val stopwatchBg: Color,
    val stopwatchContent: Color
) {
    fun subjectColor(index: Int): Color {
        val safe = ((index % subjectColors.size) + subjectColors.size) % subjectColors.size
        return subjectColors[safe]
    }

    fun difficultyColor(level: Int): Color = when (level) {
        1 -> difficultyEasy
        2 -> difficultyMedium
        3 -> difficultyHard
        else -> difficultyUnset
    }
}

val LightStudyPalette = StudyPalette(
    subjectColors = listOf(
        Color(0xFF2563EB), // ICT Sapphire
        Color(0xFFDB2777), // English Rose
        Color(0xFF059669), // Bangla Emerald
        Color(0xFFD97706), // Amber
        Color(0xFF7C3AED), // Violet
        Color(0xFF0891B2)  // Cyan
    ),
    difficultyUnset = Color(0xFF9CA3AF),
    difficultyEasy = Color(0xFF16A34A),
    difficultyMedium = Color(0xFFD97706),
    difficultyHard = Color(0xFFDC2626),
    gold = Color(0xFFD97706),
    emerald = Color(0xFF059669),
    heroStart = Color(0xFF312E81),
    heroEnd = Color(0xFF6D28D9),
    stopwatchBg = Color(0xFF1B192E),
    stopwatchContent = Color(0xFFFAF8F4)
)

val DarkStudyPalette = StudyPalette(
    subjectColors = listOf(
        Color(0xFF60A5FA), // ICT Sky Blue
        Color(0xFFF472B6), // English Pink
        Color(0xFF34D399), // Bangla Mint
        Color(0xFFFBBF24), // Amber
        Color(0xFFA78BFA), // Violet
        Color(0xFF22D3EE)  // Cyan
    ),
    difficultyUnset = Color(0xFF6B7280),
    difficultyEasy = Color(0xFF4ADE80),
    difficultyMedium = Color(0xFFFBBF24),
    difficultyHard = Color(0xFFF87171),
    gold = Color(0xFFFBBF24),
    emerald = Color(0xFF34D399),
    heroStart = Color(0xFF221D4D),
    heroEnd = Color(0xFF4C1D95),
    stopwatchBg = Color(0xFFEEEBFA),
    stopwatchContent = Color(0xFF141225)
)

val LocalStudyPalette = staticCompositionLocalOf { LightStudyPalette }
