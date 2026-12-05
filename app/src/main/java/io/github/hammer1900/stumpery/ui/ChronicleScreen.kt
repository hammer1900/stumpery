package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import io.github.hammer1900.stumpery.record.ReplayResult
import io.github.hammer1900.stumpery.record.SlipRecord
import io.github.hammer1900.stumpery.ui.theme.LocalStumperyPalette
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** The record: every slip, date, tank, lost days and rank change, newest first. */
@Composable
fun ChronicleScreen(
    state: ReplayResult,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalStumperyPalette.current
    val slips = state.slips.asReversed()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        containerColor = palette.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.background)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onBack) {
                    Text("Back")
                }
                Column(Modifier.padding(start = 8.dp)) {
                    Text(
                        text = state.habitName,
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.text,
                    )
                    Text(
                        text = "Chronicle",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.muted,
                    )
                }
            }
        },
    ) { padding ->
        if (slips.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
                Text(
                    text = "No slips recorded.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.muted,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 24.dp,
                    vertical = 8.dp,
                ),
            ) {
                items(slips, key = { it.id }) { slip ->
                    ChronicleEntry(slip)
                }
            }
        }
    }
}

@Composable
private fun ChronicleEntry(slip: SlipRecord) {
    val palette = LocalStumperyPalette.current
    val date = slip.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Text(
            text = date,
            style = MaterialTheme.typography.labelSmall,
            color = palette.muted,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = slip.tankName,
            style = MaterialTheme.typography.titleMedium,
            color = palette.text,
        )
        Spacer(Modifier.height(2.dp))
        if (slip.alreadyDark) {
            Text(
                text = "Already dark. Rank held at ${slip.rankAfter.title}.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
        } else {
            Text(
                text = buildAnnotatedString {
                    append("Lost ")
                    withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                        append("${slip.daysLost} ${if (slip.daysLost == 1) "day" else "days"}")
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
            Text(
                text = "${slip.rankBefore.title} → ${slip.rankAfter.title}",
                style = MaterialTheme.typography.bodyLarge,
                color = palette.text,
            )
        }
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = palette.line)
    }
}
