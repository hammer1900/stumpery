package io.github.hammer1900.unhook.ui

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
import io.github.hammer1900.unhook.record.Ladder
import io.github.hammer1900.unhook.record.Rank
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette
import io.github.hammer1900.unhook.ui.theme.UnhookPalette
import kotlin.math.cos
import kotlin.math.sin

/** Gold only at banneret and above; oxidised iron at the floor; steel through the middle. */
fun rankColor(palette: UnhookPalette, rank: Rank): Color = when {
    rank == Rank.PRISONER -> palette.sealFloor
    rank >= Rank.BANNERET -> palette.sealGold
    else -> palette.sealAccent
}

/**
 * The seal is the vessel seen from above: a dark plate, seven rungs on a 270° arc that light to
 * the current rank, and a round glass whose light is the mean's position inside that rank
 * (`Ladder.fill`). The rank word stays beside it. A promotion resets the light to its rung start;
 * a fall can raise it, because it is a position, not a stored high-water mark.
 */
@Composable
fun Crest(light: Double, rank: Rank, modifier: Modifier = Modifier) {
    val palette = LocalUnhookPalette.current
    Canvas(modifier) { drawSeal(light, rank, palette) }
}

@Suppress("LongMethod") // One linear canvas drawing: plate, ring, rungs, glass, light, crack.
private fun DrawScope.drawSeal(light: Double, rank: Rank, palette: UnhookPalette) {
    val radius = size.minDimension / 2f
    val center = Offset(size.width / 2f, size.height / 2f)
    val ring = radius * 0.96f
    val inner = ring * 0.56f
    val accent = rankColor(palette, rank)
    val lit = light.coerceIn(0.0, 1.0).toFloat()

    drawCircle(color = palette.glass, radius = ring, center = center)
    drawCircle(
        color = accent.copy(alpha = 0.85f),
        radius = ring,
        center = center,
        style = Stroke(1.5.dp.toPx()),
    )

    for (rung in Rank.entries.drop(1)) {
        val angle = Math.toRadians(135.0 + 270.0 * rung.threshold / Ladder.topDays.toDouble())
        val outer = ring * 0.86f
        val tipInner = ring * 0.66f
        drawLine(
            color = if (rung.threshold <= rank.threshold) accent else palette.onShelf.copy(alpha = 0.18f),
            start = Offset(center.x + outer * cos(angle).toFloat(), center.y + outer * sin(angle).toFloat()),
            end = Offset(center.x + tipInner * cos(angle).toFloat(), center.y + tipInner * sin(angle).toFloat()),
            strokeWidth = 1.5.dp.toPx(),
        )
    }

    val glass = Path().apply {
        addOval(Rect(center.x - inner, center.y - inner, center.x + inner, center.y + inner))
    }
    clipPath(glass) {
        drawRect(
            color = palette.shelf,
            topLeft = Offset(center.x - inner, center.y - inner),
            size = Size(inner * 2f, inner * 2f),
        )
        if (lit > 0f) {
            val bottom = center.y + inner
            val top = bottom - 2f * inner * lit
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(palette.lightTop, palette.lightMid, palette.lightBase),
                    startY = top,
                    endY = bottom,
                ),
                topLeft = Offset(center.x - inner, top),
                size = Size(inner * 2f, bottom - top),
            )
            drawLine(
                color = palette.onShelf.copy(alpha = 0.7f),
                start = Offset(center.x - inner, top),
                end = Offset(center.x + inner, top),
                strokeWidth = 1.dp.toPx(),
            )
        }
    }
    drawCircle(
        color = palette.onShelf.copy(alpha = 0.14f),
        radius = inner,
        center = center,
        style = Stroke(1.dp.toPx()),
    )

    if (rank == Rank.PRISONER) drawCrack(center, inner, palette)
}

private fun DrawScope.drawCrack(center: Offset, inner: Float, palette: UnhookPalette) {
    val crack = Path().apply {
        moveTo(center.x - inner * 0.18f, center.y - inner * 0.55f)
        lineTo(center.x + inner * 0.05f, center.y - inner * 0.05f)
        lineTo(center.x - inner * 0.22f, center.y + inner * 0.35f)
    }
    drawPath(path = crack, color = palette.onShelf.copy(alpha = 0.35f), style = Stroke(1.dp.toPx()))
}
