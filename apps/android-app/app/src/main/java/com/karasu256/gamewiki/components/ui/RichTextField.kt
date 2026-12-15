package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.IntOffset
import com.karasu256.gamewiki.R
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun RichTextField(
    value: String,
    onValueChange: (String) -> Unit,
    gameId: String,
    hint: String,
    style: TextStyle,
    lines: Int,
    modifier: Modifier = Modifier,
) {
    val inserter = LocalAttributeInserter.current
    var field by remember { mutableStateOf(TextFieldValue(value, TextRange(value.length))) }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val density = LocalDensity.current

    LaunchedEffect(value) {
        if (field.text != value) field = TextFieldValue(value, TextRange(value.length))
    }

    val commit = remember {
        { new: TextFieldValue ->
            val resolved = repairBrokenTokens(field, new)
            field = resolved
            currentOnValueChange(resolved.text)
        }
    }
    val insert = remember { { token: String -> commit(insertToken(field, token)) } }
    val textBeforeCursor = remember { { field.text.substring(0, field.selection.min) } }
    DisposableEffect(insert) {
        onDispose {
            if (inserter.active === insert) inserter.active = null
            if (inserter.lastTarget === insert) {
                inserter.lastTarget = null
                inserter.lastTextBeforeCursor = null
            }
        }
    }

    val env = rememberRichTextEnv(gameId)
    val tokens = remember(field.text) { RichTextFormat.tokens(field.text) }
    val lengths = remember(tokens, env) { tokens.replacementLengths(env) }
    val transformation = remember(env) { TokenVisualTransformation(env) }
    var pressAt by remember { mutableStateOf<Offset?>(null) }
    LaunchedEffect(pressAt) {
        val position = pressAt ?: return@LaunchedEffect
        pressAt = null
        delay(80.milliseconds)
        val result = layout ?: return@LaunchedEffect
        val length = result.layoutInput.text.length
        if (length == 0) return@LaunchedEffect
        val raw = result.getOffsetForPosition(position)
        val hit = result.getBoundingBox(raw.coerceIn(0, length - 1)).contains(position)
        val character = (if (hit) raw else raw - 1).coerceIn(0, length - 1)
        val original = TokenOffsetMapping(tokens, lengths).originalIndexOfTransformedChar(character)
        selectionRangeAt(field.text, tokens, original)?.let { field = field.copy(selection = it) }
    }
    val swap = rememberReactionSwap(field, tokens)
    val swapLabels = DamageType.entries.associateWith {
        stringResource(R.string.reaction_swap, env.damageLabels[it].orEmpty())
    }
    BasicTextField(
        value = field,
        onValueChange = commit,
        minLines = lines,
        maxLines = Int.MAX_VALUE,
        textStyle = style,
        cursorBrush = SolidColor(style.color),
        visualTransformation = transformation,
        onTextLayout = { layout = it },
        decorationBox = { innerTextField ->
            Box {
                if (field.text.isEmpty()) {
                    Text(
                        text = hint,
                        maxLines = lines,
                        style = style.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                    )
                }
                innerTextField()
                layout?.let { result ->
                    var removed = 0
                    tokens.forEachIndexed { tokenIndex, token ->
                        val index = token.start - removed
                        removed += token.end - token.start - lengths[tokenIndex]
                        val last = index + env.iconPlaceholder.length - 1
                        if (token.attributeId != null && last < result.layoutInput.text.length) {
                            val first = result.getBoundingBox(index)
                            val width = result.getBoundingBox(last).right - first.left
                            val iconSize = minOf(width, first.height)
                            AttributeIcon(
                                gameId = gameId,
                                attributeId = token.value,
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            first.left.roundToInt(),
                                            (first.top + (first.height - iconSize) / 2).roundToInt(),
                                        )
                                    }
                                    .size(with(density) { iconSize.toDp() }),
                            )
                        }
                    }
                }
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .onLongPressObserved { pressAt = it }
            .reactionSwapMenu(swap, swapLabels) { token, type ->
                val swapped = swapReactionToken(field, token, type)
                field = swapped
                currentOnValueChange(swapped.text)
            }
            .onPreviewKeyEvent { event ->
                val movingLeft = event.key == Key.DirectionLeft
                if (event.type != KeyEventType.KeyDown || !(movingLeft || event.key == Key.DirectionRight) || !field.selection.collapsed) {
                    return@onPreviewKeyEvent false
                }
                val position = field.selection.start
                val token = tokens.firstOrNull {
                    if (movingLeft) it.end == position else it.start == position
                } ?: return@onPreviewKeyEvent false
                field =
                    field.copy(selection = TextRange(if (movingLeft) token.start else token.end))
                true
            }
            .onFocusChanged { state ->
                if (state.isFocused) {
                    inserter.active = insert
                    inserter.lastTarget = insert
                    inserter.lastTextBeforeCursor = textBeforeCursor
                } else if (inserter.active === insert) {
                    inserter.active = null
                }
            },
    )
}
