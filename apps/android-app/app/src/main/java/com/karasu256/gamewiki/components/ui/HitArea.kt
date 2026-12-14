package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

val LocalHitAreaTap = compositionLocalOf<() -> Unit> { {} }

@Composable
fun Modifier.hitArea(): Modifier {
    val onTap by rememberUpdatedState(LocalHitAreaTap.current)
    return pointerInput(Unit) { detectTapGestures { onTap() } }
}
