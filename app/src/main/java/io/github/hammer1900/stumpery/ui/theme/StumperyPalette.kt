package io.github.hammer1900.stumpery.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * The design palette: paper and ink, moss and sage for the light, rust for an irreversible act,
 * gold only at the top of the ladder. The shelf (the dark recess that holds the vessels) is dark
 * in both themes, because the light in the glass is the only saturated thing on the page.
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
    val shelf: Color,
    val onShelf: Color,
    val rot: Color,
    val glass: Color,
    val glow: Color,
)

val LightPalette = StumperyPalette(
    background = Color(0xFFF4F1E8),
    surface = Color(0xFFFBF9F3),
    text = Color(0xFF1B241E),
    muted = Color(0xFF5E675D),
    line = Color(0xFFD6D0BE),
    moss = Color(0xFF4F6F52),
    sage = Color(0xFF8FA98F),
    rust = Color(0xFFA65B3C),
    gold = Color(0xFF9C7A22),
    shelf = Color(0xFF17201A),
    onShelf = Color(0xFFF0EBDD),
    rot = Color(0xFF4A514B),
    glass = Color(0xFF232E26),
    glow = Color(0xFFBBD6A8),
)

val DarkPalette = StumperyPalette(
    background = Color(0xFF121813),
    surface = Color(0xFF1A231D),
    text = Color(0xFFECE6D6),
    muted = Color(0xFFAAB3A7),
    line = Color(0xFF344036),
    moss = Color(0xFF6F8F6A),
    sage = Color(0xFF9BB59A),
    rust = Color(0xFFD08A63),
    gold = Color(0xFFD6B76A),
    shelf = Color(0xFF080B09),
    onShelf = Color(0xFFF0EBDD),
    rot = Color(0xFF596159),
    glass = Color(0xFF151C17),
    glow = Color(0xFFC3DDB0),
)

val LocalStumperyPalette = staticCompositionLocalOf { LightPalette }
