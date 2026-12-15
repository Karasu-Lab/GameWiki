package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalViewConfiguration
import kotlinx.coroutines.withTimeoutOrNull

@Composable
internal fun Modifier.onLongPressObserved(onLongPress: (Offset) -> Unit): Modifier {
    val current by rememberUpdatedState(onLongPress)
    val timeout = LocalViewConfiguration.current.longPressTimeoutMillis
    return pointerInput(timeout) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            var released = false
            withTimeoutOrNull(timeout) {
                waitForUpOrCancellation(PointerEventPass.Initial)
                released = true
            }
            if (!released) current(down.position)
        }
    }
}
