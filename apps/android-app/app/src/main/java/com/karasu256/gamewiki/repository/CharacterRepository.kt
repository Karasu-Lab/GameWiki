package com.karasu256.gamewiki.repository

import com.karasu256.gamewiki.api.GameWikiApi
import com.karasu256.gamewiki.data.Character
import com.karasu256.gamewiki.data.CharacterUpdate
import com.karasu256.gamewiki.data.Locale
import com.karasu256.gamewiki.data.Paginated
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object CharacterRepository : CacheableRepository() {
    private val api = GameWikiApi()

    suspend fun getCharacters(
        game: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
        lang: Locale? = null,
        name: String? = null,
        filters: Map<String, String> = emptyMap(),
        forceRefresh: Boolean = false,
    ): Paginated<Character> =
        cached(
            key = "characters:$game:$page:$pageSize:${lang?.tag}:$name:${filters.toSortedMap()}",
            forceRefresh = forceRefresh,
        ) {
            api.getCharacters(game, page, pageSize, lang, name, filters)
        }

    private val _updates = MutableSharedFlow<Character>(extraBufferCapacity = 8)
    val updates: SharedFlow<Character> = _updates.asSharedFlow()

    suspend fun updateCharacter(id: String, update: CharacterUpdate): Character =
        api.updateCharacter(id, update).also {
            clearCache()
            _updates.tryEmit(it)
        }

    suspend fun getCharacter(
        id: String,
        forceRefresh: Boolean = false,
    ): Character =
        cached(key = "character:$id", forceRefresh = forceRefresh) {
            api.getCharacter(id)
        }
}
