package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.asPainter
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.repository.AttributeIconRepository
import com.karasu256.gamewiki.repository.AttributeRepository
import coil3.Image as CoilImage

@Composable
fun AttributeIcon(attribute: Attribute, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val icon by produceState<CoilImage?>(null, attribute) {
        value = runCatching { AttributeIconRepository.getIcon(context, attribute) }.getOrNull()
    }
    icon?.let { loaded ->
        Image(
            painter = remember(loaded) { loaded.asPainter(context) },
            contentDescription = null,
            modifier = modifier
                .background(Color.White, CircleShape)
                .clip(CircleShape)
                .padding(2.dp),
        )
    }
}

@Composable
fun AttributeIcon(gameId: String, attributeId: String, modifier: Modifier = Modifier) {
    val attribute by produceState<Attribute?>(null, gameId, attributeId) {
        value = runCatching {
            AttributeRepository.getAttributes(gameId).firstOrNull { it.id == attributeId }
        }.getOrNull()
    }
    attribute?.let { AttributeIcon(attribute = it, modifier = modifier) }
}
