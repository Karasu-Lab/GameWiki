package com.karasu256.gamewiki.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.karasu256.gamewiki.components.ui.DownloadButton
import com.karasu256.gamewiki.components.ui.DownloadDialogs
import com.karasu256.gamewiki.components.ui.Header
import com.karasu256.gamewiki.download.DownloadViewModel
import com.ramcosta.composedestinations.scope.DestinationScope
import com.ramcosta.composedestinations.wrapper.DestinationWrapper

object ScreenWrapper : DestinationWrapper {
    @Composable
    override fun <T> DestinationScope<T>.Wrap(screenContent: @Composable () -> Unit) {
        val downloadViewModel: DownloadViewModel = viewModel()
        val downloadState by downloadViewModel.uiState.collectAsStateWithLifecycle()

        Surface(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    Header(
                        title = stringResource(destination.titleRes),
                        actions = { DownloadButton(onClick = downloadViewModel::prepare) },
                    )
                },
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    screenContent()
                }
            }
        }
        DownloadDialogs(
            state = downloadState,
            onConfirm = downloadViewModel::confirm,
            onCancel = downloadViewModel::cancel,
        )
    }
}
