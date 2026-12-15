package com.karasu256.gamewiki.data

import kotlinx.serialization.Serializable

@Serializable
data class StatValueUpdate(
    val atMinLevel: Double? = null,
    val atMaxLevel: Double? = null,
) {
    val isEmpty: Boolean get() = atMinLevel == null && atMaxLevel == null
}

@Serializable
data class StatusUpdate(
    val hp: StatValueUpdate? = null,
    val attack: StatValueUpdate? = null,
) {
    val isEmpty: Boolean get() = hp == null && attack == null
}

@Serializable
data class ThumbnailUpdate(
    val offsetX: Double? = null,
    val offsetY: Double? = null,
    val scale: Double? = null,
) {
    val isEmpty: Boolean get() = offsetX == null && offsetY == null && scale == null
}

@Serializable
data class SkillUpdate(
    val name: String? = null,
    val description: String? = null,
) {
    val isEmpty: Boolean get() = name == null && description == null
}

@Serializable
data class SpecialGaugeUpdate(
    val name: String? = null,
    val description: String? = null,
) {
    val isEmpty: Boolean get() = name == null && description == null
}

@Serializable
data class CharacterUpdate(
    val name: String? = null,
    val skill: SkillUpdate? = null,
    val upperSkill: SkillUpdate? = null,
    val specialGauge: SpecialGaugeUpdate? = null,
    val reactions: List<String>? = null,
    val thumbnail: ThumbnailUpdate? = null,
    val status: StatusUpdate? = null,
) {
    val isEmpty: Boolean
        get() = name == null && skill == null && upperSkill == null && specialGauge == null &&
            reactions == null && thumbnail == null && status == null
}
