package com.karasu256.gamewiki.components.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.asPainter
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.data.Character
import com.karasu256.gamewiki.images.ImageRepository
import com.karasu256.gamewiki.repository.AttributeIconRepository
import coil3.Image as CoilImage

@Composable
fun CharacterIcon(
    character: Character,
    modifier: Modifier = Modifier,
    attribute: Attribute? = null,
    backgroundColor: Color? = null,
    onLongClick: (() -> Unit)? = null,
) {
    val density = LocalDensity.current
    val shape = remember(density) { RoundedCornerShape(with(density) { 30.toDp() }) }
    var loaded by remember(character.iconUrl) {
        mutableStateOf(ImageRepository.isLoaded(character.iconUrl))
    }
    val alpha = animateFloatAsState(if (loaded) 1f else 0f)
    val borderColor = remember(attribute?.color) {
        attribute?.let { Color(android.graphics.Color.parseColor(it.color)) }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .graphicsLayer { this.alpha = alpha.value }
            .then(
                if (onLongClick == null) {
                    Modifier
                } else {
                    Modifier
                        .clip(shape)
                        .combinedClickable(onClick = {}, onLongClick = onLongClick)
                },
            ),
    ) {
        AsyncImage(
            model = character.iconUrl,
            imageLoader = ImageRepository.loader(LocalContext.current),
            contentDescription = character.name,
            contentScale = ContentScale.Crop,
            onSuccess = {
                ImageRepository.markLoaded(character.iconUrl)
                loaded = true
            },
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .then(
                    if (backgroundColor == null) {
                        Modifier
                    } else {
                        Modifier.background(backgroundColor)
                    },
                )
                .then(
                    if (borderColor == null) {
                        Modifier
                    } else {
                        Modifier.border(2.dp, borderColor, shape)
                    },
                ),
        )
        if (attribute != null) {
            AttributeBadge(
                attribute = attribute,
                modifier = Modifier.align(Alignment.TopStart),
            )
        }
    }
}

@Composable
private fun AttributeBadge(
    attribute: Attribute,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val icon by produceState<CoilImage?>(null, attribute) {
        value = runCatching { AttributeIconRepository.getIcon(context, attribute) }.getOrNull()
    }
    icon?.let {
        Image(
            painter = it.asPainter(context),
            contentDescription = null,
            modifier = modifier
                .fillMaxWidth(0.3f)
                .aspectRatio(1f)
                .background(Color.White, CircleShape)
                .clip(CircleShape)
                .padding(2.dp),
        )
    }
}
