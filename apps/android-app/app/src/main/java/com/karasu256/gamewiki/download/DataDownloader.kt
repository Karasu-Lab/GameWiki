package com.karasu256.gamewiki.download

import com.karasu256.gamewiki.BuildConfig
import com.karasu256.gamewiki.api.GameWikiApi
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.net.URI

class DataDownloader(
    private val store: LocalImageStore,
    private val api: GameWikiApi = GameWikiApi(),
    private val client: HttpClient = HttpClient(OkHttp),
) {
    suspend fun pendingUrls(): List<String> {
        val urls = linkedSetOf<String>()
        var page = 1
        do {
            val result = api.getCharacters(page = page, pageSize = PAGE_SIZE)
            result.items.forEach { character ->
                listOfNotNull(character.iconUrl, character.thumbnailUrl)
                    .filter(::isOnCdn)
                    .forEach(urls::add)
            }
            page++
        } while (page <= result.totalPages)
        return urls.filter { store.existing(it) == null }
    }

    fun download(urls: List<String>): Flow<Int> = flow {
        emit(0)
        urls.forEachIndexed { index, url ->
            val response: HttpResponse = client.get(url)
            check(response.status.isSuccess()) { "Download failed: ${response.status} $url" }
            store.write(url, response.body())
            emit((index + 1) * 100 / urls.size)
        }
    }

    private fun isOnCdn(url: String): Boolean =
        runCatching { URI(url).host }.getOrNull() == BuildConfig.CDN_HOST

    private companion object {
        const val PAGE_SIZE = 100
    }
}
