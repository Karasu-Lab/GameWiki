package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

@Composable
internal fun SkillHeader(
    category: String?,
    style: TextStyle,
    content: @Composable (Modifier) -> Unit,
) {
    if (category == null) {
        content(Modifier.fillMaxWidth())
        return
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = category, style = style, maxLines = 1)
        Icon(
            imageVector = Icons.Filled.Circle,
            contentDescription = null,
            modifier = Modifier
                .padding(horizontal = 6.dp)
                .size(6.dp),
        )
        content(Modifier.weight(1f))
    }
}
