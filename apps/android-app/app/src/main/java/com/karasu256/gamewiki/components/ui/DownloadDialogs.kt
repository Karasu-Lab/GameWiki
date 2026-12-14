package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.karasu256.gamewiki.R
import com.karasu256.gamewiki.download.DownloadUiState

@Composable
fun DownloadButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = Icons.Outlined.Download,
            contentDescription = stringResource(R.string.download),
        )
    }
}

@Composable
fun DownloadDialogs(
    state: DownloadUiState,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    progressSpacing: Dp = 12.dp,
) {
    when (state) {
        is DownloadUiState.Confirming -> AlertDialog(
            onDismissRequest = onCancel,
            title = { Text(stringResource(R.string.download_confirm_title)) },
            text = {
                Text(
                    if (state.urls.isEmpty()) {
                        stringResource(R.string.download_nothing)
                    } else {
                        stringResource(R.string.download_confirm_message, state.urls.size)
                    },
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirm, enabled = state.urls.isNotEmpty()) {
                    Text(stringResource(R.string.download))
                }
            },
            dismissButton = {
                TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) }
            },
            modifier = modifier,
        )

        is DownloadUiState.Downloading -> AlertDialog(
            onDismissRequest = {},
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(progressSpacing)) {
                    Text(stringResource(R.string.downloading))
                    Text(stringResource(R.string.download_percent, state.percent))
                    LinearProgressIndicator(
                        progress = { state.percent / 100f },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) }
            },
            modifier = modifier,
        )

        DownloadUiState.Idle, DownloadUiState.Preparing -> Unit
    }
}
