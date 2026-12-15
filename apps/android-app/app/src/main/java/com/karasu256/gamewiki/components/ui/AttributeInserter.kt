package com.karasu256.gamewiki.components.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
class AttributeInserter {
    var active by mutableStateOf<((String) -> Unit)?>(null)
    var barFocused by mutableStateOf(false)
    var lastTarget: ((String) -> Unit)? = null
    var lastTextBeforeCursor: (() -> String)? = null

    fun insert(token: String) {
        lastTarget?.invoke(token)
    }

    fun adjacentAttributeIds(): List<String> =
        RichTextFormat.adjacentAttributeIds(lastTextBeforeCursor?.invoke().orEmpty())

    fun endsWithAttribute(): Boolean =
        RichTextFormat.endsWithAttribute(lastTextBeforeCursor?.invoke().orEmpty())
}

val LocalAttributeInserter = compositionLocalOf { AttributeInserter() }
