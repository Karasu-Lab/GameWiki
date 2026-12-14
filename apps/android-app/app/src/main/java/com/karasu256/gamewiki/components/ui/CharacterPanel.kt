package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.data.Character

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
) {
    val rise = iconLift + iconMargin

    Box(modifier = modifier.fillMaxWidth().height(bodyHeight + rise)) {
        Surface(
            color = color,
            shape = IconTabShape(
                tabWidth = iconSize + iconMargin * 2,
                rise = rise,
                tabCorner = tabCorner,
                fillet = fillet,
                bodyCorner = bodyCorner,
            ),
            modifier = Modifier.fillMaxWidth().height(bodyHeight + rise),
        ) {
            Box(modifier = Modifier.fillMaxSize().hitArea())
        }
        CharacterIcon(
            character = character,
            attribute = attribute,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = iconMargin, bottom = bodyHeight - iconSize)
                .offset(y = -iconLift)
                .size(iconSize),
        )
    }
}
