package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.hammer1900.stumpery.record.Mode
import io.github.hammer1900.stumpery.ui.theme.LocalStumperyPalette

/** Setup runs once. Split is the default; together is a cliff and needs a confirmation. */
@Composable
fun SetupScreen(
    busy: Boolean,
    onBegin: (Mode, List<String?>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalStumperyPalette.current
    var mode by remember { mutableStateOf(Mode.SPLIT) }
    var confirmed by remember { mutableStateOf(false) }
    var names by remember(mode) { mutableStateOf(List(mode.tankCount) { "" }) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
            SetupHeader()
            Spacer(Modifier.height(24.dp))
            ModeChooser(
                mode = mode,
                confirmed = confirmed,
                onModeChange = { chosen ->
                    mode = chosen
                    confirmed = false
                },
                onConfirmChange = { confirmed = it },
            )

            Spacer(Modifier.height(24.dp))
            Text(
                text = "NAME THE TANKS (OPTIONAL)",
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted,
            )
            Spacer(Modifier.height(8.dp))
            TankNameFields(names = names, onNamesChange = { names = it })

            Spacer(Modifier.height(12.dp))
            SetupFooter(
                busy = busy,
                enabled = mode == Mode.SPLIT || confirmed,
                onBegin = { onBegin(mode, names.map { it.ifBlank { null } }) },
            )
        }
    }
}

@Composable
private fun SetupHeader() {
    val palette = LocalStumperyPalette.current
    Text(
        text = "STUMPERY",
        style = MaterialTheme.typography.labelSmall,
        color = palette.muted,
    )
    Spacer(Modifier.height(12.dp))
    Text(
        text = "Set up the vessel",
        style = MaterialTheme.typography.displayMedium,
        color = palette.text,
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "One vessel, one habit. The rank is the average of its tanks.",
        style = MaterialTheme.typography.bodyLarge,
        color = palette.muted,
    )
}

@Composable
private fun SetupFooter(busy: Boolean, enabled: Boolean, onBegin: () -> Unit) {
    val palette = LocalStumperyPalette.current
    Button(
        onClick = onBegin,
        enabled = !busy && enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
    ) {
        Text(
            text = "Begin",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(vertical = 4.dp),
        )
    }
    Spacer(Modifier.height(12.dp))
    Text(
        text = "Stored on this device only. No account, no network.",
        style = MaterialTheme.typography.bodyMedium,
        color = palette.muted,
    )
}

@Composable
private fun ModeChooser(
    mode: Mode,
    confirmed: Boolean,
    onModeChange: (Mode) -> Unit,
    onConfirmChange: (Boolean) -> Unit,
) {
    val palette = LocalStumperyPalette.current
    Column {
        ModeOption(
            title = "Split",
            detail = "Three tanks. A slip empties one; the other tanks keep their days.",
            selected = mode == Mode.SPLIT,
            onClick = { onModeChange(Mode.SPLIT) },
        )
        Spacer(Modifier.height(10.dp))
        ModeOption(
            title = "Together",
            detail = "One tank. A slip empties it and the title becomes prisoner.",
            selected = mode == Mode.TOGETHER,
            onClick = { onModeChange(Mode.TOGETHER) },
        )
        if (mode == Mode.TOGETHER) {
            Spacer(Modifier.height(10.dp))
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
    }
}

@Composable
private fun TankNameFields(names: List<String>, onNamesChange: (List<String>) -> Unit) {
    Column {
        names.forEachIndexed { index, name ->
            OutlinedTextField(
                value = name,
                onValueChange = { value ->
                    onNamesChange(names.toMutableList().apply { set(index, value) })
                },
                placeholder = { Text("Tank ${index + 1}") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            )
        }
    }
}

@Composable
private fun ModeOption(
    title: String,
    detail: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalStumperyPalette.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
        shape = RoundedCornerShape(8.dp),
        color = palette.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) palette.moss else palette.line,
        ),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.text,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
        }
    }
}
