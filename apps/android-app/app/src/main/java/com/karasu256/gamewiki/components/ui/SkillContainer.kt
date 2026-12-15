package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity

data class EditableText(
    val value: String,
    val onChange: (String) -> Unit,
)

data class SkillEdit(
    val name: EditableText,
    val description: EditableText,
)

@Composable
internal fun SkillContainer(
    gameId: String,
    category: String?,
    name: String?,
    nameHint: String,
    description: String?,
    descriptionHint: String,
    editable: SkillEdit?,
    editing: Boolean,
    modifier: Modifier = Modifier,
    descriptionLines: Int = 2,
) {
    val nameStyle =
        MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.onSurface)
    val descriptionStyle =
        MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface)
    var held by remember { mutableStateOf(false) }
    var containerWidth by remember { mutableStateOf(0) }
    Box(
        modifier = modifier
            .onSizeChanged { containerWidth = it.width }
            .onHold(enabled = !editing) { held = it },
    ) {
        if (held && !editing && !description.isNullOrBlank()) {
            SkillPopup(
                gameId = gameId,
                category = category,
                name = name,
                description = description,
                nameStyle = nameStyle,
                descriptionStyle = descriptionStyle,
                width = with(LocalDensity.current) { containerWidth.toDp() },
            )
        }
        BorderedContainer(widthFraction = null, modifier = Modifier.fillMaxWidth()) {
            if (editing && editable != null) {
                SkillHeader(category = category, style = nameStyle) { headerModifier ->
                    RichTextField(
                        value = editable.name.value,
                        onValueChange = editable.name.onChange,
                        gameId = gameId,
                        hint = nameHint,
                        style = nameStyle,
                        lines = 1,
                        modifier = headerModifier,
                    )
                }
                RichTextField(
                    value = editable.description.value,
                    onValueChange = editable.description.onChange,
                    gameId = gameId,
                    hint = descriptionHint,
                    style = descriptionStyle,
                    lines = descriptionLines,
                )
            } else {
                SkillHeader(category = category, style = nameStyle) { headerModifier ->
                    RichText(
                        text = name,
                        gameId = gameId,
                        style = nameStyle,
                        maxLines = 1,
                        modifier = headerModifier,
                    )
                }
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
