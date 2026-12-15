package com.karasu256.gamewiki.components.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.karasu256.gamewiki.R

@Composable
internal fun LevelContainer(
    levelSlot: SlotNumberController?,
    maxLevel: Int,
    isMaxLevel: Boolean,
    maxLevelTextColor: Color = Color(0xFF34FFF1),
) {
    val levelColor by animateColorAsState(
        targetValue = if (isMaxLevel) maxLevelTextColor else MaterialTheme.colorScheme.onSurface,
        label = "levelTextColor",
    )
    val levelStyle = MaterialTheme.typography.bodyLarge.copy(color = levelColor)
    BorderedContainer(modifier = Modifier.fillMaxHeight()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.level_label), style = levelStyle)
            Spacer(modifier = Modifier.weight(1f))
            if (levelSlot != null) {
                SlotNumberText(controller = levelSlot, style = levelStyle)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.max_level_label),
                style = MaterialTheme.typography.bodyMedium,
                color = maxLevelTextColor,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = maxLevel.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = maxLevelTextColor,
            )
        }
    }
}
