package com.karasu256.gamewiki.components.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt

@Stable
class SlotNumberController(
    val before: Int,
    val after: Int,
    atAfter: Boolean = false,
) {
    var target by mutableIntStateOf(if (atAfter) after else before)
        private set

    var settled by mutableIntStateOf(target)
        private set

    fun settle(value: Int) {
        settled = value
    }

    fun toAfter() {
        target = after
    }

    fun toBefore() {
        target = before
    }
}

@Composable
fun SlotNumberText(
    controller: SlotNumberController,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    durationMillis: Int = 600,
) {
    val progress = remember(controller) { Animatable(controller.settled.toFloat()) }
    LaunchedEffect(controller) {
        snapshotFlow { controller.target }.collectLatest {
            progress.animateTo(it.toFloat(), tween(durationMillis))
            controller.settle(it)
        }
    }

    val density = LocalDensity.current
    val lineHeightPx = with(density) { style.lineHeight.toPx().roundToInt() }
    val lineHeight = with(density) { lineHeightPx.toDp() }
    val digitCount = maxOf(controller.before, controller.after).toString().length
    val value = progress.value

    if (!progress.isRunning) {
        Text(text = controller.settled.toString(), style = style, modifier = modifier)
        return
    }

    Row(modifier = modifier) {
        for (place in digitCount - 1 downTo 0) {
            if (place > 0 && value / 10f.pow(place) < 1f) continue
            val position = if (place == 0) {
                value.mod(10f)
            } else {
                val carry = (value / 10f.pow(place - 1)).mod(10f) - 9f
                floor(value / 10f.pow(place)).mod(10f) + maxOf(0f, carry)
            }

            Column(
                modifier = Modifier
                    .height(lineHeight)
                    .clipToBounds()
                    .wrapContentHeight(align = Alignment.Top, unbounded = true)
                    .offset { IntOffset(0, -(position * lineHeightPx).roundToInt()) },
            ) {
                repeat(11) { digit ->
                    Text(
                        text = (digit % 10).toString(),
                        style = style,
                        modifier = Modifier.height(lineHeight),
                    )
                }
            }
        }
    }
}

private fun Float.mod(divisor: Float): Float = this - floor(this / divisor) * divisor
