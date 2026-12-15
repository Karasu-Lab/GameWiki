package com.karasu256.gamewiki.components.ui

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

internal fun insertToken(current: TextFieldValue, token: String): TextFieldValue {
    val tokens = RichTextFormat.tokens(current.text)
    val start =
        tokens.firstOrNull { current.selection.min > it.start && current.selection.min < it.end }
            ?.let { if (current.selection.collapsed) it.end else it.start } ?: current.selection.min
    val end =
        tokens.firstOrNull { current.selection.max > it.start && current.selection.max < it.end }?.end
            ?: current.selection.max
    val resolvedEnd = maxOf(start, end)
    return TextFieldValue(
        text = current.text.replaceRange(start, resolvedEnd, token),
        selection = TextRange(start + token.length),
    )
}

private fun Char.isDelimiter(): Boolean =
    isWhitespace() || when (Character.getType(this).toByte()) {
        Character.CONNECTOR_PUNCTUATION,
        Character.DASH_PUNCTUATION,
        Character.START_PUNCTUATION,
        Character.END_PUNCTUATION,
        Character.INITIAL_QUOTE_PUNCTUATION,
        Character.FINAL_QUOTE_PUNCTUATION,
        Character.OTHER_PUNCTUATION,
            -> true

        else -> false
    }

internal fun selectionRangeAt(text: String, tokens: List<RichToken>, index: Int): TextRange? {
    tokens.firstOrNull { index >= it.start && index < it.end }
        ?.let { return TextRange(it.start, it.end) }
    if (index !in text.indices) return null
    if (text[index].isDelimiter()) return TextRange(index, index + 1)

    var start = index
    while (start > 0 && !text[start - 1].isDelimiter() && tokens.none { it.end == start }) start--
    var end = index + 1
    while (end < text.length && !text[end].isDelimiter() && tokens.none { it.start == end }) end++
    return TextRange(start, end)
}

internal fun repairBrokenTokens(old: TextFieldValue, new: TextFieldValue): TextFieldValue {
    val oldText = old.text
    val newText = new.text
    if (newText.length >= oldText.length) return new

    var prefix = 0
    while (prefix < newText.length && oldText[prefix] == newText[prefix]) prefix++
    var suffix = 0
    while (suffix < newText.length - prefix && oldText[oldText.length - 1 - suffix] == newText[newText.length - 1 - suffix]) {
        suffix++
    }

    var deletedStart = prefix
    var deletedEnd = oldText.length - suffix
    val removedLength = oldText.length - newText.length
    val cursor = new.selection.min
    if (new.selection.collapsed && cursor + removedLength <= oldText.length && oldText.removeRange(
            cursor,
            cursor + removedLength
        ) == newText
    ) {
        deletedStart = cursor
        deletedEnd = cursor + removedLength
    }

    var start = deletedStart
    var end = deletedEnd
    RichTextFormat.tokens(oldText).filter { it.start < deletedEnd && it.end > deletedStart }
        .forEach {
            start = minOf(start, it.start)
            end = maxOf(end, it.end)
        }
    if (start == deletedStart && end == deletedEnd) return new

    return TextFieldValue(oldText.removeRange(start, end), TextRange(start))
}
