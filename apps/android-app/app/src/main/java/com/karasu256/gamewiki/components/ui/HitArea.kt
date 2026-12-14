package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

fun Modifier.hitArea(): Modifier = pointerInput(Unit) { detectTapGestures { } }
