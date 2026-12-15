package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.karasu256.gamewiki.R

@Composable
internal fun PanelActionButtons(
    editing: Boolean,
    reloadColor: Color,
    onReload: () -> Unit,
    onEdit: () -> Unit,
    onSettings: (() -> Unit)?,
    buttonSize: Dp,
    margin: Dp,
    modifier: Modifier = Modifier,
    endPadding: Dp = 12.dp,
) {
    val bottomGap = with(LocalDensity.current) { margin.roundToPx() }
    val secondary = IconButtonDefaults.filledIconButtonColors(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(margin, Alignment.Bottom),
        modifier = modifier
            .padding(end = endPadding + (FavoriteButtonSize - buttonSize) / 2)
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                layout(placeable.width, 0) {
                    placeable.place(0, -placeable.height - bottomGap)
                }
            },
    ) {
        if (editing && onSettings != null) {
            FilledIconButton(
                onClick = onSettings,
                colors = secondary,
                modifier = Modifier.size(buttonSize),
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.settings),
                )
            }
        }
        FilledIconButton(
            onClick = onEdit, colors = secondary, modifier = Modifier.size(buttonSize)
        ) {
            if (editing) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = stringResource(R.string.confirm),
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = stringResource(R.string.edit),
                )
            }
        }
        FilledIconButton(
            onClick = onReload,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = reloadColor,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
            modifier = Modifier.size(buttonSize),
        ) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = stringResource(R.string.reload),
            )
        }
    }
}
