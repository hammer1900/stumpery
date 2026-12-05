package io.github.hammer1900.stumpery.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private fun scheme(palette: StumperyPalette, dark: Boolean) = if (dark) {
    darkColorScheme(
        primary = palette.sage,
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
} else {
    lightColorScheme(
        primary = palette.moss,
        onPrimary = palette.background,
        background = palette.background,
        onBackground = palette.text,
        surface = palette.surface,
        onSurface = palette.text,
        surfaceVariant = palette.surface,
        onSurfaceVariant = palette.muted,
        outline = palette.line,
        error = palette.rust,
    )
}

@Composable
fun StumperyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    CompositionLocalProvider(LocalStumperyPalette provides palette) {
        MaterialTheme(
            colorScheme = scheme(palette, darkTheme),
            typography = StumperyTypography,
            content = content,
        )
    }
}
