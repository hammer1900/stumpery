package io.github.hammer1900.stumpery.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.hammer1900.stumpery.ui.theme.LocalStumperyPalette

@Composable
fun LoadingNotice(modifier: Modifier = Modifier) {
    val palette = LocalStumperyPalette.current
    Box(modifier.fillMaxSize().background(palette.background))
}

@Composable
fun ReadOnlyNotice(schemaVersion: Int, modifier: Modifier = Modifier) {
    val palette = LocalStumperyPalette.current
    NoticePage(
        eyebrow = "READ ONLY",
        title = "This record was written by a newer version of Stumpery.",
        body = "Recording is disabled so the vessel is never shown in part. " +
            "The record is unchanged. Update the app to record again. " +
            "This file is schema v$schemaVersion.",
        modifier = modifier,
    )
}

@Composable
fun CorruptNotice(lineNumber: Int, message: String, modifier: Modifier = Modifier) {
    NoticePage(
        eyebrow = "UNREADABLE",
        title = "The record could not be read.",
        body = if (lineNumber > 0) {
            "Line $lineNumber: $message"
        } else {
            message
        },
        modifier = modifier,
    )
}

@Composable
private fun NoticePage(
    eyebrow: String,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalStumperyPalette.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
    ) {
        Text(
            text = eyebrow,
            style = MaterialTheme.typography.labelSmall,
            color = palette.rust,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = palette.text,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = palette.muted,
        )
    }
}
