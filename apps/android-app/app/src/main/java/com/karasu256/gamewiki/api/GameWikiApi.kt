package com.karasu256.gamewiki.api

import android.content.res.Resources
import com.karasu256.gamewiki.BuildConfig
import com.karasu256.gamewiki.data.ApiResponse
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.data.Character
import com.karasu256.gamewiki.data.CharacterUpdate
import com.karasu256.gamewiki.data.Game
import com.karasu256.gamewiki.data.GenshinImpactFilter
import com.karasu256.gamewiki.data.ImportCharactersRequest
import com.karasu256.gamewiki.data.ImportCharactersResult
import com.karasu256.gamewiki.data.Locale
import com.karasu256.gamewiki.data.Paginated
import com.karasu256.gamewiki.data.Reaction
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class GameWikiApi(
    private val client: HttpClient = createHttpClient(),
) {
    suspend fun getCharacters(
        game: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
        lang: Locale? = null,
        name: String? = null,
        filters: Map<String, String> = emptyMap(),
    ): Paginated<Character> =
        client.get("characters") {
            game?.let { parameter("game", it) }
            parameter("page", page)
            parameter("page_size", pageSize)
            lang?.let { parameter("lang", it.tag) }
            name?.let { parameter("name", it) }
            filters.forEach { (key, value) -> parameter(key, value) }
        }.unwrap()

    suspend fun getCharacter(id: String): Character = client.get("characters/$id").unwrap()

    suspend fun updateCharacter(id: String, update: CharacterUpdate): Character =
        client.put("characters/$id") {
            contentType(ContentType.Application.Json)
            setBody(update)
        }.unwrap()

    suspend fun getGenshinImpactCharacters(
        filter: GenshinImpactFilter = GenshinImpactFilter(),
        page: Int = 1,
        pageSize: Int = 20,
        lang: Locale? = null,
    ): Paginated<Character> =
        getCharacters(
            game = "genshin-impact",
            page = page,
            pageSize = pageSize,
            lang = lang,
            name = filter.name,
            filters = buildMap {
                filter.element?.let { put("element", it.value) }
                filter.weaponType?.let { put("weapon_type", it.value) }
                filter.affiliation?.let { put("affiliation", it.value) }
            },
        )

    suspend fun getGames(): List<Game> = client.get("games").unwrap()

    suspend fun getReactions(game: String, attributeIds: List<String>): List<Reaction> =
        client.get("games/$game/reactions") {
            parameter("attributes", attributeIds.joinToString(","))
        }.unwrap()

    suspend fun getAttributes(game: String): List<Attribute> =
        client.get("attributes") {
            parameter("game", game)
        }.unwrap()

    suspend fun importCharacters(request: ImportCharactersRequest): ImportCharactersResult =
        client.post("characters") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.unwrap()

    private suspend inline fun <reified T> HttpResponse.unwrap(): T {
        val envelope = body<ApiResponse<T>>()
        val data = envelope.data
        if (!status.isSuccess() || !envelope.ok || data == null) {
            throw ApiException(status.value, envelope.error?.toString() ?: status.description)
        }
        return data
    }

    companion object {
        private fun acceptLanguage(): String {
            val locales = Resources.getSystem().configuration.locales
            return (0 until locales.size()).joinToString(",") { index ->
                val tag = locales[index].toLanguageTag()
                if (index == 0) tag else "$tag;q=${
                    "%.1f".format(
                        java.util.Locale.ROOT,
                        1.0 - index * 0.1
                    )
                }"
            }
        }

        fun createHttpClient(): HttpClient =
            HttpClient(OkHttp) {
                install(ContentNegotiation) {
                    json(
                        Json {
                            ignoreUnknownKeys = true
                            explicitNulls = false
                        },
                    )
                }
                defaultRequest {
                    header(HttpHeaders.AcceptLanguage, acceptLanguage())
                    url("${BuildConfig.API_HOST}/api/v1/")
                }
            }
    }
}
