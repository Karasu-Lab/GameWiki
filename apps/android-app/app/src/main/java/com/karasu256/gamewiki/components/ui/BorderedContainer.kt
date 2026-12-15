package com.karasu256.gamewiki.components.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
internal fun BorderedContainer(
    widthFraction: Float? = 0.4f,
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder(),
        modifier = if (widthFraction == null) {
            modifier
        } else {
            modifier.widthFractionAtLeastContent(widthFraction)
        },
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            content = content,
        )
    }
}

private fun Modifier.widthFractionAtLeastContent(fraction: Float): Modifier =
    layout { measurable, constraints ->
        val limit = if (constraints.hasBoundedWidth) {
            (constraints.maxWidth * fraction).roundToInt()
        } else {
            0
        }
        val required = measurable.maxIntrinsicWidth(constraints.maxHeight)
        val width = maxOf(limit, required).coerceAtMost(constraints.maxWidth)
        val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = width))
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }
