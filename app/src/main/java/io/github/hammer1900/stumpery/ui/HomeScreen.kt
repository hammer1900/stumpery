package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.hammer1900.stumpery.record.Mode
import io.github.hammer1900.stumpery.record.ReplayResult
import io.github.hammer1900.stumpery.ui.theme.LocalStumperyPalette
import io.github.hammer1900.stumpery.vessel.VesselView
import io.github.hammer1900.stumpery.vessel.formatDays
import io.github.hammer1900.stumpery.vessel.tankDisplayNames
import io.github.hammer1900.stumpery.vessel.toVesselView

/**
 * Home: the title, the vessel, the tank list and one action. It states the record; it does not
 * advise, cheer, or ask for a daily check-in.
 */
@Composable
fun HomeScreen(
    state: ReplayResult,
    onRecordSlip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalStumperyPalette.current
    val view = remember(state) { state.toVesselView() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
            Text(
                text = "STUMPERY",
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted,
            )

            Spacer(Modifier.height(14.dp))
            RankPlate(view)
            Spacer(Modifier.height(30.dp))
            Vessel(view)
            Spacer(Modifier.height(26.dp))
            TankList(view)
            Spacer(Modifier.height(26.dp))

            OutlinedButton(
                onClick = onRecordSlip,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, palette.line),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.text),
            ) {
                Text(
                    text = "Record a slip",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "A day with no slip is a held day.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun RankPlate(view: VesselView) {
    val palette = LocalStumperyPalette.current
    Surface(color = palette.plate, shape = RoundedCornerShape(10.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Crest(fill = view.fill, modifier = Modifier.size(width = 34.dp, height = 42.dp))
                Spacer(Modifier.size(16.dp))
                Column {
                    Text(
                        text = view.rank.title,
                        style = MaterialTheme.typography.displayMedium,
                        color = palette.onPlate,
                    )
                    Text(
                        text = rankSubtitle(view),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.onPlate.copy(alpha = 0.68f),
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(palette.onPlate.copy(alpha = 0.14f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(view.fill.coerceIn(0.0, 1.0).toFloat())
                        .height(3.dp)
                        .background(crestColor(palette, view.fill)),
                )
            }
        }
    }
}

@Composable
private fun TankList(view: VesselView) {
    val palette = LocalStumperyPalette.current
    val names = remember(view.tanks) { tankDisplayNames(view.tanks) }

    Column {
        HorizontalDivider(color = palette.line)
        view.tanks.forEachIndexed { index, tank ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${('A' + index)} · ${names[index]}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.text,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${tank.days} ${if (tank.days == 1) "day" else "days"}",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.muted,
                )
            }
            HorizontalDivider(color = palette.line.copy(alpha = 0.6f))
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = "RANK",
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted,
                modifier = Modifier.padding(top = 3.dp),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = "${view.rank.title} · ${formatDays(view.mean)} days average",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.text,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

private fun rankSubtitle(view: VesselView): String = when (view.mode) {
    Mode.TOGETHER -> "${formatDays(view.mean)} days · one tank"
    Mode.SPLIT -> "${formatDays(view.mean)} days · average of three tanks"
}
