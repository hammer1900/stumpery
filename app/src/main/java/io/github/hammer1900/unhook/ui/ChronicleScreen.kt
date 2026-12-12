package io.github.hammer1900.unhook.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import io.github.hammer1900.unhook.record.ReplayResult
import io.github.hammer1900.unhook.record.SlipRecord
import io.github.hammer1900.unhook.record.averageDaysHeldLabel
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** The record: every slip, date, tank, lost days and rank change, newest first. */
@Suppress("LongMethod")
@Composable
fun ChronicleScreen(
    state: ReplayResult,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalUnhookPalette.current
    val slips = state.slips.asReversed()
    val start = state.setupDate.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        containerColor = palette.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(
                Modifier
                    .background(palette.background)
                    .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Button, onClick = onBack),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = "Back",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.accent,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = state.habitName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.text,
                )
                Text(
                    text = "Chronicle",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                )
                Text(
                    text = "Started $start",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                )
            }
            HorizontalDivider(color = palette.line)
        },
    ) { padding ->
        if (slips.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
                Text(
                    text = "No slips recorded.",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.text,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Started $start.",
                    style = MaterialTheme.typography.bodyMedium,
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
                itemsIndexed(slips, key = { _, slip -> slip.id }) { index, slip ->
                    ChronicleEntry(slip = slip, isLast = index == slips.lastIndex)
                }
                item(key = "average") {
                    AverageDaysHeldRow(state.slips)
                }
            }
        }
    }
}

@Suppress("LongMethod")
@Composable
private fun ChronicleEntry(slip: SlipRecord, isLast: Boolean) {
    val palette = LocalUnhookPalette.current
    val date = slip.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
    val accent = if (slip.alreadyDark) palette.muted else palette.accent

    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Column(
            modifier = Modifier.width(18.dp).fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 5.dp)
                    .size(7.dp)
                    .background(accent, CircleShape),
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .weight(1f)
                        .background(palette.line),
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp, bottom = 18.dp),
        ) {
            Text(
                text = date,
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = slip.tankName,
                style = MaterialTheme.typography.titleLarge,
                color = palette.text,
            )
            Spacer(Modifier.height(4.dp))
            if (slip.alreadyDark) {
                Text(
                    text = "Rank held at ${slip.rankAfter.title}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted,
                )
            } else {
                Text(
                    text = buildAnnotatedString {
                        append("Lost ")
                        withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                            append(slip.daysLost.toString())
                        }
                        append(if (slip.daysLost == 1) " day" else " days")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted,
                )
                Spacer(Modifier.height(4.dp))
                RankPill(
                    text = if (slip.rankBefore == slip.rankAfter) {
                        "Rank held at ${slip.rankAfter.title}"
                    } else {
                        "${slip.rankBefore.title} → ${slip.rankAfter.title}"
                    },
                    color = accent,
                )
            }
        }
    }
}

/** The average run of a tank before it broke. Absent when there is nothing to average. */
@Composable
private fun AverageDaysHeldRow(slips: List<SlipRecord>) {
    val palette = LocalUnhookPalette.current
    val label = averageDaysHeldLabel(slips) ?: return
    Column(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 10.dp)) {
        HorizontalDivider(color = palette.line)
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Average days held: $label",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.muted,
        )
    }
}

@Composable
private fun RankPill(text: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = androidx.compose.ui.graphics.Color.Transparent,
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = color,
            maxLines = 1,
            softWrap = false,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
