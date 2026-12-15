package com.karasu256.gamewiki.components.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.karasu256.gamewiki.screens.StatSlot

data class EditableValue(
    val value: Int,
    val resetKey: Any,
    val onChange: (Int) -> Unit,
)

@Composable
internal fun StatItem(
    icon: ImageVector,
    label: String,
    stat: StatSlot?,
    showDiff: Boolean,
    editable: EditableValue?,
    editing: Boolean,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(20.dp))
        if (editing) {
            if (editable != null) {
                NumberField(
                    value = editable.value,
                    resetKey = editable.resetKey,
                    onChange = editable.onChange,
                    modifier = Modifier.weight(1f),
                )
            }
        } else if (stat != null) {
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
                            Text(
                                text = stat.diff.toString(),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    } else {
                        SlotNumberText(
                            controller = stat.slot, style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberField(
    value: Int,
    resetKey: Any,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var text by remember(resetKey) { mutableStateOf(value.toString()) }
    val color = MaterialTheme.colorScheme.onSurface
    BasicTextField(
        value = text,
        onValueChange = { input ->
            val digits = input.filter(Char::isDigit).take(9)
            text = digits
            onChange(digits.toIntOrNull() ?: 0)
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = color, textAlign = TextAlign.End
        ),
        cursorBrush = SolidColor(color),
        modifier = modifier,
    )
}
