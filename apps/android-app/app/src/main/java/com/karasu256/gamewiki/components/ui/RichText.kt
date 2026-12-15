package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em
import com.karasu256.gamewiki.R
import com.karasu256.gamewiki.repository.AttributeRepository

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
    val statLabels = StatType.entries.associateWith { stringResource(it.labelRes) }
    val subjects = LocalRichTextSubjects.current
    val gaugeLabel =
        subjects.gaugeName?.takeIf { it.isNotBlank() } ?: stringResource(R.string.special_gauge)
    val characterName = subjects.characterName.orEmpty()
    return remember(labels, colors, combineLabel, statLabels, gaugeLabel, characterName) {
        RichTextEnv(labels, colors, combineLabel, statLabels, gaugeLabel, characterName)
    }
}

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
                    display == null -> appendInlineContent(
                        source.substring(token.start, token.end), env.iconPlaceholder
                    )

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
