package com.karasu256.gamewiki.repository

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.updateAndGet
import androidx.core.content.edit

class FavoriteRepository private constructor(
    private val preferences: SharedPreferences,
) {
    private val _favorites = MutableStateFlow(
        preferences.getStringSet(KEY_FAVORITES, emptySet()).orEmpty().toSet(),
    )
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    fun toggle(characterId: String) {
        val updated = _favorites.updateAndGet { ids ->
            if (characterId in ids) ids - characterId else ids + characterId
        }
        preferences.edit { putStringSet(KEY_FAVORITES, updated) }
    }

    companion object {
        private const val PREFERENCES_NAME = "favorites"
        private const val KEY_FAVORITES = "character_ids"

        @Volatile
        private var instance: FavoriteRepository? = null

        fun of(context: Context): FavoriteRepository = instance ?: synchronized(this) {
            instance ?: FavoriteRepository(
                context.applicationContext.getSharedPreferences(
                        PREFERENCES_NAME,
                        Context.MODE_PRIVATE
                    ),
            ).also { instance = it }
        }
    }
}
