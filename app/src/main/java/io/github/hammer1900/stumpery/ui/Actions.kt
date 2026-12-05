package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.stumpery.ui.theme.LocalStumperyPalette

/**
 * The one primary action: a flat ink pill, no shadow, no gradient. A disabled pill becomes a
 * hairline ghost so the bottom bar never reads as a second surface.
 */
@Composable
fun PrimaryPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = LocalStumperyPalette.current
    val shape = RoundedCornerShape(50)
    val container = if (enabled) palette.text else Color.Transparent
    val content = if (enabled) palette.background else palette.muted
    val edge = if (enabled) Modifier else Modifier.border(1.dp, palette.line, shape)
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(edge)
            .background(container, shape)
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

/**
 * The quiet action: no fill, a hairline edge. On the shelf it turns to the shelf's own ink; on
 * paper it is the page's. It is used where a filled pill would shout, such as recording a slip.
 */
@Composable
fun QuietPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onShelf: Boolean = false,
) {
    val palette = LocalStumperyPalette.current
    val content = if (onShelf) palette.onShelf else palette.text
    val edge = if (onShelf) palette.onShelf.copy(alpha = 0.24f) else palette.line
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .border(1.dp, edge, RoundedCornerShape(50))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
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
) {
    val palette = LocalStumperyPalette.current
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
            color = if (emphasised) palette.moss else palette.muted,
        )
    }
}
