package com.karasu256.gamewiki.repository

import com.karasu256.gamewiki.api.GameWikiApi
import com.karasu256.gamewiki.data.Game

object GameRepository : CacheableRepository() {
    private val api = GameWikiApi()

    suspend fun getGames(forceRefresh: Boolean = false): List<Game> =
        cached(key = "games", forceRefresh = forceRefresh) { api.getGames() }
}
