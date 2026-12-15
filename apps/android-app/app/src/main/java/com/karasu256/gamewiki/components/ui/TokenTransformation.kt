package com.karasu256.gamewiki.components.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em

internal class TokenVisualTransformation(private val env: RichTextEnv) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val tokens = RichTextFormat.tokens(text.text)
        val displays = tokens.displays(env)
        val transformed = buildAnnotatedString {
            var cursor = 0
            tokens.forEachIndexed { index, token ->
                append(text.subSequence(cursor, token.start))
                val display = displays[index]
                when {
                    display == null -> withStyle(SpanStyle(letterSpacing = 0.2.em)) {
                        append(env.iconPlaceholder)
                    }

                    display.color == null -> append(display.text)
                    else -> withStyle(SpanStyle(color = display.color)) { append(display.text) }
                }
                cursor = token.end
            }
            append(text.subSequence(cursor, text.length))
        }
        return TransformedText(
            transformed, TokenOffsetMapping(tokens, tokens.replacementLengths(env))
        )
    }
}

internal class TokenOffsetMapping(
    private val tokens: List<RichToken>,
    private val lengths: List<Int>,
) : OffsetMapping {
    fun originalIndexOfTransformedChar(index: Int): Int {
        var removed = 0
        for ((tokenIndex, token) in tokens.withIndex()) {
            val start = token.start - removed
            val length = lengths[tokenIndex]
            when {
                index < start -> return index + removed
                index < start + length -> return token.start
                else -> removed += token.end - token.start - length
            }
        }
        return index + removed
    }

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
                offset < start + length -> return if ((offset - start) * 2 < length) token.start else token.end

                else -> removed += token.end - token.start - length
            }
        }
        return offset + removed
    }
}
