package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.size.Size

@Composable
fun CharacterThumbnail(
    url: String?,
    contentDescription: String?,
    imageLoader: ImageLoader,
    offsetX: Float,
    offsetY: Float,
    scale: Float,
    modifier: Modifier = Modifier,
    onTransform: ((panX: Float, panY: Float, zoom: Float) -> Unit)? = null,
) {
    var imageSize by remember { mutableStateOf(IntSize.Zero) }
    val currentOnTransform by rememberUpdatedState(onTransform)

    Box(
        modifier = modifier.then(
            if (onTransform == null) {
                Modifier
            } else {
                Modifier.pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        currentOnTransform?.invoke(
                            pan.x / maxOf(1, imageSize.width),
                            pan.y / maxOf(1, imageSize.height),
                            zoom,
                        )
                    }
                }
            },
        ),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalPlatformContext.current)
                .data(url)
                .size(Size.ORIGINAL)
                .build(),
            imageLoader = imageLoader,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { imageSize = it }
                .graphicsLayer {
                    translationX = offsetX * size.width
                    translationY = offsetY * size.height
                    scaleX = scale
                    scaleY = scale
                }
                .clip(RoundedCornerShape(24.dp)),
        )
    }
}
