package io.github.hammer1900.stumpery.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * The design palette: paper and ink, moss and rust, gold at the top of a rank. The rank plate is
 * dark in both themes, because the crest is the light.
 */
@Immutable
data class StumperyPalette(
    val background: Color,
    val surface: Color,
    val text: Color,
    val muted: Color,
    val line: Color,
    val moss: Color,
    val sage: Color,
    val rust: Color,
    val gold: Color,
    val plate: Color,
    val onPlate: Color,
    val rot: Color,
    val tankEmpty: Color,
    val heroTop: Color,
    val heroBottom: Color,
    val glow: Color,
    val rim: Color,
)

val LightPalette = StumperyPalette(
    background = Color(0xFFF4F1E8),
    surface = Color(0xFFFBF9F3),
    text = Color(0xFF1F2A24),
    muted = Color(0xFF6E766C),
    line = Color(0xFFD8D3C4),
    moss = Color(0xFF4F6F52),
    sage = Color(0xFF8FA98F),
    rust = Color(0xFFA65B3C),
    gold = Color(0xFFB08A2E),
    plate = Color(0xFF1A241D),
    onPlate = Color(0xFFF0EBDD),
    rot = Color(0xFF4A514B),
    tankEmpty = Color(0xFFEFE9DB),
    heroTop = Color(0xFF26342A),
    heroBottom = Color(0xFF121914),
    glow = Color(0xFFA9C49B),
    rim = Color(0xFFB9B09C),
)

val DarkPalette = StumperyPalette(
    background = Color(0xFF101511),
    surface = Color(0xFF18211A),
    text = Color(0xFFEAE4D6),
    muted = Color(0xFFA8B0A5),
    line = Color(0xFF333D35),
    moss = Color(0xFF6F8F6A),
    sage = Color(0xFF9BB59A),
    rust = Color(0xFFD08A63),
    gold = Color(0xFFD6B76A),
    plate = Color(0xFF1B2620),
    onPlate = Color(0xFFF0EBDD),
    rot = Color(0xFF596159),
    tankEmpty = Color(0xFF1A241D),
    heroTop = Color(0xFF233027),
    heroBottom = Color(0xFF0D120F),
    glow = Color(0xFFA9C49B),
    rim = Color(0xFF4B594D),
)

val LocalStumperyPalette = staticCompositionLocalOf { LightPalette }
