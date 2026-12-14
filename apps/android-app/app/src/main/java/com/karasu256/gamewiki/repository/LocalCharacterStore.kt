package com.karasu256.gamewiki.repository

import android.content.Context
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.data.Character
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class StoredCharacters(
    val characters: List<Character>,
    val attributes: Map<String, Attribute>,
)

class LocalCharacterStore private constructor(
    private val root: File,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun read(game: String?): StoredCharacters? = withContext(Dispatchers.IO) {
        val file = fileFor(game).takeIf { it.isFile } ?: return@withContext null
        runCatching { json.decodeFromString<StoredCharacters>(file.readText()) }.getOrNull()
    }

    suspend fun write(game: String?, value: StoredCharacters) = withContext(Dispatchers.IO) {
        val target = fileFor(game)
        target.parentFile?.mkdirs()
        val partial = File(target.parentFile, "${target.name}.part")
        partial.writeText(json.encodeToString(value))
        check(partial.renameTo(target)) { "Failed to store characters for $game" }
    }

    private fun fileFor(game: String?): File =
        File(root, "${(game ?: ALL).replace(Regex("[^A-Za-z0-9_-]"), "_")}.json")

    companion object {
        private const val DIRECTORY = "stored_characters"
        private const val ALL = "all"

        @Volatile
        private var instance: LocalCharacterStore? = null

        fun of(context: Context): LocalCharacterStore =
            instance ?: synchronized(this) {
                instance ?: LocalCharacterStore(File(context.applicationContext.filesDir, DIRECTORY))
                    .also { instance = it }
            }
    }
}
