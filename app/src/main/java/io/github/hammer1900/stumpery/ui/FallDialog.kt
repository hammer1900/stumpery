package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.delay

/** The fall: the loss as the title, the held days, the new rank, the vessel now, and the undo. */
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
        shape = RoundedCornerShape(24.dp),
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
                DialogAction(label = "Undo (${remaining}s)", onClick = onUndo, emphasised = true)
            } else {
                DialogAction(label = "Close", onClick = onDismiss)
            }
        },
        dismissButton = {
            if (open) {
                DialogAction(label = "Close", onClick = onDismiss)
            }
        },
    )
}

@Suppress("LongMethod")
@Composable
private fun FallContent(state: ReplayResult, slip: SlipRecord) {
    val palette = LocalStumperyPalette.current
    val date = slip.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

    Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState())) {
        Text(
            text = "${state.habitName} · ${slip.tankName}",
            style = MaterialTheme.typography.titleMedium,
            color = palette.text,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = buildAnnotatedString {
                append("Held ")
                withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                    append(slip.daysLost.toString())
                }
                append(if (slip.daysLost == 1) " day on $date." else " days on $date.")
            },
            style = MaterialTheme.typography.bodyLarge,
            color = palette.text,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Now ${slip.rankAfter.title} · ${formatDays(slip.meanAfter)} " +
                "${dayWord(slip.meanAfter)} average.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.muted,
        )
        Text(
            text = "Before ${formatDays(slip.meanBefore)} ${dayWord(slip.meanBefore)} · " +
                "${slip.rankBefore.title}.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.muted,
        )
        if (state.tanks.size == 1) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "The vessel is dark. It held all of it.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = palette.line)
        Spacer(Modifier.height(12.dp))
        Text(
            text = "The vessel now",
            style = MaterialTheme.typography.labelSmall,
            color = palette.muted,
        )
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.shelf)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Vessel(
                view = state.toVesselView(),
                modifier = Modifier.fillMaxWidth().height(110.dp),
                showLabels = false,
            )
        }
    }
}

private fun dayWord(value: Double): String = if (value == 1.0) "day" else "days"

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
    val date = slip.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Already dark",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.text,
            )
        },
        text = {
            Text(
                text = "${state.habitName} · ${slip.tankName} was already dark on $date. " +
                    "The slip is recorded; the rank held at ${slip.rankAfter.title}.",
                style = MaterialTheme.typography.bodyLarge,
                color = palette.text,
            )
        },
        confirmButton = {
            DialogAction(label = "Close", onClick = onDismiss)
        },
    )
}
