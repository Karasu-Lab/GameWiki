package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SubjectBar(
    characterName: String,
    gaugeLabel: String,
    inserter: AttributeInserter,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .padding(horizontal = 12.dp),
    ) {
        TextButton(onClick = { inserter.insert(RichTextFormat.characterNameToken()) }) {
            Text(text = characterName, maxLines = 1)
        }
        TextButton(onClick = { inserter.insert(RichTextFormat.gaugeToken()) }) {
            Text(text = gaugeLabel, maxLines = 1)
        }
    }
}
