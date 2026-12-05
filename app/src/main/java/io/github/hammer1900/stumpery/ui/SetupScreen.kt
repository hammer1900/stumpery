package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.hammer1900.stumpery.record.Mode
import io.github.hammer1900.stumpery.ui.theme.LocalStumperyPalette

private const val MAX_NAME_LENGTH = 120
private const val MAX_TANK_NAME_LENGTH = 40

/**
 * Setup creates one vessel. Split is the default: a required habit name, 2–10 components, and a
 * factual line at four or more. Together is one habit/tank name and keeps the cliff confirmation.
 * A vessel keeps its mode and its habit name.
 */
@Suppress("LongMethod")
@Composable
fun SetupScreen(
    hasVessels: Boolean,
    busy: Boolean,
    onBegin: (Mode, String, List<String?>) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalStumperyPalette.current
    var mode by remember { mutableStateOf(Mode.SPLIT) }
    var habitName by remember { mutableStateOf("") }
    var tankCount by remember { mutableIntStateOf(Mode.SPLIT.defaultTanks) }
    var tankNames by remember { mutableStateOf(List(Mode.SPLIT.defaultTanks) { "" }) }
    var confirmed by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .imePadding(),
        containerColor = palette.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { SetupTopBar(hasVessels = hasVessels, onCancel = onCancel) },
        bottomBar = {
            SetupBar(
                busy = busy,
                enabled = habitName.trim().isNotEmpty() &&
                    (mode == Mode.SPLIT || confirmed),
                onBegin = {
                    onBegin(
                        mode,
                        habitName.trim(),
                        if (mode == Mode.TOGETHER) {
                            listOf<String?>(null)
                        } else {
                            tankNames.map { it.ifBlank { null } }
                        },
                    )
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            Text(
                text = "Set up the vessel",
                style = MaterialTheme.typography.displayMedium,
                color = palette.text,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Each vessel is one habit. You can add another for a different habit.",
                style = MaterialTheme.typography.bodyLarge,
                color = palette.muted,
            )

            Spacer(Modifier.height(22.dp))
            ModeRows(
                mode = mode,
                onModeChange = { chosen ->
                    mode = chosen
                    confirmed = false
                    tankCount = chosen.defaultTanks
                    tankNames = List(chosen.defaultTanks) { "" }
                },
            )

            if (mode == Mode.TOGETHER) {
                Spacer(Modifier.height(10.dp))
                TogetherConfirm(
                    confirmed = confirmed,
                    onConfirmChange = { confirmed = it },
                )
            }

            Spacer(Modifier.height(22.dp))
            OutlinedTextField(
                value = habitName,
                onValueChange = { if (it.length <= MAX_NAME_LENGTH) habitName = it },
                label = { Text("Habit name") },
                placeholder = { Text(if (mode == Mode.SPLIT) "The habit these tanks hold" else "The habit") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "The habit name stays with this vessel.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )

            if (mode == Mode.SPLIT) {
                Spacer(Modifier.height(18.dp))
                TankCountRow(
                    count = tankCount,
                    onCountChange = { next ->
                        tankCount = next
                        tankNames = if (next > tankNames.size) {
                            tankNames + List(next - tankNames.size) { "" }
                        } else {
                            tankNames.take(next)
                        }
                    },
                )
                if (tankCount >= 4) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Four or more tanks. Each one is a smaller part of the rank.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.rust,
                    )
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "COMPONENT NAMES (OPTIONAL)",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                )
                Spacer(Modifier.height(8.dp))
                tankNames.forEachIndexed { index, name ->
                    OutlinedTextField(
                        value = name,
                        onValueChange = { value ->
                            if (value.length <= MAX_TANK_NAME_LENGTH) {
                                tankNames = tankNames.toMutableList().apply { set(index, value) }
                            }
                        },
                        placeholder = { Text("Tank ${index + 1}") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = palette.line)
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Stored on this device only. No account, no network.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "A day with no slip is a held day.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
        }
    }
}

@Composable
private fun SetupTopBar(hasVessels: Boolean, onCancel: () -> Unit) {
    val palette = LocalStumperyPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.background)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (hasVessels) "New vessel" else "Set up",
            style = MaterialTheme.typography.titleLarge,
            color = palette.text,
            modifier = Modifier.weight(1f),
        )
        if (hasVessels) {
            TextButton(onClick = onCancel) {
                Text("Cancel")
            }
        }
    }
}

@Composable
private fun ModeRows(mode: Mode, onModeChange: (Mode) -> Unit) {
    val palette = LocalStumperyPalette.current
    Column {
        ModeRow(
            title = "Split",
            detail = "2–10 tanks. A slip empties one; the others keep their days.",
            selected = mode == Mode.SPLIT,
            onClick = { onModeChange(Mode.SPLIT) },
        )
        HorizontalDivider(color = palette.line)
        ModeRow(
            title = "Together",
            detail = "One tank. A slip empties it and the rank becomes prisoner.",
            selected = mode == Mode.TOGETHER,
            onClick = { onModeChange(Mode.TOGETHER) },
        )
    }
}

@Composable
private fun ModeRow(
    title: String,
    detail: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalStumperyPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleLarge, color = palette.text)
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = palette.muted)
        }
    }
}

@Composable
private fun TogetherConfirm(confirmed: Boolean, onConfirmChange: (Boolean) -> Unit) {
    val palette = LocalStumperyPalette.current
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.rust),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectable(
                    selected = confirmed,
                    onClick = { onConfirmChange(!confirmed) },
                    role = Role.Checkbox,
                )
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = confirmed, onCheckedChange = null)
            Spacer(Modifier.width(10.dp))
            Text(
                text = "I understand: together is a cliff. One slip leaves nothing.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.text,
            )
        }
    }
}

@Composable
private fun TankCountRow(count: Int, onCountChange: (Int) -> Unit) {
    val palette = LocalStumperyPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Tanks", style = MaterialTheme.typography.titleMedium, color = palette.text)
        Spacer(Modifier.weight(1f))
        TextButton(
            onClick = { onCountChange(count - 1) },
            enabled = count > Mode.SPLIT.minTanks,
        ) {
            Text("−")
        }
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge,
            color = palette.text,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(40.dp),
        )
        TextButton(
            onClick = { onCountChange(count + 1) },
            enabled = count < Mode.SPLIT.maxTanks,
        ) {
            Text("+")
        }
    }
}

@Composable
private fun SetupBar(busy: Boolean, enabled: Boolean, onBegin: () -> Unit) {
    val palette = LocalStumperyPalette.current
    Surface(color = palette.background, tonalElevation = 3.dp) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding()) {
            HorizontalDivider(color = palette.line)
            Button(
                onClick = onBegin,
                enabled = !busy && enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Begin", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
