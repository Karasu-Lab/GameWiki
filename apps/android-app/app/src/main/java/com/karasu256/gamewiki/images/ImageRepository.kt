package com.karasu256.gamewiki.images

import android.content.Context
import coil3.ImageLoader
import coil3.Uri
import coil3.disk.DiskCache
import coil3.intercept.Interceptor
import coil3.request.ImageResult
import com.karasu256.gamewiki.download.LocalImageStore
import coil3.key.Keyer
import coil3.memory.MemoryCache
import coil3.request.Options
import okio.Path.Companion.toOkioPath
import java.net.URI
import java.util.concurrent.ConcurrentHashMap

object ImageRepository {
    @Volatile
    private var loader: ImageLoader? = null

    private val loadedUrls = ConcurrentHashMap.newKeySet<String>()

    fun cacheKey(url: String): String? {
        val uri = runCatching { URI(url) }.getOrNull() ?: return null
        val host = uri.host ?: return null
        return host + uri.path.orEmpty()
    }

    fun isLoaded(url: String?): Boolean = url != null && url in loadedUrls

    fun markLoaded(url: String?) {
        if (url != null) loadedUrls.add(url)
    }

    fun loader(context: Context): ImageLoader =
        loader ?: synchronized(this) {
            loader ?: build(context.applicationContext).also { loader = it }
        }

    private fun build(context: Context): ImageLoader =
        ImageLoader.Builder(context)
            .components {
                add(LocalImageInterceptor(LocalImageStore.of(context)))
                add(HostPathKeyer)
            }
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(context, 0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(context.cacheDir.resolve("image_cache").toOkioPath())
                    .maxSizeBytes(128L * 1024 * 1024)
                    .build()
            }
            .build()

    private class LocalImageInterceptor(private val store: LocalImageStore) : Interceptor {
        override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
            val file = (chain.request.data as? String)?.let(store::existing)
                ?: return chain.proceed()
            return chain.withRequest(chain.request.newBuilder().data(file).build()).proceed()
        }
    }

    private object HostPathKeyer : Keyer<Uri> {
        override fun key(data: Uri, options: Options): String? = cacheKey(data.toString())
    }
}
