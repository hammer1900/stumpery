package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.stumpery.ui.theme.LocalStumperyPalette
import io.github.hammer1900.stumpery.vessel.TankGeometry
import io.github.hammer1900.stumpery.vessel.VesselGeometry
import io.github.hammer1900.stumpery.vessel.VesselView
import io.github.hammer1900.stumpery.vessel.accessibleSummary
import io.github.hammer1900.stumpery.vessel.computeVesselGeometry
import io.github.hammer1900.stumpery.vessel.formatDays
import io.github.hammer1900.stumpery.vessel.tankDisplayNames

private val WideGap = 16.dp
private val NarrowGap = 8.dp
private val MaxCell = 100.dp
private val SingleCell = 140.dp

/**
 * The vessel. One to three tanks in one row; four to ten in two rows of at most five. The day
 * counts sit above, the component names below. The average is a dashed rust line per row at the
 * same fraction; the label appears once. The whole drawing is one accessibility node with the
 * full names, days, rank and average.
 */
@Composable
fun Vessel(view: VesselView, modifier: Modifier = Modifier) {
    val palette = LocalStumperyPalette.current
    val geometry = remember(view) { computeVesselGeometry(view) }
    val names = remember(view.tanks) { tankDisplayNames(view.tanks) }
    val summary = remember(view) { accessibleSummary(view) }
    val count = view.tanks.size
    val perRow = if (count <= 3) count else (count + 1) / 2
    val gap = if (count > 3) NarrowGap else WideGap
    val chunks = view.tanks.indices.chunked(perRow.coerceAtLeast(1))

    BoxWithConstraints(
        modifier = modifier.fillMaxSize().clearAndSetSemantics { contentDescription = summary },
    ) {
        val computed = (maxWidth - gap * (perRow - 1)) / perRow
        val cell = minOf(computed, if (perRow == 1) SingleCell else MaxCell)
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            chunks.forEachIndexed { rowIndex, indices ->
                VesselRow(
                    geometry = geometry,
                    names = names,
                    indices = indices,
                    layout = RowLayout(cell, gap),
                    showAverageLabel = rowIndex == 0,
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
    showAverageLabel: Boolean,
) {
    Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        DayRow(geometry, indices, layout)
        Spacer(Modifier.height(4.dp))
        TankStrip(
            geometry = geometry,
            indices = indices,
            layout = layout,
            showAverageLabel = showAverageLabel,
            modifier = Modifier.fillMaxWidth().weight(1f),
        )
        Spacer(Modifier.height(4.dp))
        NameRow(names, indices, layout)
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
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    letterSpacing = 0.sp,
                ),
                color = palette.text,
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
    showAverageLabel: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalStumperyPalette.current
    val groupWidth = layout.cell * indices.size + layout.gap * (indices.size - 1)

    Box(modifier, contentAlignment = Alignment.Center) {
        BoxWithConstraints(Modifier.width(groupWidth).fillMaxHeight()) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(layout.gap)) {
                indices.forEach { index ->
                    Tank(geometry.tanks[index], Modifier.width(layout.cell).fillMaxHeight())
                }
            }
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
            if (showAverageLabel) {
                val lineOffset = maxHeight * (1f - geometry.average)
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
        }
    }
}

@Composable
private fun NameRow(names: List<String>, indices: List<Int>, layout: RowLayout) {
    val palette = LocalStumperyPalette.current
    Row(horizontalArrangement = Arrangement.spacedBy(layout.gap)) {
        indices.forEach { index ->
            Text(
                text = names[index],
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    lineHeight = 11.sp,
                    letterSpacing = 0.2.sp,
                ),
                color = palette.muted,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(layout.cell),
            )
        }
    }
}

@Composable
private fun Tank(tank: TankGeometry, modifier: Modifier = Modifier) {
    val palette = LocalStumperyPalette.current
    Canvas(modifier) {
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
