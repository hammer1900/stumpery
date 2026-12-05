package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import io.github.hammer1900.stumpery.record.Rank
import io.github.hammer1900.stumpery.ui.theme.LocalStumperyPalette
import io.github.hammer1900.stumpery.ui.theme.StumperyPalette
import io.github.hammer1900.stumpery.vessel.VESSEL_SCALE_DAYS
import kotlin.math.cos
import kotlin.math.sin

/** Gold only at banneret and above; rot at the floor; sage through the middle. */
fun rankColor(palette: StumperyPalette, rank: Rank): Color = when {
    rank == Rank.PRISONER -> palette.rot
    rank >= Rank.BANNERET -> palette.gold
    else -> palette.sage
}

/**
 * The seal is a wax medallion holding the vessel seen from above: the rank colour, seven notches
 * cut into the rim and lit to the current rank, and a dark glass eye whose light is `mean / 60`.
 * The rank word stays beside it, so colour is never the only signal.
 */
@Composable
fun Crest(light: Double, rank: Rank, modifier: Modifier = Modifier) {
    val palette = LocalStumperyPalette.current
    Canvas(modifier) { drawSeal(light, rank, palette) }
}

@Suppress("LongMethod") // One linear canvas drawing: rim, notches, glass eye, light, crack.
private fun DrawScope.drawSeal(light: Double, rank: Rank, palette: StumperyPalette) {
    val radius = size.minDimension / 2f
    val center = Offset(size.width / 2f, size.height / 2f)
    val disc = radius * 0.94f
    val accent = rankColor(palette, rank)
    val lit = light.coerceIn(0.0, 1.0).toFloat()

    drawCircle(
        color = Color.Black.copy(alpha = 0.10f),
        radius = disc,
        center = Offset(center.x, center.y + 1.5.dp.toPx()),
    )
    drawCircle(color = accent, radius = disc, center = center)
    drawCircle(
        color = palette.onShelf.copy(alpha = 0.14f),
        radius = disc * 0.92f,
        center = center,
        style = Stroke(1.dp.toPx()),
    )

    for (rung in Rank.entries.drop(1)) {
        val angle = Math.toRadians(135.0 + 270.0 * rung.threshold / VESSEL_SCALE_DAYS.toDouble())
        val outer = disc * 0.99f
        val inner = disc * 0.88f
        drawLine(
            color = if (rung.threshold <= rank.threshold) {
                palette.shelf.copy(alpha = 0.52f)
            } else {
                palette.shelf.copy(alpha = 0.16f)
            },
            start = Offset(center.x + outer * cos(angle).toFloat(), center.y + outer * sin(angle).toFloat()),
            end = Offset(center.x + inner * cos(angle).toFloat(), center.y + inner * sin(angle).toFloat()),
            strokeWidth = 1.2.dp.toPx(),
        )
    }

    val eye = disc * 0.54f
    val glass = Path().apply {
        addOval(Rect(center.x - eye, center.y - eye, center.x + eye, center.y + eye))
    }
    clipPath(glass) {
        drawRect(
            color = palette.shelf,
            topLeft = Offset(center.x - eye, center.y - eye),
            size = Size(eye * 2f, eye * 2f),
        )
        if (lit > 0f) {
            val bottom = center.y + eye
            val top = bottom - 2f * eye * lit
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(palette.glow, palette.sage, palette.moss),
                    startY = top,
                    endY = bottom,
                ),
                topLeft = Offset(center.x - eye, top),
                size = Size(eye * 2f, bottom - top),
            )
            drawLine(
                color = palette.onShelf.copy(alpha = 0.82f),
                start = Offset(center.x - eye, top),
                end = Offset(center.x + eye, top),
                strokeWidth = 1.2.dp.toPx(),
            )
        }
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Black.copy(alpha = 0.38f), Color.Transparent),
                startY = center.y - eye,
                endY = center.y - eye + eye * 0.7f,
            ),
            topLeft = Offset(center.x - eye, center.y - eye),
            size = Size(eye * 2f, eye * 0.7f),
        )
    }
    drawCircle(
        color = palette.onShelf.copy(alpha = 0.18f),
        radius = eye,
        center = center,
        style = Stroke(1.dp.toPx()),
    )

    if (rank == Rank.PRISONER) drawCrack(center, eye, palette)
}

private fun DrawScope.drawCrack(center: Offset, radius: Float, palette: StumperyPalette) {
    val crack = Path().apply {
        moveTo(center.x - radius * 0.18f, center.y - radius * 0.55f)
        lineTo(center.x + radius * 0.05f, center.y - radius * 0.05f)
        lineTo(center.x - radius * 0.22f, center.y + radius * 0.35f)
    }
    drawPath(path = crack, color = palette.onShelf.copy(alpha = 0.50f), style = Stroke(1.dp.toPx()))
}
