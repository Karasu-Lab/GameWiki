package com.karasu256.gamewiki.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class ApiResponse<T>(
    val ok: Boolean,
    val data: T? = null,
    val error: JsonElement? = null,
)

@Serializable
data class Paginated<T>(
    val items: List<T>,
    val page: Int,
    @SerialName("page_size") val pageSize: Int,
    val total: Int,
    @SerialName("total_pages") val totalPages: Int,
)

@Serializable
enum class Locale(val tag: String) {
    @SerialName("en-us")
    EN_US("en-us"),

    @SerialName("ja-jp")
    JA_JP("ja-jp"),
}
