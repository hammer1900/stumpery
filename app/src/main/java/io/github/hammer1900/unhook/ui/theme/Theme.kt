package io.github.hammer1900.unhook.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private fun scheme(palette: UnhookPalette) = darkColorScheme(
    primary = palette.accent,
    onPrimary = palette.background,
    background = palette.background,
    onBackground = palette.text,
    surface = palette.surface,
    onSurface = palette.text,
    surfaceVariant = palette.shelf,
    onSurfaceVariant = palette.muted,
    outline = palette.line,
    error = palette.rust,
)

/** The app is dark-only. It never reads the system light theme. */
@Composable
fun UnhookTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalUnhookPalette provides DarkPalette) {
        MaterialTheme(
            colorScheme = scheme(DarkPalette),
            typography = UnhookTypography,
            content = content,
        )
    }
}
