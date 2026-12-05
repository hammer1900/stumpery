@file:Suppress("TooManyFunctions")

package io.github.hammer1900.stumpery.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.hammer1900.stumpery.record.Ladder
import io.github.hammer1900.stumpery.record.Mode
import io.github.hammer1900.stumpery.record.Rank
import io.github.hammer1900.stumpery.record.ReplayResult
import io.github.hammer1900.stumpery.record.SlipRecord
import io.github.hammer1900.stumpery.record.TankState
import io.github.hammer1900.stumpery.ui.theme.LocalStumperyPalette
import io.github.hammer1900.stumpery.ui.theme.StumperyTheme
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
)

@Preview(name = "Home 360 light", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
internal fun Home360LightPreview() {
    val state = previewState(listOf(50, 35, 20))
    StumperyTheme(darkTheme = false) {
        HomeScreen(state, listOf(state), previewActions())
    }
}

@Preview(
    name = "Home 320 dark 200%",
    widthDp = 320,
    heightDp = 640,
    fontScale = 2f,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
)
@Composable
internal fun Home320DarkPreview() {
    val state = previewState(listOf(54, 47, 40))
    StumperyTheme(darkTheme = true) {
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
    StumperyTheme(darkTheme = false) {
        HomeScreen(state, listOf(state), previewActions())
    }
}

@Preview(name = "Home ten tanks", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
internal fun HomeTenTanksPreview() {
    val state = previewState(
        days = List(10) { 30 },
        names = listOf("Work", "Home", "Phone", "News", "Food", "Sleep", "People", "Money", "Walk", "Read"),
    )
    StumperyTheme(darkTheme = false) {
        HomeScreen(state, listOf(state), previewActions())
    }
}

@Preview(name = "Setup split", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
internal fun SetupSplitPreview() {
    StumperyTheme(darkTheme = false) {
        SetupScreen(hasVessels = true, busy = false, onBegin = { _, _, _ -> }, onCancel = {})
    }
}

@Preview(
    name = "Setup dark",
    widthDp = 320,
    heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
)
@Composable
internal fun SetupTogetherDarkPreview() {
    StumperyTheme(darkTheme = true) {
        SetupScreen(hasVessels = false, busy = false, onBegin = { _, _, _ -> }, onCancel = {})
    }
}

@Preview(name = "Record a slip", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
internal fun RecordSlipPreview() {
    val state = previewState(listOf(0, 30, 30))
    StumperyTheme(darkTheme = false) {
        RecordSlipDialog(state, previewToday, busy = false, onDismiss = {}, onRecord = { _, _ -> })
    }
}

@Preview(name = "Fall", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
internal fun FallPreview() {
    val state = previewState(listOf(0, 30, 30))
    StumperyTheme(darkTheme = false) {
        FallDialog(state, previewSlip(), onDismiss = {}, onUndo = {})
    }
}

@Preview(name = "Chronicle", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
internal fun ChroniclePreview() {
    val state = previewState(listOf(0, 30, 30), slips = listOf(previewSlip()))
    StumperyTheme(darkTheme = false) {
        ChronicleScreen(state, onBack = {})
    }
}

@Preview(name = "Crest: prisoner, knight, champion", widthDp = 320, heightDp = 200)
@Composable
internal fun CrestPreview() {
    StumperyTheme(darkTheme = false) {
        val palette = LocalStumperyPalette.current
        Row(Modifier.background(palette.background).padding(16.dp)) {
            Crest(light = 0.0, rank = Rank.PRISONER, modifier = Modifier.size(64.dp))
            Crest(light = 0.58, rank = Rank.KNIGHT, modifier = Modifier.size(64.dp))
            Crest(light = 1.0, rank = Rank.CHAMPION, modifier = Modifier.size(64.dp))
        }
    }
}
