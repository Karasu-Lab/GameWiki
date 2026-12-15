package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imeAnimationSource
import androidx.compose.foundation.layout.imeAnimationTarget
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.karasu256.gamewiki.R
import com.karasu256.gamewiki.data.Attribute
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AttributeBar(
    gameId: String,
    attributes: List<Attribute>,
    inserter: AttributeInserter,
    damageTypes: List<String>,
    stats: List<String>,
    characterName: String,
    gaugeLabel: String,
    supportsReactions: Boolean,
    resolveReactions: suspend (List<String>) -> List<String>,
    modifier: Modifier = Modifier,
    maxInputLength: Int = 8,
) {
    var percent by remember { mutableStateOf("") }
    var extra by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val normalizedExtra = extra.takeIf { it.isNotEmpty() }?.let(::normalizedPercent)
    val damagePercent = percent.takeIf { it.isNotEmpty() }?.let(::normalizedPercent)
    val damageEnabled =
        (percent.isEmpty() || damagePercent != null) && (extra.isEmpty() || normalizedExtra != null)
    val insertDamage = { type: DamageType ->
        inserter.insert(RichTextFormat.damageToken(type, damagePercent, normalizedExtra))
    }
    val reactionCandidates = suspend {
        val attributeIds = inserter.adjacentAttributeIds()
        if (attributeIds.size >= 2) {
            resolveReactions(attributeIds).mapNotNull { id -> DamageType.entries.firstOrNull { it.richTextId == id } }
        } else {
            emptyList()
        }
    }
    val imeInsets = WindowInsets.ime
    val imeSourceInsets = WindowInsets.imeAnimationSource
    val imeTargetInsets = WindowInsets.imeAnimationTarget
    Box(
        modifier = modifier
            .clipToBounds()
            .layout { measurable, constraints ->
                val ime = imeInsets.getBottom(this)
                val reference = maxOf(
                    ime,
                    imeSourceInsets.getBottom(this),
                    imeTargetInsets.getBottom(this),
                )
                val shown = inserter.active != null || inserter.barFocused
                val fraction = if (shown && reference > 0) ime.toFloat() / reference else 0f
                val placeable = measurable.measure(constraints)
                val height = (placeable.height * fraction).roundToInt()
                layout(placeable.width, height) { placeable.place(0, height - placeable.height) }
            },
    ) {
        Surface(color = lerp(MaterialTheme.colorScheme.surfaceContainerHigh, Color.White, 0.1f)) {
            Column {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                ) {
                    items(attributes, key = { it.id }) { attribute ->
                        IconButton(
                            onClick = { inserter.insert(RichTextFormat.attributeToken(attribute.id)) },
                            modifier = Modifier.size(44.dp),
                        ) {
                            AttributeIcon(
                                gameId = gameId,
                                attributeId = attribute.id,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                    if (supportsReactions) {
                        item {
                            IconButton(
                                enabled = damageEnabled,
                                onClick = {
                                    scope.launch {
                                        val candidates = reactionCandidates()
                                        if (candidates.isNotEmpty()) {
                                            insertDamage(candidates.first())
                                        } else if (inserter.adjacentAttributeIds().size < 3 && inserter.endsWithAttribute()) {
                                            inserter.insert(RichTextFormat.combineToken())
                                        }
                                    }
                                },
                                modifier = Modifier.size(44.dp),
                            ) {
                                Icon(imageVector = Icons.Filled.Add, contentDescription = null)
                            }
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .padding(horizontal = 12.dp),
                ) {
                    val textColor = MaterialTheme.colorScheme.onSurface
                    BasicTextField(
                        value = percent,
                        onValueChange = { input ->
                            percent =
                                input.filter { it.isDigit() || it == '.' }.take(maxInputLength)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = textColor,
                            textAlign = TextAlign.End,
                        ),
                        cursorBrush = SolidColor(textColor),
                        modifier = Modifier
                            .width(72.dp)
                            .border(
                                1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .onFocusChanged { inserter.barFocused = it.isFocused },
                    )
                    Text(text = "%", style = MaterialTheme.typography.bodyLarge)
                    PercentType.entries.forEach { type ->
                        TextButton(
                            enabled = normalizedPercent(percent) != null,
                            onClick = {
                                normalizedPercent(percent)?.let {
                                    inserter.insert(RichTextFormat.percentToken(type, it))
                                }
                            },
                        ) {
                            Text(
                                text = stringResource(
                                    when (type) {
                                        PercentType.Buff -> R.string.buff
                                        PercentType.Debuff -> R.string.debuff
                                    },
                                ),
                                color = type.color,
                            )
                        }
                    }
                }
                LazyRow(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                ) {
                    item {
                        val textColor = MaterialTheme.colorScheme.onSurface
                        BasicTextField(
                            value = extra,
                            onValueChange = { input ->
                                extra = input.filter { it.isDigit() || it == '.' || it == '-' }
                                    .take(maxInputLength)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = textColor,
                                textAlign = TextAlign.End,
                            ),
                            cursorBrush = SolidColor(textColor),
                            decorationBox = { innerTextField ->
                                Box(contentAlignment = Alignment.CenterEnd) {
                                    if (extra.isEmpty()) {
                                        Text(
                                            text = stringResource(R.string.extra_value),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier
                                .width(88.dp)
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .onFocusChanged { inserter.barFocused = it.isFocused },
                        )
                    }
                    items(
                        damageTypes.mapNotNull { id ->
                            DamageType.entries.firstOrNull { it.richTextId == id }
                        },
                        key = { it.richTextId },
                    ) { type ->
                        TextButton(
                            enabled = damageEnabled,
                            onClick = { insertDamage(type) },
                        ) {
                            Text(
                                text = stringResource(type.labelRes) + stringResource(R.string.damage_suffix),
                            )
                        }
                    }
                }
                SubjectBar(
                    characterName = characterName, gaugeLabel = gaugeLabel, inserter = inserter
                )
                if (stats.isNotEmpty()) {
                    StatBar(stats = stats, inserter = inserter)
                }
            }
        }
    }
}

private fun normalizedPercent(input: String): String? =
    input.toBigDecimalOrNull()?.stripTrailingZeros()?.toPlainString()
