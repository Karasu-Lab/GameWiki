package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.text.contextmenu.builder.item
import androidx.compose.foundation.text.contextmenu.modifier.appendTextContextMenuComponents
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

val LocalReactionResolver =
    compositionLocalOf<suspend (List<String>) -> List<String>> { { emptyList() } }

data class ReactionSwap(
    val token: RichToken,
    val options: List<DamageType>,
)

@Composable
internal fun rememberReactionSwap(field: TextFieldValue, tokens: List<RichToken>): ReactionSwap? {
    val resolve = LocalReactionResolver.current
    var swap by remember { mutableStateOf<ReactionSwap?>(null) }
    LaunchedEffect(field.text, field.selection, resolve) {
        swap = null
        if (field.selection.collapsed) return@LaunchedEffect
        val token = tokens.firstOrNull {
            it.damageType != null && field.selection.min < it.end && field.selection.max > it.start
        } ?: return@LaunchedEffect
        val attributeIds = RichTextFormat.adjacentAttributeIds(field.text.substring(0, token.start))
        if (attributeIds.size < 2) return@LaunchedEffect
        val options =
            resolve(attributeIds).mapNotNull { id -> DamageType.entries.firstOrNull { it.richTextId == id } }
                .filter { it != token.damageType }
        if (options.isNotEmpty()) swap = ReactionSwap(token, options)
    }
    return swap
}

internal fun swapReactionToken(
    field: TextFieldValue, token: RichToken, type: DamageType
): TextFieldValue {
    val replacement = "<${type.richTextId}-${token.value}>"
    return TextFieldValue(
        text = field.text.replaceRange(token.start, token.end, replacement),
        selection = TextRange(token.start, token.start + replacement.length),
    )
}

internal fun Modifier.reactionSwapMenu(
    swap: ReactionSwap?,
    labels: Map<DamageType, String>,
    onSwap: (RichToken, DamageType) -> Unit,
): Modifier = appendTextContextMenuComponents {
    swap?.options?.forEach { type ->
        item(key = type.richTextId, label = labels[type].orEmpty()) {
            onSwap(swap.token, type)
            close()
        }
    }
}
