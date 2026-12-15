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

enum class ReactionAbility(val id: String, val labelRes: Int) {
    Lunar("damage-lunar", R.string.damage_lunar), StarElectro(
        "damage-star-electro",
        R.string.damage_star_electro
    ),
}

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
        ReactionAbility.entries.filter { it.id in reactionIds }.forEach { ability ->
            ToggleRow(
                label = stringResource(ability.labelRes),
                checked = ability.id in enabled,
                onCheckedChange = { onToggle(ability.id, it) },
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
