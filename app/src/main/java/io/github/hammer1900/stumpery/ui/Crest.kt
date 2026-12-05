package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import io.github.hammer1900.stumpery.ui.theme.LocalStumperyPalette
import io.github.hammer1900.stumpery.ui.theme.StumperyPalette

/** The crest colour runs from rot through sage to gold as the rung fills. */
fun crestColor(palette: StumperyPalette, fill: Double): Color {
    val value = fill.coerceIn(0.0, 1.0).toFloat()
    return when {
        value <= 0f -> palette.rot
        value < 0.6f -> lerp(palette.rot, palette.sage, value / 0.6f)
        else -> lerp(palette.sage, palette.gold, (value - 0.6f) / 0.4f)
    }
}

@Composable
fun Crest(fill: Double, modifier: Modifier = Modifier) {
    val palette = LocalStumperyPalette.current
    val color = crestColor(palette, fill)
    Canvas(modifier) {
        val width = size.width
        val height = size.height
        val glow = fill.coerceIn(0.0, 1.0).toFloat()

        if (glow > 0f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = 0.32f * glow), Color.Transparent),
                    center = Offset(width / 2f, height * 0.42f),
                    radius = width * 0.95f,
                ),
                radius = width * 0.95f,
                center = Offset(width / 2f, height * 0.42f),
            )
        }

        val shield = Path().apply {
            moveTo(width * 0.5f, height * 0.04f)
            lineTo(width * 0.95f, height * 0.19f)
            lineTo(width * 0.95f, height * 0.48f)
            cubicTo(
                width * 0.95f,
                height * 0.72f,
                width * 0.75f,
                height * 0.90f,
                width * 0.5f,
                height * 0.98f,
            )
            cubicTo(
                width * 0.25f,
                height * 0.90f,
                width * 0.05f,
                height * 0.72f,
                width * 0.05f,
                height * 0.48f,
            )
            lineTo(width * 0.05f, height * 0.19f)
            close()
        }
        drawPath(shield, color)

        if (glow <= 0.01f) {
            val crack = Path().apply {
                moveTo(width * 0.5f, height * 0.22f)
                lineTo(width * 0.5f, height * 0.46f)
                lineTo(width * 0.42f, height * 0.57f)
            }
            drawPath(
                path = crack,
                color = palette.muted.copy(alpha = 0.45f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2f),
            )
        }
    }
}
