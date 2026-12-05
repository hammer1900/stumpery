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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import io.github.hammer1900.stumpery.record.Rank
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

/**
 * A signet, not a shield with a word: a ring, the fill as an arc, and one pip per rung
 * (prisoner 0 with a crack, champion 7). The rank word stays beside it, so the crest is never the
 * only signal. Drawn in Compose; no asset, no icon dependency.
 */
@Composable
fun Crest(fill: Double, rank: Rank, modifier: Modifier = Modifier) {
    val palette = LocalStumperyPalette.current
    Canvas(modifier) { drawSignet(fill, rank, palette) }
}

private fun DrawScope.drawSignet(fill: Double, rank: Rank, palette: StumperyPalette) {
    val ink = if (fill <= 0.02) palette.muted else crestColor(palette, fill)
    val radius = size.minDimension / 2f
    val center = Offset(size.width / 2f, size.height / 2f)
    val ring = radius * 0.90f
    val arcRadius = radius * 0.88f

    if (fill > 0.0) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ink.copy(alpha = 0.28f * fill.toFloat()), Color.Transparent),
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
        )
    }

    drawCircle(
        color = palette.muted.copy(alpha = 0.55f),
        radius = ring,
        center = center,
        style = Stroke(width = 1.dp.toPx()),
    )
    drawCircle(
        color = palette.onPlate.copy(alpha = 0.04f),
        radius = ring - 1.dp.toPx(),
        center = center,
    )

    if (fill > 0.0) {
        drawArc(
            color = ink,
            startAngle = -90f,
            sweepAngle = (fill.coerceIn(0.0, 1.0) * 360f).toFloat(),
            useCenter = false,
            topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
            size = Size(arcRadius * 2f, arcRadius * 2f),
            style = Stroke(width = 2.dp.toPx()),
        )
    }

    if (rank.ordinal == 0) {
        drawCrack(center, radius, palette)
    } else {
        drawPips(center, radius, ink, rank.ordinal)
    }
}

private fun DrawScope.drawPips(center: Offset, radius: Float, ink: Color, count: Int) {
    val barWidth = 3.dp.toPx()
    val barHeight = radius * 0.34f
    val gapWidth = 2.4.dp.toPx()
    val total = count * barWidth + (count - 1) * gapWidth
    val left = center.x - total / 2f
    val top = center.y - barHeight / 2f
    repeat(count) { index ->
        drawRoundRect(
            color = ink,
            topLeft = Offset(left + index * (barWidth + gapWidth), top),
            size = Size(barWidth, barHeight),
            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
        )
    }
}

private fun DrawScope.drawCrack(center: Offset, radius: Float, palette: StumperyPalette) {
    val crack = Path().apply {
        moveTo(center.x, center.y - radius * 0.28f)
        lineTo(center.x, center.y + radius * 0.05f)
        lineTo(center.x - radius * 0.12f, center.y + radius * 0.18f)
    }
    drawPath(
        path = crack,
        color = palette.muted.copy(alpha = 0.6f),
        style = Stroke(width = 1.2.dp.toPx()),
    )
}
