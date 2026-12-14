package com.karasu256.gamewiki.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.karasu256.gamewiki.components.ui.Header
import com.ramcosta.composedestinations.scope.DestinationScope
import com.ramcosta.composedestinations.wrapper.DestinationWrapper

object ScreenWrapper : DestinationWrapper {
    @Composable
    override fun <T> DestinationScope<T>.Wrap(screenContent: @Composable () -> Unit) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                topBar = { Header(title = stringResource(destination.titleRes)) },
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    screenContent()
                }
            }
        }
    }
}
