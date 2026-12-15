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
        write(fileFor(game), value)
    }

    suspend fun replace(character: Character) = withContext(Dispatchers.IO) {
        root.listFiles { file -> file.extension == "json" }.orEmpty().forEach { file ->
            val stored =
                runCatching { json.decodeFromString<StoredCharacters>(file.readText()) }.getOrNull()
                    ?.takeIf { value -> value.characters.any { it.id == character.id } }
                    ?: return@forEach
            write(
                file,
                stored.copy(
                    characters = stored.characters.map { if (it.id == character.id) character else it },
                ),
            )
        }
    }

    private fun write(target: File, value: StoredCharacters) {
        target.parentFile?.mkdirs()
        target.writeText(json.encodeToString(value))
    }

    private fun fileFor(game: String?): File =
        File(root, "${(game ?: ALL).replace(Regex("[^A-Za-z0-9_-]"), "_")}.json")

    companion object {
        private const val DIRECTORY = "stored_characters"
        private const val ALL = "all"

        @Volatile
        private var instance: LocalCharacterStore? = null

        fun of(context: Context): LocalCharacterStore = instance ?: synchronized(this) {
            instance ?: LocalCharacterStore(
                File(
                    context.applicationContext.filesDir, DIRECTORY
                )
            ).also { instance = it }
        }
    }
}
