package io.github.hammer1900.unhook.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette

/**
 * The irreversible delete. The last vessel is the whole record, so it requires the habit name
 * typed exactly; the per-vessel case names the vessel and protects the other vessels.
 */
@Suppress("LongMethod")
@Composable
fun DeleteVesselDialog(
    label: String,
    isLast: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val palette = LocalUnhookPalette.current
    var typed by remember { mutableStateOf("") }
    val canDelete = !isLast || typed.trim() == label

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (isLast) "Delete everything?" else "Delete this vessel?",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.text,
            )
        },
        text = {
            Column(
                Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.text,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isLast) {
                        "This is your only vessel. Deleting it removes the whole record from this " +
                            "device. There is no backup or export yet. This cannot be undone."
                    } else {
                        "This removes $label and every tank, its rank and its chronicle from this " +
                            "device. Your other vessels are not affected. There is no backup or " +
                            "export yet. This cannot be undone."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted,
                )
                if (isLast) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Type the habit name to confirm.",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.muted,
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = typed,
                        onValueChange = { typed = it },
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "Habit name",
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.muted.copy(alpha = 0.65f),
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyLarge,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accent,
                            unfocusedBorderColor = palette.line,
                            cursorColor = palette.accent,
                            focusedTextColor = palette.text,
                            unfocusedTextColor = palette.text,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            DialogAction(
                label = if (isLast) "Delete everything" else "Delete",
                onClick = onConfirm,
                enabled = canDelete,
                destructive = true,
            )
        },
        dismissButton = {
            DialogAction(label = "Keep", onClick = onDismiss)
        },
    )
}
