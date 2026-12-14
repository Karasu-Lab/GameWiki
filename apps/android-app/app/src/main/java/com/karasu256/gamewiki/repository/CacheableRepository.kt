package com.karasu256.gamewiki.repository

import java.util.concurrent.ConcurrentHashMap

abstract class CacheableRepository {
    private val cache = ConcurrentHashMap<String, Any>()

    protected suspend fun <T : Any> cached(
        key: String,
        forceRefresh: Boolean = false,
        fetch: suspend () -> T,
    ): T {
        if (!forceRefresh) {
            @Suppress("UNCHECKED_CAST")
            cache[key]?.let { return it as T }
        }
        return fetch().also { cache[key] = it }
    }

    fun clearCache() = cache.clear()
}
