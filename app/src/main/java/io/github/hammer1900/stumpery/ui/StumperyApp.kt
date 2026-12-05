package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.hammer1900.stumpery.record.Mode
import io.github.hammer1900.stumpery.record.RecordLoad
import io.github.hammer1900.stumpery.record.RecordRepository
import io.github.hammer1900.stumpery.record.SlipRecord
import io.github.hammer1900.stumpery.ui.theme.LocalStumperyPalette
import io.github.hammer1900.stumpery.ui.theme.StumperyTheme
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The app shell: one repository, one loaded record, and the smallest set of dialogs the record
 * flow needs. Dates and wall-clock timestamps are read here, at the UI edge; the core never does.
 */
@Composable
fun StumperyApp(repository: RecordRepository, refreshSignal: Int) {
    val scope = rememberCoroutineScope()
    var today by remember { mutableStateOf(LocalDate.now()) }
    var load by remember { mutableStateOf<RecordLoad?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var overlay by remember { mutableStateOf<Overlay>(Overlay.None) }

    suspend fun reload() {
        today = LocalDate.now()
        load = withContext(Dispatchers.IO) { repository.load(today) }
    }

    // The UI boundary turns every failure into a banner; no exception escapes into composition.
    @Suppress("TooGenericExceptionCaught")
    fun write(block: suspend () -> Unit) {
        if (busy) return
        scope.launch {
            busy = true
            error = null
            try {
                block()
            } catch (e: Exception) {
                error = e.message ?: "The change was not saved."
            } finally {
                busy = false
            }
        }
    }

    fun begin(mode: Mode, names: List<String?>) = write {
        withContext(Dispatchers.IO) {
            repository.setup(
                mode = mode,
                names = names,
                date = today,
                today = today,
                ts = System.currentTimeMillis(),
            )
        }
        reload()
    }

    fun record(tankId: Int, date: LocalDate) {
        overlay = Overlay.None
        write {
            val event = withContext(Dispatchers.IO) {
                repository.slip(
                    tankId = tankId,
                    date = date,
                    today = today,
                    ts = System.currentTimeMillis(),
                )
            }
            reload()
            val slip = (load as? RecordLoad.Ready)?.state?.slips?.firstOrNull { it.id == event.id }
            overlay = when {
                slip == null -> Overlay.None
                slip.alreadyDark -> Overlay.AlreadyDark(slip)
                else -> Overlay.Fall(slip)
            }
        }
    }

    fun undo(slip: SlipRecord) {
        overlay = Overlay.None
        write {
            withContext(Dispatchers.IO) {
                repository.undo(
                    slipId = slip.id,
                    date = today,
                    today = today,
                    ts = System.currentTimeMillis(),
                )
            }
            reload()
        }
    }

    LaunchedEffect(refreshSignal) {
        error = null
        reload()
        overlay = Overlay.None
    }

    StumperyTheme {
        val palette = LocalStumperyPalette.current
        Column(Modifier.fillMaxSize().background(palette.background)) {
            error?.let { message -> ErrorBanner(message) }
            RecordScreen(
                load = load,
                busy = busy,
                onBegin = ::begin,
                onRecordSlip = { overlay = Overlay.Choose },
            )
        }
        OverlayHost(
            overlay = overlay,
            load = load,
            today = today,
            busy = busy,
            actions = OverlayActions(
                dismiss = { overlay = Overlay.None },
                record = ::record,
                undo = ::undo,
            ),
        )
    }
}

@Composable
private fun ColumnScope.RecordScreen(
    load: RecordLoad?,
    busy: Boolean,
    onBegin: (Mode, List<String?>) -> Unit,
    onRecordSlip: () -> Unit,
) {
    val modifier = Modifier.weight(1f)
    when (load) {
        null -> LoadingNotice(modifier)
        RecordLoad.Empty -> SetupScreen(busy = busy, onBegin = onBegin, modifier = modifier)
        is RecordLoad.Ready -> HomeScreen(
            state = load.state,
            onRecordSlip = onRecordSlip,
            modifier = modifier,
        )
        is RecordLoad.ReadOnly -> ReadOnlyNotice(load.schemaVersion, modifier)
        is RecordLoad.Corrupt -> CorruptNotice(load.lineNumber, load.message, modifier)
    }
}

@Composable
private fun OverlayHost(
    overlay: Overlay,
    load: RecordLoad?,
    today: LocalDate,
    busy: Boolean,
    actions: OverlayActions,
) {
    when (overlay) {
        Overlay.None -> Unit
        Overlay.Choose -> ChooseOverlay(
            load = load,
            today = today,
            busy = busy,
            onDismiss = actions.dismiss,
            onRecord = actions.record,
        )
        is Overlay.Fall -> FallDialog(
            slip = overlay.slip,
            onDismiss = actions.dismiss,
            onUndo = { actions.undo(overlay.slip) },
        )
        is Overlay.AlreadyDark -> AlreadyDarkDialog(overlay.slip, actions.dismiss)
    }
}

@Composable
private fun ChooseOverlay(
    load: RecordLoad?,
    today: LocalDate,
    busy: Boolean,
    onDismiss: () -> Unit,
    onRecord: (Int, LocalDate) -> Unit,
) {
    val state = (load as? RecordLoad.Ready)?.state ?: return
    RecordSlipDialog(
        state = state,
        today = today,
        busy = busy,
        onDismiss = onDismiss,
        onRecord = onRecord,
    )
}

@Composable
private fun ErrorBanner(message: String) {
    val palette = LocalStumperyPalette.current
    Surface(color = palette.rust, contentColor = palette.background) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}

private class OverlayActions(
    val dismiss: () -> Unit,
    val record: (Int, LocalDate) -> Unit,
    val undo: (SlipRecord) -> Unit,
)

private sealed interface Overlay {
    data object None : Overlay

    data object Choose : Overlay

    data class Fall(val slip: SlipRecord) : Overlay

    data class AlreadyDark(val slip: SlipRecord) : Overlay
}
