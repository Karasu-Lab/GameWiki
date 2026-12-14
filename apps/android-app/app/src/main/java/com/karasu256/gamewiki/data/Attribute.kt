package com.karasu256.gamewiki.data

import kotlinx.serialization.Serializable

@Serializable
data class Attribute(
    val id: String,
    val color: String,
    val iconUrl: String? = null,
)
