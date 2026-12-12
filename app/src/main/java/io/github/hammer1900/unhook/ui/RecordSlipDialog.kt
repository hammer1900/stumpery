package io.github.hammer1900.unhook.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.hammer1900.unhook.record.ReplayResult
import io.github.hammer1900.unhook.record.SlipPreview
import io.github.hammer1900.unhook.record.TankState
import io.github.hammer1900.unhook.record.previewSlip
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Record a slip: one tank, a date (today by default, never future), then Yes/No. */
@Composable
fun RecordSlipDialog(
    state: ReplayResult,
    today: LocalDate,
    busy: Boolean,
    onDismiss: () -> Unit,
    onRecord: (tankId: Int, date: LocalDate) -> Unit,
) {
    val palette = LocalUnhookPalette.current
    var draft by remember {
        mutableStateOf(SlipDraft(state.tanks.first().id, today))
    }
    var confirming by remember { mutableStateOf(false) }
    var sent by remember { mutableStateOf(false) }

    if (confirming) {
        ConfirmSlipDialog(
            preview = previewSlip(state, draft.tankId),
            date = draft.date,
            busy = busy,
            onNo = {
                if (!busy) confirming = false
            },
            onYes = {
                if (!sent) {
                    sent = true
                    onRecord(draft.tankId, draft.date)
                }
            },
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Record a slip",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.text,
            )
        },
        text = {
            SlipForm(
                state = state,
                draft = draft,
                today = today,
                onDraft = { draft = it },
            )
        },
        confirmButton = {
            DialogAction(
                label = "Record the slip",
                onClick = { confirming = true },
                enabled = !busy,
                emphasised = true,
            )
        },
        dismissButton = {
            DialogAction(label = "Cancel", onClick = onDismiss)
        },
    )
}

/** The one thing the app asks before it writes: are you sure? Yes or No. */
@Composable
private fun ConfirmSlipDialog(
    preview: SlipPreview,
    date: LocalDate,
    busy: Boolean,
    onNo: () -> Unit,
    onYes: () -> Unit,
) {
    val palette = LocalUnhookPalette.current
    val day = date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
    AlertDialog(
        onDismissRequest = { if (!busy) onNo() },
        containerColor = palette.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Are you sure?",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.text,
            )
        },
        text = {
            Column {
                Text(
                    text = if (preview.alreadyDark) {
                        "${preview.tankName} is already empty on $day. " +
                            "The slip is written and nothing changes."
                    } else {
                        "This empties ${preview.tankName}. It held ${preview.daysHeld} " +
                            "${if (preview.daysHeld == 1) "day" else "days"} on $day."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.text,
                )
                if (!preview.alreadyDark) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (preview.rankBefore == preview.rankAfter) {
                            "Rank holds at ${preview.rankAfter.title}."
                        } else {
                            "Rank ${preview.rankBefore.title} → ${preview.rankAfter.title}."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.muted,
                    )
                }
            }
        },
        confirmButton = {
            DialogAction(label = "Yes", onClick = onYes, enabled = !busy)
        },
        dismissButton = {
            DialogAction(label = "No", onClick = onNo, enabled = !busy, emphasised = true)
        },
    )
}

private data class SlipDraft(val tankId: Int, val date: LocalDate)

@Composable
private fun SlipForm(
    state: ReplayResult,
    draft: SlipDraft,
    today: LocalDate,
    onDraft: (SlipDraft) -> Unit,
) {
    val palette = LocalUnhookPalette.current
    val maxHeight = if (state.tanks.size <= 3) 560.dp else 380.dp
    Column(Modifier.heightIn(max = maxHeight).verticalScroll(rememberScrollState())) {
        Text(
            text = state.habitName,
            style = MaterialTheme.typography.titleMedium,
            color = palette.text,
        )
        Text(
            text = if (state.tanks.size == 1) {
                "A slip empties the only tank."
            } else {
                "A slip empties one tank. The other tanks keep their days."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = palette.muted,
        )
        Spacer(Modifier.height(12.dp))
        if (state.tanks.size > 1) {
            TankChooser(
                tanks = state.tanks,
                selectedId = draft.tankId,
                onSelect = { onDraft(draft.copy(tankId = it)) },
            )
            Spacer(Modifier.height(10.dp))
        }
        DateStepper(
            date = draft.date,
            earliest = state.setupDate,
            latest = today,
            onChange = { onDraft(draft.copy(date = it)) },
        )
    }
}

@Composable
private fun TankChooser(
    tanks: List<TankState>,
    selectedId: Int,
    onSelect: (Int) -> Unit,
) {
    val palette = LocalUnhookPalette.current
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
                    .heightIn(min = 48.dp)
                    .padding(vertical = 8.dp),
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
    val palette = LocalUnhookPalette.current
    val formatted = date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
    Column {
        Text(
            text = "Date",
            style = MaterialTheme.typography.labelSmall,
            color = palette.muted,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            DayStepButton(
                label = "‹",
                description = "Previous day",
                enabled = date > earliest,
                onClick = { onChange(date.minusDays(1)) },
            )
            Text(
                text = formatted,
                style = MaterialTheme.typography.titleMedium,
                color = palette.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            DayStepButton(
                label = "›",
                description = "Next day",
                enabled = date < latest,
                onClick = { onChange(date.plusDays(1)) },
            )
        }
        if (date != latest) {
            DialogAction(label = "Today", onClick = { onChange(latest) })
        }
    }
}

@Composable
private fun DayStepButton(label: String, description: String, enabled: Boolean, onClick: () -> Unit) {
    val palette = LocalUnhookPalette.current
    Box(
        modifier = Modifier
            .size(48.dp)
            .semantics { contentDescription = description }
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            color = if (enabled) palette.text else palette.muted.copy(alpha = 0.4f),
        )
    }
}
