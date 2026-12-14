package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imeAnimationSource
import androidx.compose.foundation.layout.imeAnimationTarget
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.karasu256.gamewiki.R
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.repository.AttributeRepository
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class PercentType(val richTextId: String, val sign: String, val color: Color) {
    Buff("percent-buff", "+", Color(0xFF34C759)),
    Debuff("percent-debuff", "-", Color(0xFFFF453A)),
}

enum class DamageType(val richTextId: String, val labelRes: Int) {
    Area("damage-area", R.string.damage_area),
    Wide("damage-wide", R.string.damage_wide),
    Local("damage-local", R.string.damage_local),
    Homing("damage-homing", R.string.damage_homing),
    Lunar("damage-lunar", R.string.damage_lunar),
    StarElectro("damage-star-electro", R.string.damage_star_electro),
}

data class RichToken(
    val start: Int,
    val end: Int,
    val richTextId: String,
    val value: String,
) {
    val attributeId: String? get() = value.takeIf { richTextId == "attribute" }

    val isCombine: Boolean get() = richTextId == "combine" && value == "plus"

    val percentType: PercentType? get() = PercentType.entries.firstOrNull { it.richTextId == richTextId }

    val damageType: DamageType? get() = DamageType.entries.firstOrNull { it.richTextId == richTextId }

    val damagePercent: String? get() = value.substringBefore(',').ifEmpty { null }

    val damageExtra: String? get() = value.substringAfter(',', "").ifEmpty { null }
}

class RichTextEnv(
    val damageLabels: Map<DamageType, String>,
    val attributeColors: Map<String, Color>,
    val combineLabel: String,
    val iconPlaceholder: String = "  ",
)

data class TokenDisplay(val text: String, val color: Color?)

fun RichToken.display(env: RichTextEnv, previous: RichToken?): TokenDisplay? {
    if (isCombine) return TokenDisplay(env.combineLabel, null)
    percentType?.let { return TokenDisplay("${it.sign}$value%", it.color) }
    damageType?.let { type ->
        val extra = damageExtra?.let { if (it.startsWith("-")) it else "+$it" }.orEmpty()
        val color = previous
            ?.takeIf { it.end == start && it.attributeId != null }
            ?.let { env.attributeColors[it.value] }
        val percent = damagePercent?.let { "$it%" }.orEmpty()
        return TokenDisplay("${env.damageLabels[type].orEmpty()}$percent$extra", color)
    }
    return null
}

fun List<RichToken>.displays(env: RichTextEnv): List<TokenDisplay?> =
    mapIndexed { index, token -> token.display(env, getOrNull(index - 1)) }

fun List<RichToken>.replacementLengths(env: RichTextEnv): List<Int> =
    displays(env).map { it?.text?.length ?: env.iconPlaceholder.length }

@Composable
fun rememberRichTextEnv(gameId: String): RichTextEnv {
    val labels = DamageType.entries.associateWith { type ->
        stringResource(type.labelRes) + stringResource(R.string.damage_suffix)
    }
    val colors by produceState(emptyMap<String, Color>(), gameId) {
        value = runCatching {
            AttributeRepository.getAttributes(gameId).associate { attribute ->
                attribute.id to Color(android.graphics.Color.parseColor(attribute.color))
            }
        }.getOrDefault(emptyMap())
    }
    val combineLabel = stringResource(R.string.combine_plus)
    return remember(labels, colors, combineLabel) { RichTextEnv(labels, colors, combineLabel) }
}

object RichTextFormat {
    private val pattern = Regex("<:([a-z0-9-]+?)-:([a-z0-9.,-]*)>")
    private val attributeValue = Regex("[a-z0-9]+")
    private val damageValue = Regex("(\\d+(\\.\\d+)?)?(,-?\\d+(\\.\\d+)?)?")

    fun attributeToken(attributeId: String) = "<:attribute-:$attributeId>"

    fun combineToken() = "<:combine-:plus>"

    fun percentToken(type: PercentType, value: String) = "<:${type.richTextId}-:$value>"

    fun damageToken(type: DamageType, percent: String?, extra: String?) =
        "<:${type.richTextId}-:${percent.orEmpty()}${extra?.let { ",$it" }.orEmpty()}>"

    fun tokens(text: String): List<RichToken> =
        pattern.findAll(text)
            .map { RichToken(it.range.first, it.range.last + 1, it.groupValues[1], it.groupValues[2]) }
            .filter { token ->
                when {
                    token.attributeId != null -> attributeValue.matches(token.value)
                    token.richTextId == "combine" -> token.isCombine
                    token.percentType != null -> token.value.toDoubleOrNull() != null
                    token.damageType != null -> damageValue.matches(token.value)
                    else -> false
                }
            }
            .toList()
}

@Stable
class AttributeInserter {
    var active by mutableStateOf<((String) -> Unit)?>(null)
    var barFocused by mutableStateOf(false)
    var lastTarget: ((String) -> Unit)? = null
    var lastTextBeforeCursor: (() -> String)? = null

    fun insert(token: String) {
        lastTarget?.invoke(token)
    }

    fun adjacentAttributeIds(): List<String> {
        val before = lastTextBeforeCursor?.invoke().orEmpty()
        val ids = mutableListOf<String>()
        var end = before.length
        for (token in RichTextFormat.tokens(before).asReversed()) {
            if (ids.size == 2 || token.end != end) break
            if (token.attributeId != null) {
                ids += token.value
            } else if (!token.isCombine) {
                break
            }
            end = token.start
        }
        return ids
    }

    fun endsWithAttribute(): Boolean {
        val before = lastTextBeforeCursor?.invoke().orEmpty()
        return RichTextFormat.tokens(before).lastOrNull()
            ?.let { it.end == before.length && it.attributeId != null } == true
    }
}

val LocalAttributeInserter = compositionLocalOf { AttributeInserter() }

@Composable
fun RichText(
    text: String?,
    gameId: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    minLines: Int = 1,
    maxLines: Int = Int.MAX_VALUE,
) {
    val source = text.orEmpty()
    val env = rememberRichTextEnv(gameId)
    val tokens = remember(source) { RichTextFormat.tokens(source) }
    val annotated = remember(source, env) {
        val displays = tokens.displays(env)
        buildAnnotatedString {
            var cursor = 0
            tokens.forEachIndexed { index, token ->
                append(source.substring(cursor, token.start))
                val display = displays[index]
                when {
                    display == null ->
                        appendInlineContent(source.substring(token.start, token.end), env.iconPlaceholder)
                    display.color == null -> append(display.text)
                    else -> withStyle(SpanStyle(color = display.color)) { append(display.text) }
                }
                cursor = token.end
            }
            append(source.substring(cursor))
        }
    }
    val inlineContent = remember(source, gameId) {
        tokens.filter { it.attributeId != null }.associate { token ->
            source.substring(token.start, token.end) to InlineTextContent(
                Placeholder(1.2.em, 1.2.em, PlaceholderVerticalAlign.TextCenter),
            ) {
                AttributeIcon(gameId, token.value, Modifier.fillMaxSize())
            }
        }
    }
    Text(
        text = annotated,
        inlineContent = inlineContent,
        style = style,
        minLines = minLines,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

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
    val insert = remember {
        { token: String ->
            val current = field
            val selection = current.selection
            commit(
                TextFieldValue(
                    text = current.text.replaceRange(selection.min, selection.max, token),
                    selection = TextRange(selection.min + token.length),
                ),
            )
        }
    }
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
            .onPreviewKeyEvent { event ->
                val movingLeft = event.key == Key.DirectionLeft
                if (
                    event.type != KeyEventType.KeyDown ||
                    !(movingLeft || event.key == Key.DirectionRight) ||
                    !field.selection.collapsed
                ) {
                    return@onPreviewKeyEvent false
                }
                val position = field.selection.start
                val token = tokens.firstOrNull {
                    if (movingLeft) it.end == position else it.start == position
                } ?: return@onPreviewKeyEvent false
                field = field.copy(selection = TextRange(if (movingLeft) token.start else token.end))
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

private fun repairBrokenTokens(old: TextFieldValue, new: TextFieldValue): TextFieldValue {
    val oldText = old.text
    val newText = new.text
    if (newText.length >= oldText.length) return new

    var prefix = 0
    while (prefix < newText.length && oldText[prefix] == newText[prefix]) prefix++
    var suffix = 0
    while (
        suffix < newText.length - prefix &&
        oldText[oldText.length - 1 - suffix] == newText[newText.length - 1 - suffix]
    ) {
        suffix++
    }

    var start = prefix
    var end = oldText.length - suffix
    val deletedStart = start
    val deletedEnd = end
    RichTextFormat.tokens(oldText)
        .filter { it.start < deletedEnd && it.end > deletedStart }
        .forEach {
            start = minOf(start, it.start)
            end = maxOf(end, it.end)
        }
    if (start == deletedStart && end == deletedEnd) return new

    return TextFieldValue(oldText.removeRange(start, end), TextRange(start))
}

private class TokenVisualTransformation(private val env: RichTextEnv) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val tokens = RichTextFormat.tokens(text.text)
        val displays = tokens.displays(env)
        val transformed = buildAnnotatedString {
            var cursor = 0
            tokens.forEachIndexed { index, token ->
                append(text.subSequence(cursor, token.start))
                val display = displays[index]
                when {
                    display == null -> append(env.iconPlaceholder)
                    display.color == null -> append(display.text)
                    else -> withStyle(SpanStyle(color = display.color)) { append(display.text) }
                }
                cursor = token.end
            }
            append(text.subSequence(cursor, text.length))
        }
        return TransformedText(transformed, TokenOffsetMapping(tokens, tokens.replacementLengths(env)))
    }
}

private class TokenOffsetMapping(
    private val tokens: List<RichToken>,
    private val lengths: List<Int>,
) : OffsetMapping {
    override fun originalToTransformed(offset: Int): Int {
        var removed = 0
        for ((index, token) in tokens.withIndex()) {
            when {
                offset >= token.end -> removed += token.end - token.start - lengths[index]
                offset > token.start -> return token.start - removed + lengths[index]
                else -> return offset - removed
            }
        }
        return offset - removed
    }

    override fun transformedToOriginal(offset: Int): Int {
        var removed = 0
        for ((index, token) in tokens.withIndex()) {
            val start = token.start - removed
            val length = lengths[index]
            when {
                offset <= start -> return offset + removed
                offset < start + length ->
                    return if ((offset - start) * 2 < length) token.start else token.end
                else -> removed += token.end - token.start - length
            }
        }
        return offset + removed
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AttributeBar(
    gameId: String,
    attributes: List<Attribute>,
    inserter: AttributeInserter,
    damageTypes: List<String>,
    supportsReactions: Boolean,
    enabledReactions: Set<String>,
    resolveReactions: suspend (List<String>) -> List<String>,
    modifier: Modifier = Modifier,
    maxInputLength: Int = 8,
) {
    var percent by remember { mutableStateOf("") }
    var extra by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val normalizedExtra = extra.takeIf { it.isNotEmpty() }?.let(::normalizedPercent)
    val damagePercent = percent.takeIf { it.isNotEmpty() }?.let(::normalizedPercent)
    val damageEnabled = (percent.isEmpty() || damagePercent != null) &&
        (extra.isEmpty() || normalizedExtra != null)
    val insertDamage = { type: DamageType ->
        inserter.insert(RichTextFormat.damageToken(type, damagePercent, normalizedExtra))
    }
    val reactionCandidates = suspend {
        val attributeIds = inserter.adjacentAttributeIds()
        if (attributeIds.size == 2) {
            resolveReactions(attributeIds)
                .filter { it in enabledReactions }
                .mapNotNull { id -> DamageType.entries.firstOrNull { it.richTextId == id } }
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
                    modifier = Modifier.fillMaxWidth().height(44.dp),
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
                                        } else if (
                                            inserter.adjacentAttributeIds().size < 2 &&
                                            inserter.endsWithAttribute()
                                        ) {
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
                    modifier = Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 12.dp),
                ) {
                    val textColor = MaterialTheme.colorScheme.onSurface
                    BasicTextField(
                        value = percent,
                        onValueChange = { input ->
                            percent = input.filter { it.isDigit() || it == '.' }.take(maxInputLength)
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
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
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
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                ) {
                    item {
                        val textColor = MaterialTheme.colorScheme.onSurface
                        BasicTextField(
                            value = extra,
                            onValueChange = { input ->
                                extra = input
                                    .filter { it.isDigit() || it == '.' || it == '-' }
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
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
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
                                text = stringResource(type.labelRes) +
                                    stringResource(R.string.damage_suffix),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun normalizedPercent(input: String): String? =
    input.toBigDecimalOrNull()?.stripTrailingZeros()?.toPlainString()
