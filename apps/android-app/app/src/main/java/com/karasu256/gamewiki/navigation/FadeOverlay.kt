package com.karasu256.gamewiki.navigation

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Stable
class FadeOverlayState {
    internal val entering = Animatable(1f)
    internal val leaving = Animatable(0f)

    var closing by mutableStateOf(false)
        private set

    val alpha: Float get() = (1f - entering.value) * (1f - leaving.value)

    val hiddenFraction: Float get() = maxOf(entering.value, leaving.value)

    fun close() {
        closing = true
    }
}

@Composable
fun rememberFadeOverlay(onClose: () -> Unit): FadeOverlayState {
    val state = remember { FadeOverlayState() }
    val currentOnClose by rememberUpdatedState(onClose)
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { state.entering.animateTo(0f, tween(300)) }
    LaunchedEffect(state.closing) {
        if (state.closing) {
            state.leaving.animateTo(1f, tween(300))
            currentOnClose()
        }
    }
    PredictiveBackHandler(enabled = !state.closing) { progress ->
        try {
            progress.collect { state.leaving.snapTo(it.progress) }
            state.close()
        } catch (cancelled: CancellationException) {
            scope.launch { state.leaving.animateTo(0f, tween(150)) }
        }
    }
    return state
}

@Composable
fun rememberScreenViewModelStoreOwner(): ViewModelStoreOwner {
    val owner = remember {
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
    }
    DisposableEffect(owner) { onDispose { owner.viewModelStore.clear() } }
    return owner
}
