package com.karasu256.gamewiki.data

import kotlinx.serialization.Serializable

@Serializable
data class Game(
    val id: String,
    val abbreviation: String? = null,
    val minCharacterLevel: Int,
    val maxCharacterLevel: Int,
    val defaultMaxCharacterLevel: Int,
    val characterLevelCaps: List<Int>,
)
