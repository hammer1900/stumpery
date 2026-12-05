package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.hammer1900.stumpery.record.ReplayResult
import io.github.hammer1900.stumpery.ui.theme.LocalStumperyPalette
import io.github.hammer1900.stumpery.vessel.VesselView
import io.github.hammer1900.stumpery.vessel.formatDays
import io.github.hammer1900.stumpery.vessel.toVesselView

/**
 * Home: the habit name and the rank written on paper, and below them a shelf that holds the
 * vessel and the one action. Paper and light; facts only: no advice, no cheer, no daily check-in.
 */
@Suppress("LongMethod")
@Composable
fun HomeScreen(
    state: ReplayResult,
    vessels: List<ReplayResult>,
    actions: HomeActions,
    modifier: Modifier = Modifier,
) {
    val palette = LocalStumperyPalette.current
    val view = remember(state) { state.toVesselView() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
    ) {
        Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp)) {
            HabitNameSwitcher(
                name = displayHabitName(vessels, state),
                vessels = vessels,
                selected = state,
                actions = actions,
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Crest(
                    light = view.mean / 60.0,
                    rank = view.rank,
                    modifier = Modifier.size(44.dp),
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = view.rank.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.text,
                    )
                    Text(
                        text = rankSubtitle(view),
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.muted,
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(palette.shelf),
        ) {
            ShelfBackdrop(Modifier.matchParentSize())
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 14.dp),
            ) {
                Vessel(
                    view = view,
                    modifier = Modifier.fillMaxWidth().weight(1f),
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    QuietPill(
                        label = "Record a slip",
                        onClick = actions.recordSlip,
                        onShelf = true,
                    )
                }
            }
        }
    }
}

/** The niche is a recess, not a card: a faint back light, a top shadow and a floor shadow. */
@Composable
private fun ShelfBackdrop(modifier: Modifier = Modifier) {
    val palette = LocalStumperyPalette.current
    Canvas(modifier) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(palette.moss.copy(alpha = 0.10f), Color.Transparent),
                startY = 0f,
                endY = size.height * 0.62f,
            ),
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(palette.glow.copy(alpha = 0.045f), Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 0.54f),
                radius = size.width * 0.85f,
            ),
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Black.copy(alpha = 0.30f), Color.Transparent),
                startY = 0f,
                endY = 28.dp.toPx(),
            ),
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.12f)),
                startY = size.height - 120.dp.toPx(),
                endY = size.height,
            ),
        )
    }
}

class HomeActions(
    val selectVessel: (String) -> Unit,
    val newVessel: () -> Unit,
    val recordSlip: () -> Unit,
    val openChronicle: () -> Unit,
)

@Suppress("LongMethod")
@Composable
private fun HabitNameSwitcher(
    name: String,
    vessels: List<ReplayResult>,
    selected: ReplayResult,
    actions: HomeActions,
) {
    val palette = LocalStumperyPalette.current
    var open by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Switch vessel. $name"
                }
                .clickable(role = Role.Button, onClickLabel = "Switch vessel") { open = true },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.displayMedium,
                color = palette.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Spacer(Modifier.width(10.dp))
            Canvas(Modifier.size(12.dp)) {
                val stroke = 1.6.dp.toPx()
                val color = palette.muted
                drawLine(
                    color = color,
                    start = Offset(size.width * 0.1f, size.height * 0.34f),
                    end = Offset(size.width * 0.5f, size.height * 0.7f),
                    strokeWidth = stroke,
                )
                drawLine(
                    color = color,
                    start = Offset(size.width * 0.5f, size.height * 0.7f),
                    end = Offset(size.width * 0.9f, size.height * 0.34f),
                    strokeWidth = stroke,
                )
            }
        }

        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            containerColor = palette.surface,
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 0.dp,
            shadowElevation = 8.dp,
        ) {
            Text(
                text = "Vessels",
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted,
                modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 4.dp),
            )
            vessels.forEach { vessel ->
                MenuRow(
                    label = displayHabitName(vessels, vessel),
                    selected = vessel.vesselId == selected.vesselId,
                    onClick = {
                        open = false
                        actions.selectVessel(vessel.vesselId)
                    },
                )
            }
            HorizontalDivider(
                color = palette.line,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
            MenuRow(
                label = "History",
                selected = false,
                onClick = {
                    open = false
                    actions.openChronicle()
                },
            )
            MenuRow(
                label = "New vessel",
                selected = false,
                onClick = {
                    open = false
                    actions.newVessel()
                },
            )
        }
    }
}

@Composable
private fun MenuRow(label: String, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalStumperyPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = if (selected) palette.moss else palette.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun rankSubtitle(view: VesselView): String {
    val dayUnit = if (view.mean == 1.0) "day" else "days"
    val tankUnit = if (view.tanks.size == 1) "tank" else "tanks"
    return "${formatDays(view.mean)} $dayUnit · ${view.tanks.size} $tankUnit"
}

private fun displayHabitName(vessels: List<ReplayResult>, vessel: ReplayResult): String {
    val duplicates = vessels.count { it.habitName == vessel.habitName } > 1
    return if (duplicates) {
        val ordinal = vessels.filter { it.habitName == vessel.habitName }
            .indexOfFirst { it.vesselId == vessel.vesselId } + 1
        "${vessel.habitName} $ordinal"
    } else {
        vessel.habitName
    }
}
