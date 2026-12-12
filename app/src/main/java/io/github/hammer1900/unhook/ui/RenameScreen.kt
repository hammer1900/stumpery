package io.github.hammer1900.unhook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.unhook.record.Mode
import io.github.hammer1900.unhook.record.ReplayResult
import io.github.hammer1900.unhook.record.defaultTankName
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette
import io.github.hammer1900.unhook.ui.theme.LoraFamily

private data class RenameDraft(val habit: String, val tankNames: Map<Int, String>)

/**
 * Rename the habit and its tanks. One save; names that did not change append nothing. The record
 * keeps every date and day count, so this only relabels.
 */
@Composable
fun RenameScreen(
    state: ReplayResult,
    busy: Boolean,
    onSave: (habitName: String, tankNames: Map<Int, String>) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalUnhookPalette.current
    var draft by remember(state.vesselId) {
        mutableStateOf(RenameDraft(state.habitName, state.tanks.associate { it.id to it.name }))
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .imePadding(),
        containerColor = palette.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { RenameTopBar(onCancel = onCancel) },
        bottomBar = {
            SaveBar(
                busy = busy,
                enabled = draft.habit.trim().isNotEmpty(),
                onSave = { onSave(draft.habit, draft.tankNames) },
            )
        },
    ) { padding ->
        RenameForm(
            state = state,
            draft = draft,
            onDraft = { draft = it },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
        )
    }
}

@Composable
private fun RenameTopBar(onCancel: () -> Unit) {
    val palette = LocalUnhookPalette.current
    Column(
        Modifier
            .background(palette.background)
            .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 12.dp),
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clickable(role = Role.Button, onClick = onCancel),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = "Back",
                style = MaterialTheme.typography.labelLarge
                    .copy(fontWeight = FontWeight.SemiBold),
                color = palette.accent,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Rename",
            style = MaterialTheme.typography.headlineMedium,
            color = palette.text,
        )
        Text(
            text = "The record keeps every date and day count.",
            style = MaterialTheme.typography.labelSmall,
            color = palette.muted,
        )
    }
    HorizontalDivider(color = palette.line)
}

@Composable
private fun RenameForm(
    state: ReplayResult,
    draft: RenameDraft,
    onDraft: (RenameDraft) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalUnhookPalette.current
    Column(modifier) {
        Text(
            text = "Habit name",
            style = MaterialTheme.typography.labelLarge,
            color = palette.muted,
        )
        TextField(
            value = draft.habit,
            onValueChange = { onDraft(draft.copy(habit = it.take(MAX_NAME_LENGTH))) },
            singleLine = true,
            textStyle = MaterialTheme.typography.titleLarge.copy(
                fontFamily = LoraFamily,
                fontSize = 24.sp,
                lineHeight = 30.sp,
            ),
            colors = lineFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = palette.line)

        if (state.mode == Mode.SPLIT) {
            Spacer(Modifier.height(22.dp))
            Text(
                text = "Tanks",
                style = MaterialTheme.typography.titleLarge,
                color = palette.text,
            )
            Spacer(Modifier.height(10.dp))
            state.tanks.forEach { tank ->
                TankNameField(
                    tankId = tank.id,
                    value = draft.tankNames[tank.id].orEmpty(),
                    onChange = { onDraft(draft.copy(tankNames = draft.tankNames + (tank.id to it))) },
                )
            }
        } else {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Together has one tank; it takes the habit name.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
        }
    }
}

@Composable
private fun TankNameField(tankId: Int, value: String, onChange: (String) -> Unit) {
    val palette = LocalUnhookPalette.current
    Text(
        text = defaultTankName(tankId),
        style = MaterialTheme.typography.labelSmall,
        color = palette.muted,
    )
    TextField(
        value = value,
        onValueChange = { onChange(it.take(MAX_TANK_NAME_LENGTH)) },
        placeholder = {
            Text(
                text = defaultTankName(tankId),
                style = MaterialTheme.typography.bodyLarge,
                color = palette.muted.copy(alpha = 0.65f),
            )
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge,
        colors = lineFieldColors(),
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun SaveBar(busy: Boolean, enabled: Boolean, onSave: () -> Unit) {
    val palette = LocalUnhookPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.background)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        PrimaryPill(
            label = "Save",
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled && !busy,
        )
    }
}
