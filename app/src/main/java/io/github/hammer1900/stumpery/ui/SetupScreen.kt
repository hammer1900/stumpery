@file:Suppress("TooManyFunctions")

package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.stumpery.record.Mode
import io.github.hammer1900.stumpery.ui.theme.LocalStumperyPalette
import io.github.hammer1900.stumpery.ui.theme.LoraFamily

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
                .padding(horizontal = 24.dp, vertical = 18.dp),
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

            Spacer(Modifier.height(24.dp))
            ModeGroup(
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
                TogetherConfirm(confirmed = confirmed, onConfirmChange = { confirmed = it })
            }

            Spacer(Modifier.height(26.dp))
            HabitNameField(
                name = habitName,
                onChange = { if (it.length <= MAX_NAME_LENGTH) habitName = it },
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "The habit name stays with this vessel.",
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted,
            )

            if (mode == Mode.SPLIT) {
                Spacer(Modifier.height(24.dp))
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
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.line),
                    ) {
                        Text(
                            text = "Four or more tanks. Each one is a smaller part of the rank.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.muted,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))
                Text(
                    text = "Components",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.text,
                )
                Text(
                    text = "Optional. The fallback is Tank 1, Tank 2…",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                )
                Spacer(Modifier.height(6.dp))
                tankNames.forEachIndexed { index, name ->
                    ComponentField(
                        value = name,
                        index = index,
                        onChange = { value ->
                            if (value.length <= MAX_TANK_NAME_LENGTH) {
                                tankNames = tankNames.toMutableList().apply { set(index, value) }
                            }
                        },
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            HorizontalDivider(color = palette.line)
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Stored on this device only. No account, no network.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
            Text(
                text = "A day with no slip is a held day.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SetupTopBar(hasVessels: Boolean, onCancel: () -> Unit) {
    val palette = LocalStumperyPalette.current
    Column(Modifier.background(palette.background)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
        ) {
            if (hasVessels) {
                TextButton(onClick = onCancel) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        HorizontalDivider(color = palette.line)
    }
}

@Composable
private fun ModeGroup(mode: Mode, onModeChange: (Mode) -> Unit) {
    val palette = LocalStumperyPalette.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.line),
    ) {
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
            .background(if (selected) palette.moss.copy(alpha = 0.07f) else Color.Transparent)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleLarge, color = palette.text)
            Spacer(Modifier.height(2.dp))
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = palette.muted)
        }
    }
}

@Composable
private fun TogetherConfirm(confirmed: Boolean, onConfirmChange: (Boolean) -> Unit) {
    val palette = LocalStumperyPalette.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.rust.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, palette.rust.copy(alpha = 0.35f)),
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
private fun HabitNameField(name: String, onChange: (String) -> Unit) {
    val palette = LocalStumperyPalette.current
    Text(
        text = "Habit name",
        style = MaterialTheme.typography.labelLarge,
        color = palette.muted,
    )
    TextField(
        value = name,
        onValueChange = onChange,
        placeholder = {
            Text(
                text = "The habit these tanks hold",
                style = MaterialTheme.typography.bodyLarge,
                color = palette.muted.copy(alpha = 0.65f),
            )
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.titleLarge.copy(
            fontFamily = LoraFamily,
            fontSize = 24.sp,
            lineHeight = 30.sp,
        ),
        colors = lineFieldColors(),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ComponentField(value: String, index: Int, onChange: (String) -> Unit) {
    val palette = LocalStumperyPalette.current
    TextField(
        value = value,
        onValueChange = onChange,
        placeholder = {
            Text(
                text = "Tank ${index + 1}",
                style = MaterialTheme.typography.bodyLarge,
                color = palette.muted.copy(alpha = 0.65f),
            )
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge,
        colors = lineFieldColors(),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun lineFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    disabledContainerColor = Color.Transparent,
    focusedIndicatorColor = LocalStumperyPalette.current.moss,
    unfocusedIndicatorColor = LocalStumperyPalette.current.line,
    disabledIndicatorColor = LocalStumperyPalette.current.line.copy(alpha = 0.5f),
    cursorColor = LocalStumperyPalette.current.moss,
    focusedTextColor = LocalStumperyPalette.current.text,
    unfocusedTextColor = LocalStumperyPalette.current.text,
    focusedPlaceholderColor = LocalStumperyPalette.current.muted,
    unfocusedPlaceholderColor = LocalStumperyPalette.current.muted,
)

@Composable
private fun TankCountRow(count: Int, onCountChange: (Int) -> Unit) {
    val palette = LocalStumperyPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "Tanks",
            style = MaterialTheme.typography.titleLarge,
            color = palette.text,
        )
        Spacer(Modifier.weight(1f))
        StepperButton(
            label = "−",
            enabled = count > Mode.SPLIT.minTanks,
            onClick = { onCountChange(count - 1) },
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.displayMedium.copy(fontSize = 28.sp),
            color = palette.text,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(48.dp),
        )
        StepperButton(
            label = "+",
            enabled = count < Mode.SPLIT.maxTanks,
            onClick = { onCountChange(count + 1) },
        )
    }
}

@Composable
private fun StepperButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    val palette = LocalStumperyPalette.current
    Box(
        modifier = Modifier
            .size(48.dp)
            .background(
                color = if (enabled) palette.surface else Color.Transparent,
                shape = CircleShape,
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            color = if (enabled) palette.text else palette.muted.copy(alpha = 0.4f),
        )
    }
}

@Composable
private fun SetupBar(busy: Boolean, enabled: Boolean, onBegin: () -> Unit) {
    val palette = LocalStumperyPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Transparent, palette.background)))
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        PrimaryPill(
            label = "Begin",
            onClick = onBegin,
            modifier = Modifier.fillMaxWidth(),
            enabled = !busy && enabled,
        )
    }
}
