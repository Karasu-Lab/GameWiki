package com.karasu256.gamewiki.repository

import android.content.Context
import coil3.Image
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.images.ImageRepository

object AttributeIconRepository : CacheableRepository() {
    suspend fun getIcon(
        context: Context,
        attribute: Attribute,
        forceRefresh: Boolean = false,
    ): Image? {
        val url = attribute.iconUrl ?: return null
        return cached(key = "attribute-icon:${attribute.id}:$url", forceRefresh = forceRefresh) {
            val size = (64 * context.resources.displayMetrics.density).toInt()
            val request = ImageRequest.Builder(context).data(url).size(size).build()
            when (val result = ImageRepository.loader(context).execute(request)) {
                is SuccessResult -> result.image
                is ErrorResult -> throw result.throwable
            }
        }
    }
}
