package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import com.karasu256.gamewiki.R

data class SpecialGaugeEdit(
    val name: EditableText,
    val description: EditableText,
)

@Composable
internal fun SpecialGaugeContainer(
    gameId: String,
    name: String?,
    description: String?,
    editable: SpecialGaugeEdit?,
    modifier: Modifier = Modifier,
    descriptionLines: Int = 2,
) {
    val label = name?.takeIf { it.isNotBlank() } ?: stringResource(R.string.special_gauge)
    val nameStyle =
        MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.onSurface)
    val descriptionStyle =
        MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface)
    var held by remember { mutableStateOf(false) }
    var containerWidth by remember { mutableStateOf(0) }
    val editing = editable != null
    if (!editing && name.isNullOrBlank() && description.isNullOrBlank()) return
    Box(
        modifier = modifier
            .onSizeChanged { containerWidth = it.width }
            .onHold(enabled = !editing) { held = it },
    ) {
        if (held && !editing && !description.isNullOrBlank()) {
            SkillPopup(
                gameId = gameId,
                category = null,
                name = label,
                description = description,
                nameStyle = nameStyle,
                descriptionStyle = descriptionStyle,
                width = with(LocalDensity.current) { containerWidth.toDp() },
            )
        }
        BorderedContainer(widthFraction = null, modifier = Modifier.fillMaxWidth()) {
            if (editable != null) {
                PlainTextField(
                    value = editable.name.value,
                    onValueChange = editable.name.onChange,
                    hint = stringResource(R.string.special_gauge_name_hint),
                    style = nameStyle,
                    modifier = Modifier.fillMaxWidth(),
                )
                RichTextField(
                    value = editable.description.value,
                    onValueChange = editable.description.onChange,
                    gameId = gameId,
                    hint = stringResource(R.string.special_gauge_hint),
                    style = descriptionStyle,
                    lines = descriptionLines,
                )
            } else {
                Text(text = label, style = nameStyle, maxLines = 1)
                RichText(
                    text = description,
                    gameId = gameId,
                    style = descriptionStyle,
                    minLines = descriptionLines,
                    maxLines = descriptionLines,
                )
            }
        }
    }
}
