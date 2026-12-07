package io.github.hammer1900.unhook.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Graphite and daylight: one near-black page, one graphite shelf, and a colourless fill finished
 * with a white meniscus. Chroma appears only where it names a state: steel through the middle
 * ranks, gold at the top, oxidised iron at the floor, rust only for the irreversible together
 * confirmation. The app is dark-only; it does not follow the system light theme.
 */
@Immutable
data class UnhookPalette(
    val background: Color,
    val surface: Color,
    val text: Color,
    val muted: Color,
    val line: Color,
    val accent: Color,
    val gold: Color,
    val floor: Color,
    val rust: Color,
    val shelf: Color,
    val onShelf: Color,
    val glass: Color,
    val lightTop: Color,
    val lightMid: Color,
    val lightBase: Color,
    val sealAccent: Color,
    val sealGold: Color,
    val sealFloor: Color,
)

val DarkPalette = UnhookPalette(
    background = Color(0xFF131315),
    surface = Color(0xFF1D1D20),
    text = Color(0xFFECEDEF),
    muted = Color(0xFFA5A6AD),
    line = Color(0xFF35353B),
    accent = Color(0xFF9DB4CC),
    gold = Color(0xFFD9B45C),
    floor = Color(0xFFA88E8B),
    rust = Color(0xFFE58A70),
    shelf = Color(0xFF08080A),
    onShelf = Color(0xFFF4F5F7),
    glass = Color(0xFF222227),
    lightTop = Color(0xFFFFFFFF),
    lightMid = Color(0xFFD3DCE6),
    lightBase = Color(0xFF8695A8),
    sealAccent = Color(0xFF9DB4CC),
    sealGold = Color(0xFFD9B45C),
    sealFloor = Color(0xFF8F7673),
)

val LocalUnhookPalette = staticCompositionLocalOf { DarkPalette }
