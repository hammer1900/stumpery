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
    plate = Color(0xFF1F2A24),
    onPlate = Color(0xFFE9E5D8),
    rot = Color(0xFF454D47),
    tankEmpty = Color(0xFFEFEBDF),
)

val DarkPalette = StumperyPalette(
    background = Color(0xFF171B18),
    surface = Color(0xFF1E251C),
    text = Color(0xFFE9E5D8),
    muted = Color(0xFFA7AFA7),
    line = Color(0xFF333B34),
    moss = Color(0xFF7F9B78),
    sage = Color(0xFF8FA98F),
    rust = Color(0xFFC07A5A),
    gold = Color(0xFFC9A85A),
    plate = Color(0xFF222A24),
    onPlate = Color(0xFFE9E5D8),
    rot = Color(0xFF5A625B),
    tankEmpty = Color(0xFF222A24),
)

val LocalStumperyPalette = staticCompositionLocalOf { LightPalette }
