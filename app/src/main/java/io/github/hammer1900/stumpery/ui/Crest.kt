package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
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
 * The crest is the vessel seen from above: the same glass, the same light level, the same engraved
 * rungs. Seven ticks mark 3/7/12/20/30/45/60 around a 270° arc and light up to the current rank.
 * The interior light is `mean / 60`, not a rank percentage. The rank word stays beside it.
 */
@Composable
fun Crest(light: Double, rank: Rank, modifier: Modifier = Modifier) {
    val palette = LocalStumperyPalette.current
    Canvas(modifier) { drawSeal(light, rank, palette) }
}

@Suppress("LongMethod")
private fun DrawScope.drawSeal(light: Double, rank: Rank, palette: StumperyPalette) {
    val radius = size.minDimension / 2f
    val center = Offset(size.width / 2f, size.height / 2f)
    val ring = radius * 0.94f
    val inner = ring * 0.58f
    val accent = rankColor(palette, rank)
    val lit = light.coerceIn(0.0, 1.0)

    if (lit > 0.0) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.26f * lit.toFloat()), Color.Transparent),
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
        )
    }

    drawCircle(color = palette.plate, radius = ring, center = center)
    drawCircle(
        brush = Brush.sweepGradient(
            colors = listOf(
                accent.copy(alpha = 0.55f),
                palette.onPlate.copy(alpha = 0.35f),
                accent.copy(alpha = 0.95f),
                accent.copy(alpha = 0.45f),
            ),
            center = center,
        ),
        radius = ring,
        center = center,
        style = Stroke(width = 1.4.dp.toPx()),
    )

    val interior = Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                left = center.x - inner,
                top = center.y - inner,
                right = center.x + inner,
                bottom = center.y + inner,
            ),
        )
    }
    clipPath(interior) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(palette.plate, palette.heroBottom),
            ),
        )
        if (lit > 0.0) {
            val bottom = center.y + inner
            val top = bottom - 2f * inner * lit.toFloat()
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(palette.glow, palette.sage, palette.moss),
                    startY = top,
                    endY = bottom,
                ),
                topLeft = Offset(center.x - inner, top),
                size = Size(inner * 2f, bottom - top),
            )
            drawLine(
                color = palette.onPlate.copy(alpha = 0.55f),
                start = Offset(center.x - inner + 2.dp.toPx(), top + 1.dp.toPx()),
                end = Offset(center.x + inner - 2.dp.toPx(), top + 1.dp.toPx()),
                strokeWidth = 1.dp.toPx(),
            )
        }
    }
    drawCircle(
        color = palette.onPlate.copy(alpha = 0.10f),
        radius = inner,
        center = center,
        style = Stroke(width = 1.dp.toPx()),
    )

    for (rung in Rank.entries.drop(1)) {
        val fraction = rung.threshold / VESSEL_SCALE_DAYS.toFloat()
        val angle = Math.toRadians(135.0 + 270.0 * fraction)
        val start = Offset(
            center.x + ring * 0.90f * cos(angle).toFloat(),
            center.y + ring * 0.90f * sin(angle).toFloat(),
        )
        val end = Offset(
            center.x + ring * 0.72f * cos(angle).toFloat(),
            center.y + ring * 0.72f * sin(angle).toFloat(),
        )
        drawLine(
            color = if (rung.threshold <= rank.threshold) {
                accent
            } else {
                palette.onPlate.copy(alpha = 0.14f)
            },
            start = start,
            end = end,
            strokeWidth = 1.2.dp.toPx(),
        )
    }

    drawArc(
        color = Color.White.copy(alpha = 0.12f),
        startAngle = 205f,
        sweepAngle = 55f,
        useCenter = false,
        topLeft = Offset(center.x - ring * 0.95f, center.y - ring * 0.95f),
        size = Size(ring * 1.9f, ring * 1.9f),
        style = Stroke(width = 1.dp.toPx()),
    )

    if (rank == Rank.PRISONER) {
        drawCrack(center, inner, palette)
    }
}

private fun DrawScope.drawCrack(center: Offset, inner: Float, palette: StumperyPalette) {
    val crack = Path().apply {
        moveTo(center.x - inner * 0.18f, center.y - inner * 0.55f)
        lineTo(center.x + inner * 0.05f, center.y - inner * 0.05f)
        lineTo(center.x - inner * 0.22f, center.y + inner * 0.35f)
    }
    drawPath(
        path = crack,
        color = palette.onPlate.copy(alpha = 0.35f),
        style = Stroke(width = 1.dp.toPx()),
    )
}
