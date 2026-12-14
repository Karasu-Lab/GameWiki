package com.karasu256.gamewiki.components.ui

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
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
    onLongClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(with(LocalDensity.current) { 30.toDp() })
    val imageLoader = ImageRepository.loader(LocalContext.current)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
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
            imageLoader = imageLoader,
            contentDescription = character.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .then(
                    if (attribute == null) {
                        Modifier
                    } else {
                        Modifier.border(
                            2.dp,
                            Color(android.graphics.Color.parseColor(attribute.color)),
                            shape,
                        )
                    },
                ),
        )
        if (attribute != null) {
            val context = LocalContext.current
            val icon by produceState<CoilImage?>(null, attribute) {
                value = runCatching { AttributeIconRepository.getIcon(context, attribute) }.getOrNull()
            }
            icon?.let {
                Image(
                    painter = it.asPainter(context),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth(0.3f)
                        .aspectRatio(1f)
                        .background(Color.White, CircleShape)
                        .clip(CircleShape)
                        .padding(2.dp),
                )
            }
        }
    }
}
