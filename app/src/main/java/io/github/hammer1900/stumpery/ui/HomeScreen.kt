package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.stumpery.record.ReplayResult
import io.github.hammer1900.stumpery.ui.theme.LocalStumperyPalette
import io.github.hammer1900.stumpery.vessel.VesselView
import io.github.hammer1900.stumpery.vessel.formatDays
import io.github.hammer1900.stumpery.vessel.toVesselView

/**
 * Home: the habit name and rank on paper, one dark niche holding the vessel, and a quiet action.
 * Paper and glass; the light is the record. Facts only — no advice, no cheer, no daily check-in.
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
        Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 18.dp)) {
            HabitNameSwitcher(
                name = displayHabitName(vessels, state),
                vessels = vessels,
                selected = state,
                actions = actions,
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Crest(
                    light = view.mean / 60.0,
                    rank = view.rank,
                    modifier = Modifier.size(48.dp),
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

        Spacer(Modifier.height(18.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 24.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.verticalGradient(listOf(palette.heroTop, palette.heroBottom))),
        ) {
            Vessel(
                view = view,
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            QuietAction(label = "Record a slip", onClick = actions.recordSlip)
        }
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
                .semantics { contentDescription = "Switch vessel" }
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
            Spacer(Modifier.width(8.dp))
            Canvas(Modifier.size(14.dp)) {
                val color = palette.muted
                val stroke = 1.4.dp.toPx()
                drawLine(
                    color = color,
                    start = Offset(size.width * 0.12f, size.height * 0.36f),
                    end = Offset(size.width * 0.5f, size.height * 0.68f),
                    strokeWidth = stroke,
                )
                drawLine(
                    color = color,
                    start = Offset(size.width * 0.5f, size.height * 0.68f),
                    end = Offset(size.width * 0.88f, size.height * 0.36f),
                    strokeWidth = stroke,
                )
            }
        }

        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            containerColor = palette.surface,
            shape = RoundedCornerShape(14.dp),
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(
                    color = if (selected) palette.sage else Color.Transparent,
                    shape = CircleShape,
                ),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = palette.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun QuietAction(label: String, onClick: () -> Unit) {
    val palette = LocalStumperyPalette.current
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(palette.surface)
            .border(1.dp, palette.line, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                letterSpacing = 0.2.sp,
            ),
            color = palette.text,
        )
    }
}

private fun rankSubtitle(view: VesselView): String {
    val unit = if (view.tanks.size == 1) "tank" else "tanks"
    return "${formatDays(view.mean)} days · ${view.tanks.size} $unit"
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
