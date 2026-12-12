package io.github.hammer1900.unhook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.hammer1900.unhook.record.Mode
import io.github.hammer1900.unhook.record.RecordLoad
import io.github.hammer1900.unhook.record.RecordRepository
import io.github.hammer1900.unhook.record.ReplayResult
import io.github.hammer1900.unhook.record.SlipRecord
import io.github.hammer1900.unhook.record.UndoWindow
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette
import io.github.hammer1900.unhook.ui.theme.UnhookTheme
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val SCREEN_HOME = "home"
private const val SCREEN_SETUP = "setup"
private const val SCREEN_CHRONICLE = "chronicle"
private const val SCREEN_RENAME = "rename"

/**
 * The shell: one log, every vessel, one selected vessel, and the screens that are built. Dates
 * and wall-clock timestamps are read here, at the UI edge; the core never does.
 */
@Suppress("LongMethod", "CyclomaticComplexMethod", "TooGenericExceptionCaught")
@Composable
fun UnhookApp(repository: RecordRepository, refreshSignal: Int) {
    val scope = rememberCoroutineScope()
    var screen by rememberSaveable { mutableStateOf(SCREEN_HOME) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var today by remember { mutableStateOf(LocalDate.now()) }
    var load by remember { mutableStateOf<RecordLoad?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var overlay by remember { mutableStateOf<Overlay>(Overlay.None) }

    suspend fun reload() {
        today = LocalDate.now()
        load = withContext(Dispatchers.IO) { repository.load(today) }
    }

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

    fun begin(mode: Mode, name: String, tankNames: List<String?>, startDate: LocalDate) {
        write {
            val event = withContext(Dispatchers.IO) {
                repository.setup(
                    mode = mode,
                    habitName = name,
                    tankNames = tankNames,
                    date = startDate,
                    today = today,
                    ts = System.currentTimeMillis(),
                )
            }
            selectedId = event.vesselId
            screen = SCREEN_HOME
            reload()
        }
    }

    fun record(tankId: Int, date: LocalDate) {
        val vessel = selectedVessel(load, selectedId) ?: return
        if (busy) return
        scope.launch {
            busy = true
            error = null
            try {
                val event = withContext(Dispatchers.IO) {
                    repository.slip(
                        vesselId = vessel.vesselId,
                        tankId = tankId,
                        date = date,
                        today = today,
                        ts = System.currentTimeMillis(),
                    )
                }
                reload()
                val state = (load as? RecordLoad.Ready)?.vessels
                    ?.firstOrNull { it.vesselId == vessel.vesselId }
                val slip = state?.slips?.firstOrNull { it.id == event.id }
                overlay = when {
                    state == null || slip == null -> Overlay.None
                    slip.alreadyDark -> Overlay.AlreadyDark(state, slip)
                    else -> Overlay.Fall(state, slip)
                }
            } catch (e: Exception) {
                overlay = Overlay.None
                error = e.message ?: "The change was not saved."
            } finally {
                busy = false
            }
        }
    }

    fun undo(state: ReplayResult, slip: SlipRecord) {
        overlay = Overlay.None
        write {
            withContext(Dispatchers.IO) {
                repository.undo(
                    vesselId = state.vesselId,
                    slipId = slip.id,
                    date = today,
                    today = today,
                    ts = System.currentTimeMillis(),
                )
            }
            reload()
        }
    }

    fun renameSelected(vesselId: String, habitName: String, tankNames: Map<Int, String>) {
        write {
            withContext(Dispatchers.IO) {
                repository.renameVessel(
                    vesselId = vesselId,
                    habitName = habitName,
                    tankNames = tankNames,
                    date = today,
                    today = today,
                    ts = System.currentTimeMillis(),
                )
            }
            screen = SCREEN_HOME
            reload()
        }
    }

    fun deleteVessel(vesselId: String) {
        overlay = Overlay.None
        write {
            withContext(Dispatchers.IO) { repository.deleteVessel(vesselId) }
            selectedId = null
            screen = SCREEN_HOME
            reload()
        }
    }

    LaunchedEffect(refreshSignal) {
        error = null
        reload()
        val ready = load as? RecordLoad.Ready ?: return@LaunchedEffect
        val chosen = ready.vessels.firstOrNull { it.vesselId == selectedId }
            ?: ready.vessels.maxByOrNull { it.lastEventSeq }
        if (chosen != null && chosen.vesselId != selectedId) selectedId = chosen.vesselId

        if (overlay == Overlay.None) {
            val active = latestReopenableSlip(ready.vessels, System.currentTimeMillis())
            if (active != null) {
                selectedId = active.first.vesselId
                overlay = Overlay.Fall(active.first, active.second)
            }
        }
    }

    val vessels = (load as? RecordLoad.Ready)?.vessels.orEmpty()
    val selected = selectedVessel(load, selectedId)
    val hasVessels = vessels.isNotEmpty()
    val actions = HomeActions(
        selectVessel = { selectedId = it },
        newVessel = { screen = SCREEN_SETUP },
        recordSlip = { overlay = Overlay.Choose },
        openChronicle = { screen = SCREEN_CHRONICLE },
        renameVessel = { screen = SCREEN_RENAME },
        confirmDelete = { vesselId, label ->
            overlay = Overlay.ConfirmDelete(vesselId, label, vessels.size == 1)
        },
    )

    BackHandler(
        enabled = overlay != Overlay.None ||
            screen == SCREEN_CHRONICLE ||
            screen == SCREEN_RENAME ||
            (screen == SCREEN_SETUP && hasVessels),
    ) {
        if (overlay != Overlay.None) {
            overlay = Overlay.None
        } else {
            screen = SCREEN_HOME
        }
    }

    UnhookTheme {
        val palette = LocalUnhookPalette.current
        Box(Modifier.fillMaxSize().background(palette.background)) {
            when (val current = load) {
                null -> LoadingNotice(Modifier.fillMaxSize())
                RecordLoad.Empty -> SetupScreen(
                    hasVessels = false,
                    busy = busy,
                    today = today,
                    onBegin = ::begin,
                    onCancel = {},
                    modifier = Modifier.fillMaxSize(),
                )
                is RecordLoad.Ready -> when {
                    screen == SCREEN_SETUP -> SetupScreen(
                        hasVessels = current.vessels.isNotEmpty(),
                        busy = busy,
                        today = today,
                        onBegin = ::begin,
                        onCancel = { screen = SCREEN_HOME },
                        modifier = Modifier.fillMaxSize(),
                    )
                    screen == SCREEN_RENAME && selected != null -> RenameScreen(
                        state = selected,
                        busy = busy,
                        onSave = { habitName, tankNames ->
                            renameSelected(selected.vesselId, habitName, tankNames)
                        },
                        onCancel = { screen = SCREEN_HOME },
                        modifier = Modifier.fillMaxSize(),
                    )
                    screen == SCREEN_CHRONICLE && selected != null -> ChronicleScreen(
                        state = selected,
                        onBack = { screen = SCREEN_HOME },
                        modifier = Modifier.fillMaxSize(),
                    )
                    selected != null -> HomeScreen(
                        state = selected,
                        vessels = current.vessels,
                        actions = actions,
                        modifier = Modifier.fillMaxSize(),
                    )
                    else -> LoadingNotice(Modifier.fillMaxSize())
                }
                is RecordLoad.ReadOnly -> ReadOnlyNotice(
                    schemaVersion = current.schemaVersion,
                    modifier = Modifier.fillMaxSize(),
                )
                is RecordLoad.Corrupt -> CorruptNotice(
                    lineNumber = current.lineNumber,
                    message = current.message,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        when (val current = overlay) {
            Overlay.None -> Unit
            Overlay.Choose -> selected?.let { state ->
                RecordSlipDialog(
                    state = state,
                    today = today,
                    busy = busy,
                    onDismiss = { overlay = Overlay.None },
                    onRecord = ::record,
                )
            }
            is Overlay.Fall -> FallDialog(
                state = current.state,
                slip = current.slip,
                onDismiss = { overlay = Overlay.None },
                onUndo = { undo(current.state, current.slip) },
            )
            is Overlay.AlreadyDark -> AlreadyDarkDialog(
                state = current.state,
                slip = current.slip,
                onDismiss = { overlay = Overlay.None },
            )
            is Overlay.ConfirmDelete -> DeleteVesselDialog(
                label = current.label,
                isLast = current.isLast,
                onDismiss = { overlay = Overlay.None },
                onConfirm = { deleteVessel(current.vesselId) },
            )
        }

        error?.let { message ->
            ErrorDialog(message = message, onDismiss = { error = null })
        }
    }
}

private fun selectedVessel(load: RecordLoad?, selectedId: String?): ReplayResult? {
    val vessels = (load as? RecordLoad.Ready)?.vessels ?: return null
    return vessels.firstOrNull { it.vesselId == selectedId }
        ?: vessels.maxByOrNull { it.lastEventSeq }
}

/**
 * The fall that may reopen after process death. An already-dark slip is logged and must not
 * reopen a fall; only a real fall inside the undo window is restored.
 */
internal fun latestReopenableSlip(
    vessels: List<ReplayResult>,
    now: Long,
): Pair<ReplayResult, SlipRecord>? = vessels
    .flatMap { vessel -> vessel.slips.map { vessel to it } }
    .filter { !it.second.alreadyDark && UndoWindow.isOpen(it.second.ts, now) }
    .maxByOrNull { it.second.ts }

@Composable
private fun ErrorDialog(message: String, onDismiss: () -> Unit) {
    val palette = LocalUnhookPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Text(
                text = "Not saved",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.text,
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.text,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            )
        },
        confirmButton = {
            DialogAction(label = "Close", onClick = onDismiss)
        },
    )
}

private sealed interface Overlay {
    data object None : Overlay

    data object Choose : Overlay

    data class Fall(val state: ReplayResult, val slip: SlipRecord) : Overlay

    data class AlreadyDark(val state: ReplayResult, val slip: SlipRecord) : Overlay

    data class ConfirmDelete(
        val vesselId: String,
        val label: String,
        val isLast: Boolean,
    ) : Overlay
}
