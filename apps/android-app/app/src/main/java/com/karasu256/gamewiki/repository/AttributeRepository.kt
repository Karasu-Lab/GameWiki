package com.karasu256.gamewiki.repository

import com.karasu256.gamewiki.api.GameWikiApi
import com.karasu256.gamewiki.data.Attribute

object AttributeRepository : CacheableRepository() {
    private val api = GameWikiApi()

    suspend fun getAttributes(
        game: String,
        forceRefresh: Boolean = false,
    ): List<Attribute> =
        cached(key = "attributes:$game", forceRefresh = forceRefresh) {
            api.getAttributes(game)
        }
}
