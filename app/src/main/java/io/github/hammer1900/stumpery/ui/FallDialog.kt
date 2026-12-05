package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import io.github.hammer1900.stumpery.record.ReplayResult
import io.github.hammer1900.stumpery.record.SlipRecord
import io.github.hammer1900.stumpery.record.UndoWindow
import io.github.hammer1900.stumpery.ui.theme.LocalStumperyPalette
import io.github.hammer1900.stumpery.vessel.formatDays
import io.github.hammer1900.stumpery.vessel.toVesselView
import kotlinx.coroutines.delay

/** The fall state of Record a slip. It states the loss, the vessel now, and owns the undo. */
@Composable
fun FallDialog(
    state: ReplayResult,
    slip: SlipRecord,
    onDismiss: () -> Unit,
    onUndo: () -> Unit,
) {
    val palette = LocalStumperyPalette.current
    var now by remember(slip.id) { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(slip.id) {
        while (UndoWindow.isOpen(slip.ts, System.currentTimeMillis())) {
            now = System.currentTimeMillis()
            delay(500L)
        }
        now = System.currentTimeMillis()
    }

    val open = UndoWindow.isOpen(slip.ts, now)
    val remaining = ((slip.ts + UndoWindow.DURATION_MILLIS - now).coerceAtLeast(0L) / 1000L).toInt()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Text(
                text = fallTitle(slip),
                style = MaterialTheme.typography.headlineMedium,
                color = palette.text,
            )
        },
        text = { FallContent(state = state, slip = slip) },
        confirmButton = {
            if (open) {
                TextButton(onClick = onUndo) {
                    Text("Undo (${remaining}s)")
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        },
        dismissButton = {
            if (open) {
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        },
    )
}

@Composable
private fun FallContent(state: ReplayResult, slip: SlipRecord) {
    val palette = LocalStumperyPalette.current
    Column(
        Modifier
            .heightIn(max = 460.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        FallBody(state = state, slip = slip)
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = palette.line)
        Spacer(Modifier.height(12.dp))
        Text(
            text = "The vessel now",
            style = MaterialTheme.typography.labelSmall,
            color = palette.muted,
        )
        Spacer(Modifier.height(6.dp))
        Vessel(
            view = state.toVesselView(),
            modifier = Modifier.fillMaxWidth().height(150.dp),
        )
    }
}

@Composable
private fun FallBody(state: ReplayResult, slip: SlipRecord) {
    val palette = LocalStumperyPalette.current
    Column {
        Text(
            text = "${state.habitName} · ${slip.tankName}",
            style = MaterialTheme.typography.titleMedium,
            color = palette.text,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = buildAnnotatedString {
                append("Lost ")
                withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                    append("${slip.daysLost} ${if (slip.daysLost == 1) "day" else "days"}")
                }
                append(" on ${slip.date}.")
            },
            style = MaterialTheme.typography.bodyLarge,
            color = palette.text,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Before: ${formatDays(slip.meanBefore)} days · ${slip.rankBefore.title}",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.muted,
        )
        Text(
            text = "After: ${formatDays(slip.meanAfter)} days · ${slip.rankAfter.title}",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.muted,
        )
        if (slip.rankBefore == slip.rankAfter) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "The rank did not change.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
        }
        if (state.tanks.size == 1) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "The vessel is dark. It held all of it.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
        }
    }
}

private fun fallTitle(slip: SlipRecord): String =
    if (slip.rankBefore == slip.rankAfter) {
        slip.rankAfter.title
    } else {
        "${slip.rankBefore.title} → ${slip.rankAfter.title}"
    }

/** The quiet confirmation for a slip on an already-dark tank. No fall screen. */
@Composable
fun AlreadyDarkDialog(state: ReplayResult, slip: SlipRecord, onDismiss: () -> Unit) {
    val palette = LocalStumperyPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Text(
                text = "Already dark",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.text,
            )
        },
        text = {
            Text(
                text = "${state.habitName} · ${slip.tankName} was already dark on ${slip.date}. " +
                    "The slip is recorded; the rank did not move.",
                style = MaterialTheme.typography.bodyLarge,
                color = palette.text,
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}
