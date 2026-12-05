package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.hammer1900.stumpery.ui.theme.LocalStumperyPalette
import io.github.hammer1900.stumpery.vessel.TankGeometry
import io.github.hammer1900.stumpery.vessel.VesselGeometry
import io.github.hammer1900.stumpery.vessel.VesselView
import io.github.hammer1900.stumpery.vessel.accessibleSummary
import io.github.hammer1900.stumpery.vessel.computeVesselGeometry
import io.github.hammer1900.stumpery.vessel.formatDays

private val TankWidth = 64.dp
private val TankGap = 18.dp
private val TankHeight = 160.dp

/**
 * The vessel: the day counts, one column per tank, the average as a dashed rust line. The drawing
 * is the record, not a separate state; the text list below Home carries the same facts.
 */
@Composable
fun Vessel(view: VesselView, modifier: Modifier = Modifier) {
    val palette = LocalStumperyPalette.current
    val geometry = remember(view) { computeVesselGeometry(view) }
    val summary = remember(view) { accessibleSummary(view) }
    val totalWidth = TankWidth * view.tanks.size +
        TankGap * (view.tanks.size - 1).coerceAtLeast(0)

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(TankGap)) {
            geometry.tanks.forEach { tank ->
                Box(Modifier.width(TankWidth), contentAlignment = Alignment.Center) {
                    Text(
                        text = tank.days.toString(),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                            lineHeight = MaterialTheme.typography.bodyLarge.lineHeight,
                        ),
                        color = palette.text,
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .width(totalWidth)
                .height(TankHeight)
                .semantics { contentDescription = summary },
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(TankGap)) {
                geometry.tanks.forEach { tank ->
                    Tank(tank)
                }
            }
            AverageOverlay(geometry)
        }

        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(TankGap)) {
            geometry.tanks.forEach { tank ->
                Text(
                    text = tank.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(TankWidth),
                )
            }
        }
    }
}

@Composable
private fun BoxScope.AverageOverlay(geometry: VesselGeometry) {
    val palette = LocalStumperyPalette.current
    Canvas(Modifier.matchParentSize()) {
        val y = size.height * (1f - geometry.average)
        drawLine(
            color = palette.rust,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(4.dp.toPx(), 4.dp.toPx()),
            ),
        )
    }

    val lineOffset = TankHeight * (1f - geometry.average)
    Text(
        text = "AVERAGE ${formatDays(geometry.mean)}",
        style = MaterialTheme.typography.labelSmall,
        color = palette.rust,
        modifier = Modifier
            .align(Alignment.TopEnd)
            .offset(y = (lineOffset - 20.dp).coerceAtLeast(0.dp))
            .background(palette.background)
            .padding(start = 6.dp),
    )
}

@Composable
private fun Tank(tank: TankGeometry) {
    val palette = LocalStumperyPalette.current
    Canvas(Modifier.width(TankWidth).height(TankHeight)) {
        val topRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
        val bottomRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        val shape = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(Offset.Zero, size),
                    topLeft = topRadius,
                    topRight = topRadius,
                    bottomRight = bottomRadius,
                    bottomLeft = bottomRadius,
                ),
            )
        }

        drawPath(shape, palette.tankEmpty)
        drawPath(
            path = shape,
            color = if (tank.isEmpty) palette.rust.copy(alpha = 0.7f) else palette.line,
            style = Stroke(width = 1.dp.toPx()),
        )

        if (!tank.isEmpty) {
            clipPath(shape) {
                val top = size.height * (1f - tank.fill)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(palette.sage, palette.moss),
                        startY = top,
                        endY = size.height,
                    ),
                    topLeft = Offset(0f, top),
                    size = Size(size.width, size.height - top),
                )
            }
        }
    }
}
