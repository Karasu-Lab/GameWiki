package com.karasu256.gamewiki.components.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.karasu256.gamewiki.R
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.data.Character
import com.karasu256.gamewiki.screens.CharacterStatusUiState
import com.karasu256.gamewiki.screens.StatSlot
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun CharacterPanel(
    character: Character,
    attribute: Attribute?,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    bodyHeight: Dp = 200.dp,
    iconSize: Dp = 72.dp,
    iconLift: Dp = 30.dp,
    iconMargin: Dp = 8.dp,
    tabCorner: Dp = 10.dp,
    fillet: Dp = 8.dp,
    bodyCorner: Dp = 24.dp,
    status: CharacterStatusUiState = CharacterStatusUiState(),
    rarityColor: Color? = null,
    levelSlot: SlotNumberController? = null,
    maxLevel: Int = 1,
    isMaxLevel: Boolean = false,
    onReload: () -> Unit = {},
    reloadButtonSize: Dp = 48.dp,
    reloadButtonMargin: Dp = 12.dp,
    maxLevelColor: Color = Color(0xFF89FF93),
    diffIntervalMillis: Long = 1500,
) {
    val rise = iconLift + iconMargin
    val tabWidth = iconSize + iconMargin * 2
    var showDiff by remember { mutableStateOf(false) }
    LaunchedEffect(isMaxLevel) {
        showDiff = false
        while (isMaxLevel) {
            delay(diffIntervalMillis)
            showDiff = !showDiff
        }
    }
    val reloadColor by animateColorAsState(
        targetValue = if (isMaxLevel) maxLevelColor else MaterialTheme.colorScheme.secondaryContainer,
        label = "reloadColor",
    )

    Box(modifier = modifier.fillMaxWidth().height(bodyHeight + rise)) {
        Surface(
            color = color,
            shape = IconTabShape(
                tabWidth = tabWidth,
                rise = rise,
                tabCorner = tabCorner,
                fillet = fillet,
                bodyCorner = bodyCorner,
            ),
            modifier = Modifier.fillMaxWidth().height(bodyHeight + rise),
        ) {
            Box(modifier = Modifier.fillMaxSize().hitArea())
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = tabWidth + 8.dp, end = 16.dp, top = rise + 12.dp),
        ) {
            BorderedContainer {
                StatItem(
                    icon = Icons.Filled.Favorite,
                    label = stringResource(R.string.hp),
                    stat = status.hp,
                    showDiff = showDiff,
                )
                StatItem(
                    icon = Icons.Filled.Bolt,
                    label = stringResource(R.string.attack),
                    stat = status.attack,
                    showDiff = showDiff,
                )
            }
            LevelContainer(levelSlot = levelSlot, maxLevel = maxLevel, isMaxLevel = isMaxLevel)
        }
        FilledIconButton(
            onClick = onReload,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = reloadColor,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(y = -(reloadButtonSize + reloadButtonMargin))
                .padding(end = reloadButtonMargin)
                .size(reloadButtonSize),
        ) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = stringResource(R.string.reload),
            )
        }
        CharacterIcon(
            character = character,
            attribute = attribute,
            backgroundColor = rarityColor,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = iconMargin, bottom = bodyHeight - iconSize)
                .offset(y = -iconLift)
                .size(iconSize),
        )
    }
}

@Composable
private fun StatItem(icon: ImageVector, label: String, stat: StatSlot?, showDiff: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(20.dp))
        if (stat != null) {
            Crossfade(
                targetState = showDiff,
                modifier = Modifier.weight(1f),
                animationSpec = tween(durationMillis = 600),
                label = "statDiff",
            ) { diff ->
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    if (diff) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(text = stat.diff.toString(), style = MaterialTheme.typography.bodyLarge)
                        }
                    } else {
                        SlotNumberText(controller = stat.slot, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelContainer(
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
    BorderedContainer {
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

private fun Modifier.widthFractionAtLeastContent(fraction: Float): Modifier =
    layout { measurable, constraints ->
        val limit = (constraints.maxWidth * fraction).roundToInt()
        val required = measurable.maxIntrinsicWidth(constraints.maxHeight)
        val width = maxOf(limit, required).coerceAtMost(constraints.maxWidth)
        val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = width))
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

@Composable
private fun BorderedContainer(
    widthFraction: Float = 0.4f,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder(),
        modifier = Modifier.widthFractionAtLeastContent(widthFraction),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            content = content,
        )
    }
}
