package io.github.hammer1900.unhook.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.hammer1900.unhook.record.Ladder
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette

/**
 * The model in one place, reached from Setup. It explains the vessel, the tanks, the slip, the
 * ladder, the 90-day glass and the local record without advice, a streak or the private case.
 */
@Suppress("LongMethod")
@Composable
fun HowItWorksDialog(onDismiss: () -> Unit) {
    val palette = LocalUnhookPalette.current
    val ladder = Ladder.rungs.joinToString { "${it.title} ${it.threshold}" }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "How it works",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.text,
            )
        },
        text = {
            Column(
                Modifier
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Question(
                    "One thing you stay away from, one vessel.",
                    "A vessel is one thing you stay away from. Split gives it 2–10 tanks, one " +
                        "for each app, drink or source. Together gives it one tank for the whole " +
                        "thing.",
                )
                Question(
                    "Why several tanks?",
                    "Some abstentions have parts that slip separately. Say the vessel is Social " +
                        "media detox, with three tanks: Instagram, TikTok, X. If TikTok slips, " +
                        "Instagram and X keep their days; the rank is the average of the three, " +
                        "so the slip still pulls the average down. Together would empty the whole " +
                        "thing on one slip.",
                )
                Question(
                    "What is a tank?",
                    "A tank holds the days since it started or since its last slip. A day with " +
                        "no slip is a held day: the app records slips, not good days.",
                )
                Question(
                    "What does a slip do?",
                    "A slip empties one tank. The rank is the average of the tank days, so the " +
                        "rank can fall; in split the other tanks keep their days; in together the " +
                        "only tank empties and the rank is prisoner. The Fall screen shows the " +
                        "before and after means and the lost days; the Chronicle keeps it.",
                )
                Question(
                    "What is the rank?",
                    "The highest rung at or below the average: $ladder.",
                )
                Question(
                    "The glass and the seal.",
                    "A tank glass is a 90-day scale; the day count continues above 90, the glass " +
                        "stops. The seal's seven arms are the rank; its interior light is where " +
                        "the average sits inside that rank.",
                )
                Question(
                    "Starting from where you are.",
                    "Set Started on to the date you began. Past slips can be recorded with " +
                        "their dates; nothing is inferred.",
                )
                Question(
                    "Chronicle.",
                    "The Chronicle is the per-vessel record of slips: date, tank, days lost, " +
                        "rank before and after, and the average days held. A rename changes " +
                        "the name here too. A late slip recomputes it; an undo removes the " +
                        "slip.",
                )
                Question(
                    "Local only.",
                    "The record stays on the device; there is no account and no network. A " +
                        "vessel can be deleted from the switcher; deleting the last one needs " +
                        "the habit name typed.",
                )
                Question(
                    "Is this medical advice?",
                    "No. This is a record. It does not treat, cure or prescribe.",
                )
            }
        },
        confirmButton = {
            DialogAction(label = "Close", onClick = onDismiss)
        },
    )
}

@Composable
private fun Question(question: String, answer: String) {
    val palette = LocalUnhookPalette.current
    Text(
        text = question,
        style = MaterialTheme.typography.titleMedium,
        color = palette.text,
    )
    Spacer(Modifier.height(4.dp))
    Text(
        text = answer,
        style = MaterialTheme.typography.bodyMedium,
        color = palette.muted,
    )
    Spacer(Modifier.height(16.dp))
}
