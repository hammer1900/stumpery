package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.stumpery.record.Rank
import io.github.hammer1900.stumpery.ui.theme.LocalStumperyPalette
import io.github.hammer1900.stumpery.vessel.TankGeometry
import io.github.hammer1900.stumpery.vessel.VESSEL_SCALE_DAYS
import io.github.hammer1900.stumpery.vessel.VesselGeometry
import io.github.hammer1900.stumpery.vessel.VesselView
import io.github.hammer1900.stumpery.vessel.accessibleSummary
import io.github.hammer1900.stumpery.vessel.computeVesselGeometry
import io.github.hammer1900.stumpery.vessel.tankDisplayNames

private val WideGap = 16.dp
private val NarrowGap = 8.dp
private val MaxCell = 100.dp
private val SingleCell = 140.dp

/**
 * The vessel. One to three tanks in one row; four to ten in two rows of at most five. The glass is
 * measured against the 60-day top of the ladder; the rungs are etched on the inner left edge. Day
 * counts above, component names below. The whole drawing is one accessibility node.
 *
 * The vessel is drawn for a dark niche: the light in the glass is the only saturated thing.
 */
@Composable
fun Vessel(
    view: VesselView,
    modifier: Modifier = Modifier,
    showLabels: Boolean = true,
) {
    val palette = LocalStumperyPalette.current
    val geometry = remember(view) { computeVesselGeometry(view) }
    val names = remember(view.tanks) { tankDisplayNames(view.tanks) }
    val summary = remember(view) { accessibleSummary(view) }
    val count = view.tanks.size
    val perRow = if (count <= 3) count else (count + 1) / 2
    val gap = if (count > 3) NarrowGap else WideGap
    val chunks = view.tanks.indices.chunked(perRow.coerceAtLeast(1))

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.glow.copy(alpha = 0.08f), Color.Transparent),
                        center = Offset(size.width / 2f, size.height * 0.55f),
                        radius = size.maxDimension * 0.72f,
                    ),
                )
            }
            .clearAndSetSemantics { contentDescription = summary },
    ) {
        val computed = (maxWidth - gap * (perRow - 1)) / perRow
        val cell = minOf(computed, if (perRow == 1) SingleCell else MaxCell)
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            chunks.forEach { indices ->
                VesselRow(
                    geometry = geometry,
                    names = names,
                    indices = indices,
                    layout = RowLayout(cell, gap),
                    showLabels = showLabels,
                )
            }
        }
    }
}

private data class RowLayout(val cell: Dp, val gap: Dp)

@Composable
private fun ColumnScope.VesselRow(
    geometry: VesselGeometry,
    names: List<String>,
    indices: List<Int>,
    layout: RowLayout,
    showLabels: Boolean,
) {
    Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (showLabels) {
            DayRow(geometry, indices, layout)
            Spacer(Modifier.height(4.dp))
        }
        TankStrip(
            geometry = geometry,
            indices = indices,
            layout = layout,
            modifier = Modifier.fillMaxWidth().weight(1f),
        )
        if (showLabels) {
            Spacer(Modifier.height(6.dp))
            NameRow(names, indices, layout)
        }
    }
}

@Composable
private fun DayRow(geometry: VesselGeometry, indices: List<Int>, layout: RowLayout) {
    val palette = LocalStumperyPalette.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(layout.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        indices.forEach { index ->
            Text(
                text = geometry.tanks[index].days.toString(),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    letterSpacing = 0.sp,
                ),
                color = palette.onPlate,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(layout.cell),
            )
        }
    }
}

@Composable
private fun TankStrip(
    geometry: VesselGeometry,
    indices: List<Int>,
    layout: RowLayout,
    modifier: Modifier = Modifier,
) {
    val groupWidth = layout.cell * indices.size + layout.gap * (indices.size - 1)
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(Modifier.width(groupWidth).fillMaxHeight()) {
            Row(
                Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(layout.gap),
            ) {
                indices.forEach { index ->
                    Tank(geometry.tanks[index], Modifier.width(layout.cell).fillMaxHeight())
                }
            }
        }
    }
}

@Composable
private fun NameRow(names: List<String>, indices: List<Int>, layout: RowLayout) {
    val palette = LocalStumperyPalette.current
    val fontScale = LocalDensity.current.fontScale
    val nameSize = if (fontScale > 1.5f) 7.sp else 12.sp
    Row(horizontalArrangement = Arrangement.spacedBy(layout.gap)) {
        indices.forEach { index ->
            Text(
                text = names[index],
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = nameSize,
                    lineHeight = nameSize * 1.3f,
                    letterSpacing = 0.1.sp,
                ),
                color = palette.onPlate.copy(alpha = 0.55f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(layout.cell),
            )
        }
    }
}

@Suppress("LongMethod")
@Composable
private fun Tank(tank: TankGeometry, modifier: Modifier = Modifier) {
    val palette = LocalStumperyPalette.current
    Canvas(modifier) {
        val topRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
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

        drawRoundRect(
            color = Color.Black.copy(alpha = 0.20f),
            topLeft = Offset(0f, 3.dp.toPx()),
            size = Size(size.width, size.height),
            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
        )
        drawPath(
            path = shape,
            brush = Brush.verticalGradient(
                colors = listOf(palette.plate, palette.heroBottom),
            ),
        )

        clipPath(shape) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.18f), Color.Transparent),
                    startY = 0f,
                    endY = 8.dp.toPx(),
                ),
            )
            if (!tank.isEmpty) {
                val top = size.height * (1f - tank.fill)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(palette.glow, palette.sage, palette.moss),
                        startY = top,
                        endY = size.height,
                    ),
                    topLeft = Offset(0f, top),
                    size = Size(size.width, size.height - top),
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(palette.glow.copy(alpha = 0.18f), Color.Transparent),
                        startY = (top - 14.dp.toPx()).coerceAtLeast(0f),
                        endY = top,
                    ),
                    topLeft = Offset(0f, (top - 14.dp.toPx()).coerceAtLeast(0f)),
                    size = Size(size.width, (top - (top - 14.dp.toPx()).coerceAtLeast(0f))),
                )
                drawLine(
                    color = palette.onPlate.copy(alpha = 0.55f),
                    start = Offset(2.dp.toPx(), top + 1.dp.toPx()),
                    end = Offset(size.width - 2.dp.toPx(), top + 1.dp.toPx()),
                    strokeWidth = 1.2.dp.toPx(),
                )
            }

            for (rung in Rank.entries.drop(1)) {
                val y = size.height * (1f - rung.threshold / VESSEL_SCALE_DAYS.toFloat())
                if (y in 0f..size.height) {
                    drawLine(
                        color = palette.onPlate.copy(alpha = 0.26f),
                        start = Offset(3.dp.toPx(), y),
                        end = Offset(10.dp.toPx(), y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
            }

            drawLine(
                color = Color.White.copy(alpha = 0.06f),
                start = Offset(4.dp.toPx(), 8.dp.toPx()),
                end = Offset(4.dp.toPx(), size.height - 8.dp.toPx()),
                strokeWidth = 1.dp.toPx(),
            )
        }

        drawPath(
            path = shape,
            color = palette.onPlate.copy(alpha = 0.14f),
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}
