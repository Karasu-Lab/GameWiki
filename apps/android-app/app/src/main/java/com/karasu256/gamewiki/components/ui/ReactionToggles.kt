package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.karasu256.gamewiki.R

@Composable
fun ReactionToggles(
    reactionIds: List<String>,
    enabled: List<String>,
    onToggleAll: (Boolean) -> Unit,
    onToggle: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) {
        ToggleRow(
            label = stringResource(R.string.special_reaction),
            checked = enabled.isNotEmpty(),
            onCheckedChange = onToggleAll,
            style = MaterialTheme.typography.titleMedium,
        )
        DamageType.entries.filter { it.richTextId in reactionIds }.forEach { type ->
            ToggleRow(
                label = stringResource(type.labelRes),
                checked = type.richTextId in enabled,
                onCheckedChange = { onToggle(type.richTextId, it) },
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(start = 16.dp),
            )
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    style: androidx.compose.ui.text.TextStyle,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(text = label, style = style)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
