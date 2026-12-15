package com.karasu256.gamewiki.components.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider

@Composable
internal fun SkillPopup(
    gameId: String,
    category: String?,
    name: String?,
    description: String,
    nameStyle: TextStyle,
    descriptionStyle: TextStyle,
    width: Dp,
    gap: Dp = 8.dp,
) {
    val gapPx = with(LocalDensity.current) { gap.roundToPx() }
    val positionProvider = remember(gapPx) { AboveAnchorPositionProvider(gapPx) }
    val visible = remember { MutableTransitionState(false).apply { targetState = true } }
    Popup(popupPositionProvider = positionProvider) {
        AnimatedVisibility(
            visibleState = visible,
            enter = fadeIn() + scaleIn(
                initialScale = 0.85f, transformOrigin = TransformOrigin(0.5f, 1f)
            ),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                shape = RoundedCornerShape(12.dp),
                border = CardDefaults.outlinedCardBorder(),
                shadowElevation = 8.dp,
                modifier = Modifier.width(width),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    SkillHeader(category = category, style = nameStyle) { headerModifier ->
                        RichText(
                            text = name,
                            gameId = gameId,
                            style = nameStyle,
                            modifier = headerModifier
                        )
                    }
                    RichText(text = description, gameId = gameId, style = descriptionStyle)
                }
            }
        }
    }
}

private class AboveAnchorPositionProvider(private val gap: Int) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val x = (anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2).coerceIn(
                0,
                maxOf(0, windowSize.width - popupContentSize.width)
            )
        val y = (anchorBounds.top - popupContentSize.height - gap).coerceAtLeast(0)
        return IntOffset(x, y)
    }
}
