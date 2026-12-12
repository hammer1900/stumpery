package io.github.hammer1900.unhook.ui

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.unhook.record.Rank
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette
import io.github.hammer1900.unhook.vessel.TankGeometry
import io.github.hammer1900.unhook.vessel.VESSEL_SCALE_DAYS
import io.github.hammer1900.unhook.vessel.VesselGeometry
import io.github.hammer1900.unhook.vessel.VesselView
import io.github.hammer1900.unhook.vessel.accessibleSummary
import io.github.hammer1900.unhook.vessel.computeVesselGeometry
import io.github.hammer1900.unhook.vessel.tankDisplayNames

private val WideGap = 16.dp
private val NarrowGap = 10.dp
private val MaxCell = 92.dp
private val SingleCell = 120.dp
private val ShelfHeight = 4.dp

/**
 * The vessel: cell columns standing on one shelf. One to three tanks in one row; four to ten in
 * two rows of at most five. Each glass is a 90-day scale and the rank ladder tops at 90; the glass and the
 * ladder share the same top. The light holds to a single meniscus. Day counts above,
 * component names below. The whole drawing is one accessibility node.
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
        if (showLabels) {
            DayRow(geometry, indices, layout)
            Spacer(Modifier.height(8.dp))
        }
        TankStrip(
            geometry = geometry,
            indices = indices,
            layout = layout,
            modifier = Modifier.fillMaxWidth().weight(1f),
        )
        if (showLabels) {
            Spacer(Modifier.height(10.dp))
            NameRow(names, indices, layout)
        }
    }
}

@Composable
private fun DayRow(geometry: VesselGeometry, indices: List<Int>, layout: RowLayout) {
    val palette = LocalUnhookPalette.current
    val fontScale = LocalDensity.current.fontScale
    Row(
        horizontalArrangement = Arrangement.spacedBy(layout.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        indices.forEach { index ->
            val text = geometry.tanks[index].days.toString()
            val size = dayLabelSize(text.length, layout.cell.value, fontScale)
            Text(
                text = text,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = size.sp,
                    lineHeight = (size + 4f).sp,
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

/**
 * The day count sits above a fixed-width cell, so a long count shrinks instead of clipping. The
 * ceiling is 18sp; the floor is the same 7sp base the component caption uses at 320dp and 200%
 * text, which is 14sp physical there and still fits six digits in a ten-tank cell.
 */
internal fun dayLabelSize(digits: Int, cell: Float, fontScale: Float): Float {
    val fit = cell / (digits * DIGIT_WIDTH_EM * fontScale.coerceAtLeast(0.1f))
    return minOf(18f, fit).coerceAtLeast(7f)
}

private const val DIGIT_WIDTH_EM = 0.55f

@Composable
private fun TankStrip(
    geometry: VesselGeometry,
    indices: List<Int>,
    layout: RowLayout,
    modifier: Modifier = Modifier,
) {
    val palette = LocalUnhookPalette.current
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
        Box(
            Modifier
                .width(groupWidth + 12.dp)
                .height(ShelfHeight)
                .background(palette.onShelf.copy(alpha = 0.22f), RoundedCornerShape(2.dp)),
        )
    }
}

@Composable
private fun NameRow(names: List<String>, indices: List<Int>, layout: RowLayout) {
    val palette = LocalUnhookPalette.current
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
                color = palette.onShelf.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(layout.cell),
            )
        }
    }
}

/**
 * One cell. The body is squared off with a small corner radius and a positive terminal on top;
 * the terminal is outside the glass and never fills. The light is the tank's own 90-day level,
 * a slip empties it, and the ticks stay at the absolute ladder thresholds.
 */
@Suppress("LongMethod") // One linear canvas drawing: cell, light, ticks, specular, rim.
@Composable
private fun Tank(tank: TankGeometry, modifier: Modifier = Modifier) {
    val palette = LocalUnhookPalette.current
    Canvas(modifier) {
        val nubHeight = 3.dp.toPx()
        val radius = minOf(6.dp.toPx(), size.width * 0.2f)
        val bodyTop = nubHeight
        val bodyHeight = size.height - bodyTop
        val nubWidth = size.width * 0.4f
        val nubLeft = (size.width - nubWidth) / 2f
        val nubRight = nubLeft + nubWidth
        val nubRadius = 1.dp.toPx()

        // One outline: body shoulders, the terminal, and the square base.
        val cell = Path().apply {
            moveTo(radius, bodyTop)
            lineTo(nubLeft, bodyTop)
            lineTo(nubLeft, nubRadius)
            quadraticTo(nubLeft, 0f, nubLeft + nubRadius, 0f)
            lineTo(nubRight - nubRadius, 0f)
            quadraticTo(nubRight, 0f, nubRight, nubRadius)
            lineTo(nubRight, bodyTop)
            lineTo(size.width - radius, bodyTop)
            quadraticTo(size.width, bodyTop, size.width, bodyTop + radius)
            lineTo(size.width, size.height - radius)
            quadraticTo(size.width, size.height, size.width - radius, size.height)
            lineTo(radius, size.height)
            quadraticTo(0f, size.height, 0f, size.height - radius)
            lineTo(0f, bodyTop + radius)
            quadraticTo(0f, bodyTop, radius, bodyTop)
            close()
        }
        val body = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(0f, bodyTop, size.width, size.height),
                    cornerRadius = CornerRadius(radius),
                ),
            )
        }

        drawPath(cell, color = palette.glass)
        clipPath(body) {
            if (!tank.isEmpty) {
                val top = bodyTop + bodyHeight * (1f - tank.fill)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(palette.lightTop, palette.lightMid, palette.lightBase),
                        startY = top,
                        endY = size.height,
                    ),
                    topLeft = Offset(0f, top),
                    size = Size(size.width, size.height - top),
                )
                drawLine(
                    color = palette.onShelf.copy(alpha = 0.85f),
                    start = Offset(0f, top),
                    end = Offset(size.width, top),
                    strokeWidth = 1.5.dp.toPx(),
                )
            }

            for (rung in Rank.entries.drop(1)) {
                val y = bodyTop + bodyHeight * (1f - rung.threshold / VESSEL_SCALE_DAYS.toFloat())
                if (y in bodyTop..size.height) {
                    drawLine(
                        color = palette.onShelf.copy(alpha = 0.28f),
                        start = Offset(4.dp.toPx(), y),
                        end = Offset(11.dp.toPx(), y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
            }

            drawLine(
                color = Color.White.copy(alpha = 0.10f),
                start = Offset(6.dp.toPx(), bodyTop + radius),
                end = Offset(6.dp.toPx(), size.height - 10.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
            )
        }

        drawPath(
            path = cell,
            color = palette.onShelf.copy(alpha = 0.18f),
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}
