package io.github.hammer1900.unhook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette

/**
 * The one primary action: a flat pill, no shadow, no gradient. On paper it is ink with paper
 * text; on the shelf it is daylight with shelf text. A disabled pill keeps its shape and drops
 * to the line colour.
 */
@Composable
fun PrimaryPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onShelf: Boolean = false,
) {
    val palette = LocalUnhookPalette.current
    val container = when {
        !enabled -> palette.line
        onShelf -> palette.onShelf
        else -> palette.text
    }
    val content = when {
        !enabled -> palette.muted
        onShelf -> palette.shelf
        else -> palette.background
    }
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .background(container, RoundedCornerShape(50))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
            ),
            color = content,
        )
    }
}

/** A dialog or bar action at the 48dp touch target. The emphasised one is the act to take. */
@Composable
fun DialogAction(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    emphasised: Boolean = false,
    destructive: Boolean = false,
) {
    val palette = LocalUnhookPalette.current
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (emphasised) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = when {
                !enabled -> palette.muted
                destructive -> palette.rust
                emphasised -> palette.accent
                else -> palette.muted
            },
        )
    }
}
