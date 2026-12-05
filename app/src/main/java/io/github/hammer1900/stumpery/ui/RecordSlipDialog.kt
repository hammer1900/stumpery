package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.hammer1900.stumpery.record.ReplayResult
import io.github.hammer1900.stumpery.record.TankState
import io.github.hammer1900.stumpery.ui.theme.LocalStumperyPalette
import java.time.LocalDate

/** Record a slip: one tank, a date (today by default, never future), then confirm. */
@Composable
fun RecordSlipDialog(
    state: ReplayResult,
    today: LocalDate,
    busy: Boolean,
    onDismiss: () -> Unit,
    onRecord: (tankId: Int, date: LocalDate) -> Unit,
) {
    val palette = LocalStumperyPalette.current
    var tankId by remember { mutableIntStateOf(state.tanks.first().id) }
    var date by remember { mutableStateOf(today) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Text(
                text = "Record a slip",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.text,
            )
        },
        text = {
            Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                Text(
                    text = "A slip empties one tank. The other tanks keep their days.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted,
                )
                Spacer(Modifier.height(12.dp))
                TankChooser(
                    tanks = state.tanks,
                    selectedId = tankId,
                    onSelect = { tankId = it },
                )
                Spacer(Modifier.height(10.dp))
                DateStepper(
                    date = date,
                    earliest = state.setupDate,
                    latest = today,
                    onChange = { date = it },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onRecord(tankId, date) },
                enabled = !busy,
            ) {
                Text("Record")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun TankChooser(
    tanks: List<TankState>,
    selectedId: Int,
    onSelect: (Int) -> Unit,
) {
    val palette = LocalStumperyPalette.current
    Column {
        tanks.forEach { tank ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = selectedId == tank.id,
                        onClick = { onSelect(tank.id) },
                        role = Role.RadioButton,
                    )
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = selectedId == tank.id, onClick = null)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = tank.displayName(tanks),
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.text,
                    )
                    Text(
                        text = "${tank.days} ${if (tank.days == 1) "day" else "days"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.muted,
                    )
                }
            }
        }
    }
}

@Composable
private fun DateStepper(
    date: LocalDate,
    earliest: LocalDate,
    latest: LocalDate,
    onChange: (LocalDate) -> Unit,
) {
    val palette = LocalStumperyPalette.current
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(
                onClick = { onChange(date.minusDays(1)) },
                enabled = date > earliest,
            ) {
                Text("−")
            }
            Text(
                text = date.toString(),
                style = MaterialTheme.typography.bodyLarge,
                color = palette.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = { onChange(date.plusDays(1)) },
                enabled = date < latest,
            ) {
                Text("+")
            }
        }
        if (date != latest) {
            TextButton(onClick = { onChange(latest) }) {
                Text("Today")
            }
        }
    }
}
