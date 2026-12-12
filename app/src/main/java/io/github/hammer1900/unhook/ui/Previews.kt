@file:Suppress("TooManyFunctions")

package io.github.hammer1900.unhook.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.hammer1900.unhook.record.Ladder
import io.github.hammer1900.unhook.record.Mode
import io.github.hammer1900.unhook.record.Rank
import io.github.hammer1900.unhook.record.ReplayResult
import io.github.hammer1900.unhook.record.SlipRecord
import io.github.hammer1900.unhook.record.TankState
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette
import io.github.hammer1900.unhook.ui.theme.UnhookTheme
import java.time.LocalDate

private val previewToday: LocalDate = LocalDate.of(2026, 2, 13)

private fun previewState(
    days: List<Int>,
    habitName: String = "Mornings",
    names: List<String> = listOf("Mornings", "Evenings", "Nights"),
    slips: List<SlipRecord> = emptyList(),
): ReplayResult {
    val mean = days.average()
    val rank = Ladder.rankForMean(mean)
    return ReplayResult(
        vesselId = "preview",
        habitName = habitName,
        mode = if (days.size == 1) Mode.TOGETHER else Mode.SPLIT,
        setupDate = LocalDate.of(2026, 1, 1),
        today = previewToday,
        tanks = days.mapIndexed { index, value ->
            TankState(index, names.getOrElse(index) { "Tank ${index + 1}" }, value)
        },
        mean = mean,
        rank = rank,
        fill = Ladder.fill(mean, rank),
        slips = slips,
        lastEventSeq = 1,
    )
}

private fun previewSlip(): SlipRecord = SlipRecord(
    vesselId = "preview",
    id = "slip",
    date = LocalDate.of(2026, 2, 10),
    tankId = 0,
    tankName = "Mornings",
    daysLost = 30,
    meanBefore = 30.0,
    meanAfter = 20.0,
    rankBefore = Rank.KNIGHT,
    rankAfter = Rank.SQUIRE,
    alreadyDark = false,
    ts = System.currentTimeMillis(),
)

private fun previewActions() = HomeActions(
    selectVessel = {},
    newVessel = {},
    recordSlip = {},
    openChronicle = {},
    renameVessel = {},
    confirmDelete = { _, _ -> },
)

@Preview(name = "Home 360", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
internal fun Home360Preview() {
    val state = previewState(listOf(50, 35, 20))
    UnhookTheme {
        HomeScreen(state, listOf(state), previewActions())
    }
}

@Preview(
    name = "Home 320 200%",
    widthDp = 320,
    heightDp = 640,
    fontScale = 2f,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
)
@Composable
internal fun Home320Preview() {
    val state = previewState(listOf(54, 47, 40))
    UnhookTheme {
        HomeScreen(state, listOf(state), previewActions())
    }
}

@Preview(name = "Home two tanks", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
internal fun HomeTwoTanksPreview() {
    val state = previewState(
        days = listOf(30, 20),
        names = listOf("Mornings", "Evenings"),
    )
    UnhookTheme {
        HomeScreen(state, listOf(state), previewActions())
    }
}

@Preview(name = "Home ten tanks", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
internal fun HomeTenTanksPreview() {
    val state = previewState(
        days = List(10) { 30 },
        names = List(10) { "Component ${it + 1}" },
    )
    UnhookTheme {
        HomeScreen(state, listOf(state), previewActions())
    }
}

@Preview(name = "Home 300 days", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
internal fun HomeBackdatedPreview() {
    val state = previewState(listOf(300, 300, 300))
    UnhookTheme {
        HomeScreen(state, listOf(state), previewActions())
    }
}

@Preview(name = "Delete vessel", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
internal fun DeleteVesselPreview() {
    UnhookTheme {
        DeleteVesselDialog(label = "Mornings", isLast = false, onDismiss = {}, onConfirm = {})
    }
}

@Preview(name = "Delete everything", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
internal fun DeleteEverythingPreview() {
    UnhookTheme {
        DeleteVesselDialog(label = "Mornings", isLast = true, onDismiss = {}, onConfirm = {})
    }
}

@Preview(name = "Setup split", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
internal fun SetupSplitPreview() {
    UnhookTheme {
        SetupScreen(
            hasVessels = true,
            busy = false,
            today = previewToday,
            onBegin = { _, _, _, _ -> },
            onCancel = {},
        )
    }
}

@Preview(
    name = "Setup 320",
    widthDp = 320,
    heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
)
@Composable
internal fun Setup320Preview() {
    UnhookTheme {
        SetupScreen(
            hasVessels = false,
            busy = false,
            today = previewToday,
            onBegin = { _, _, _, _ -> },
            onCancel = {},
        )
    }
}

@Preview(name = "How it works", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
internal fun HowItWorksPreview() {
    UnhookTheme {
        HowItWorksDialog(onDismiss = {})
    }
}

@Preview(name = "Record a slip", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
internal fun RecordSlipPreview() {
    val state = previewState(listOf(0, 30, 30))
    UnhookTheme {
        RecordSlipDialog(state, previewToday, busy = false, onDismiss = {}, onRecord = { _, _ -> })
    }
}

@Preview(name = "Fall", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
internal fun FallPreview() {
    val state = previewState(listOf(0, 30, 30))
    UnhookTheme {
        FallDialog(state, previewSlip(), onDismiss = {}, onUndo = {})
    }
}

@Preview(name = "Chronicle", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
internal fun ChroniclePreview() {
    val state = previewState(listOf(0, 30, 30), slips = listOf(previewSlip()))
    UnhookTheme {
        ChronicleScreen(state, onBack = {})
    }
}

@Preview(name = "Crest: prisoner, knight, champion", widthDp = 320, heightDp = 200)
@Composable
internal fun CrestPreview() {
    UnhookTheme {
        val palette = LocalUnhookPalette.current
        Row(Modifier.background(palette.shelf).padding(16.dp)) {
            Crest(light = 0.0, rank = Rank.PRISONER, modifier = Modifier.size(64.dp))
            Crest(light = Ladder.fill(40.0, Rank.KNIGHT), rank = Rank.KNIGHT, modifier = Modifier.size(64.dp))
            Crest(light = 1.0, rank = Rank.CHAMPION, modifier = Modifier.size(64.dp))
        }
    }
}
