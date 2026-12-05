package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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

private val WideGap = 14.dp
private val NarrowGap = 8.dp
private val MaxCell = 104.dp
private val SingleCell = 132.dp
private val ShelfHeight = 6.dp

/**
 * The vessel: glass columns standing on one shelf. One to three tanks in one row; four to ten in
 * two rows of at most five. Each glass is measured against the 60-day top of the ladder and holds
 * its light to a single meniscus. The component name and its day count sit under the glass like a
 * specimen label. The whole drawing is one accessibility node.
 */
@Composable
fun Vessel(
    view: VesselView,
    modifier: Modifier = Modifier,
    showLabels: Boolean = true,
) {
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
            .clearAndSetSemantics { contentDescription = summary },
    ) {
        val computed = (maxWidth - gap * (perRow - 1)) / perRow
        val cell = minOf(computed, if (perRow == 1) SingleCell else MaxCell)
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
        TankStrip(
            geometry = geometry,
            indices = indices,
            layout = layout,
            modifier = Modifier.fillMaxWidth().weight(1f),
        )
        if (showLabels) {
            Spacer(Modifier.height(9.dp))
            NameRow(names, indices, layout)
            Spacer(Modifier.height(2.dp))
            DayRow(geometry, indices, layout)
        }
    }
}

@Composable
private fun DayRow(geometry: VesselGeometry, indices: List<Int>, layout: RowLayout) {
    val palette = LocalStumperyPalette.current
    val fontScale = LocalDensity.current.fontScale
    val daySize = if (fontScale > 1.5f) 9.sp else 16.sp
    Row(
        horizontalArrangement = Arrangement.spacedBy(layout.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        indices.forEach { index ->
            Text(
                text = geometry.tanks[index].days.toString(),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = daySize,
                    lineHeight = daySize * 1.25f,
                ),
                color = palette.onShelf,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Clip,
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
    val palette = LocalStumperyPalette.current
    val groupWidth = layout.cell * indices.size + layout.gap * (indices.size - 1)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            Modifier.width(groupWidth).weight(1f),
            horizontalArrangement = Arrangement.spacedBy(layout.gap),
        ) {
            indices.forEach { index ->
                Tank(geometry.tanks[index], Modifier.width(layout.cell).fillMaxHeight())
            }
        }
        Canvas(Modifier.width(groupWidth + 12.dp).height(ShelfHeight)) {
            drawRoundRect(
                color = palette.onShelf.copy(alpha = 0.18f),
                cornerRadius = CornerRadius(2.dp.toPx()),
            )
            drawLine(
                color = palette.onShelf.copy(alpha = 0.32f),
                start = Offset(0f, 0.5.dp.toPx()),
                end = Offset(size.width, 0.5.dp.toPx()),
                strokeWidth = 1.dp.toPx(),
            )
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
                color = palette.onShelf.copy(alpha = 0.62f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(layout.cell),
            )
        }
    }
}

/**
 * One glass. The shoulders are round, the base is square on the shelf. Empty glass is the same
 * glass unlit; a filled one holds its light from the base to the meniscus.
 */
@Suppress("LongMethod") // One linear canvas drawing: shell, light, rungs, specular, rim.
@Composable
private fun Tank(tank: TankGeometry, modifier: Modifier = Modifier) {
    val palette = LocalStumperyPalette.current
    Canvas(modifier) {
        val shoulder = minOf(size.width / 2f, 20.dp.toPx())
        val shape = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(Offset.Zero, size),
                    topLeft = CornerRadius(shoulder),
                    topRight = CornerRadius(shoulder),
                    bottomRight = CornerRadius(4.dp.toPx()),
                    bottomLeft = CornerRadius(4.dp.toPx()),
                ),
            )
        }

        clipPath(shape) {
            drawRect(color = palette.glass)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.30f), Color.Transparent),
                    startY = 0f,
                    endY = 14.dp.toPx(),
                ),
                size = Size(size.width, 14.dp.toPx()),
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
                drawLine(
                    color = palette.onShelf.copy(alpha = 0.90f),
                    start = Offset(0f, top),
                    end = Offset(size.width, top),
                    strokeWidth = 1.6.dp.toPx(),
                )
            }

            for (rung in Rank.entries.drop(1)) {
                val y = size.height * (1f - rung.threshold / VESSEL_SCALE_DAYS.toFloat())
                if (y in 0f..size.height) {
                    drawLine(
                        color = palette.onShelf.copy(alpha = 0.26f),
                        start = Offset(size.width - 11.dp.toPx(), y),
                        end = Offset(size.width - 4.dp.toPx(), y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
            }

            drawLine(
                color = Color.White.copy(alpha = 0.10f),
                start = Offset(6.dp.toPx(), shoulder),
                end = Offset(6.dp.toPx(), size.height - 10.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.12f), Color.Transparent),
                    startY = 0f,
                    endY = 4.dp.toPx(),
                ),
                size = Size(size.width, 4.dp.toPx()),
            )
        }

        drawPath(
            path = shape,
            color = palette.onShelf.copy(alpha = 0.20f),
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}
