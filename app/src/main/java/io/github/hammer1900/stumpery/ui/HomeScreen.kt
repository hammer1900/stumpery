package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.drawscope.Stroke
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
 * Home: the habit name, the rank crest, the vessel and one action. It states the record; it does
 * not advise, cheer, or ask for a daily check-in.
 */
@Composable
fun HomeScreen(
    state: ReplayResult,
    vessels: List<ReplayResult>,
    actions: HomeActions,
    modifier: Modifier = Modifier,
) {
    val palette = LocalStumperyPalette.current
    val view = remember(state) { state.toVesselView() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = palette.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                HomeHero(
                    state = state,
                    view = view,
                    vessels = vessels,
                    actions = actions,
                )
            },
            bottomBar = { RecordBar(actions.recordSlip) },
        ) { padding ->
            Vessel(
                view = view,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            )
        }
    }
}

class HomeActions(
    val selectVessel: (String) -> Unit,
    val newVessel: () -> Unit,
    val recordSlip: () -> Unit,
    val openChronicle: () -> Unit,
)

@Composable
private fun HomeHero(
    state: ReplayResult,
    view: VesselView,
    vessels: List<ReplayResult>,
    actions: HomeActions,
) {
    val palette = LocalStumperyPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.plate)
            .padding(horizontal = 22.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = displayHabitName(vessels, state),
                style = MaterialTheme.typography.displayMedium,
                color = palette.onPlate,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            VesselSwitcher(
                vessels = vessels,
                actions = actions,
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Crest(fill = view.fill, rank = view.rank, modifier = Modifier.size(56.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = view.rank.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.onPlate,
                )
                Text(
                    text = rankSubtitle(view),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    ),
                    color = palette.onPlate.copy(alpha = 0.65f),
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        FillMeter(fill = view.fill)
    }
}

@Composable
private fun VesselSwitcher(
    vessels: List<ReplayResult>,
    actions: HomeActions,
) {
    val palette = LocalStumperyPalette.current
    var open by remember { mutableStateOf(false) }
    Box {
        Box(
            modifier = Modifier
                .size(48.dp)
                .semantics { contentDescription = "Switch vessel" }
                .clickable(role = Role.Button, onClickLabel = "Switch vessel") { open = true },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(14.dp)) {
                val color = palette.onPlate.copy(alpha = 0.7f)
                drawLine(
                    color = color,
                    start = Offset(size.width * 0.15f, size.height * 0.38f),
                    end = Offset(size.width * 0.5f, size.height * 0.7f),
                    strokeWidth = 1.5.dp.toPx(),
                )
                drawLine(
                    color = color,
                    start = Offset(size.width * 0.5f, size.height * 0.7f),
                    end = Offset(size.width * 0.85f, size.height * 0.38f),
                    strokeWidth = 1.5.dp.toPx(),
                )
            }
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            vessels.forEach { vessel ->
                DropdownMenuItem(
                    text = { Text(displayHabitName(vessels, vessel)) },
                    onClick = {
                        open = false
                        actions.selectVessel(vessel.vesselId)
                    },
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text("History") },
                onClick = {
                    open = false
                    actions.openChronicle()
                },
            )
            DropdownMenuItem(
                text = { Text("New vessel") },
                onClick = {
                    open = false
                    actions.newVessel()
                },
            )
        }
    }
}

@Composable
private fun FillMeter(fill: Double) {
    val palette = LocalStumperyPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(3.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(palette.onPlate.copy(alpha = 0.14f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fill.coerceIn(0.0, 1.0).toFloat())
                .fillMaxHeight()
                .background(crestColor(palette, fill)),
        )
    }
}

@Composable
private fun RecordBar(onRecordSlip: () -> Unit) {
    val palette = LocalStumperyPalette.current
    Surface(color = palette.background, tonalElevation = 3.dp) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding()) {
            HorizontalDivider(color = palette.line)
            Button(
                onClick = onRecordSlip,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.moss,
                    contentColor = palette.background,
                ),
            ) {
                Text(
                    text = "Record a slip",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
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
