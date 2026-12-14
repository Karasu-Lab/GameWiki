package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val DetailTopBarEndPadding: Dp = 12.dp

@Composable
fun DetailTopBar(
    hiddenFraction: () -> Float,
    title: String,
    onBack: () -> Unit,
    favorite: Boolean,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    onTitleChange: ((String) -> Unit)? = null,
    showFavorite: Boolean = true,
    topPadding: Dp = 8.dp,
    endPadding: Dp = DetailTopBarEndPadding,
    spacing: Dp = 12.dp,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = topPadding, end = endPadding),
    ) {
        AnchoredBar(
            hiddenFraction = hiddenFraction,
            title = title,
            onBack = onBack,
            onTitleChange = onTitleChange,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(spacing))
        if (showFavorite) {
            FavoriteButton(
                favorite = favorite,
                onToggle = onToggleFavorite,
            )
        } else {
            Spacer(modifier = Modifier.width(FavoriteButtonSize))
        }
    }
}
