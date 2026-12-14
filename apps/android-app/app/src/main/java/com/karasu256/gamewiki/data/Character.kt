package com.karasu256.gamewiki.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class StatValue(
    val atMinLevel: Double,
    val atMaxLevel: Double,
) : java.io.Serializable

@Serializable
data class CharacterStatus(
    val hp: StatValue,
    val attack: StatValue,
) : java.io.Serializable

@Serializable
data class Character(
    val id: String,
    val game: String,
    val externalId: String,
    val attributeId: String? = null,
    val weaponType: String? = null,
    val affiliation: String? = null,
    val rarity: Int? = null,
    val iconUrl: String? = null,
    val thumbnailUrl: String? = null,
    val createdAt: String,
    val name: String? = null,
    val status: CharacterStatus? = null,
) : java.io.Serializable

@Serializable
data class ImportCharactersRequest(
    val game: String,
    val snapshots: Map<Locale, JsonElement>,
    val details: Map<String, JsonElement> = emptyMap(),
)

@Serializable
data class ImportCharactersResult(
    val characters: Int,
    val translations: Int,
)
