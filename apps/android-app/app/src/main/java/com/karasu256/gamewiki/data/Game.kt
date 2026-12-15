package com.karasu256.gamewiki.data

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

@Serializable
data class Rarity(
    val rarity: Int,
    val color: String,
)

@Serializable
data class Reaction(
    val richTextId: String,
    val conditional: Boolean,
    val ability: String? = null,
)

@Serializable
data class SkillCategories(
    val skill: String? = null,
    val upperSkill: String? = null,
)

@Serializable
data class Game(
    val id: String,
    val skillCategories: SkillCategories = SkillCategories(),
    val stats: List<String> = emptyList(),
    val abbreviation: String? = null,
    val minCharacterLevel: Int,
    val maxCharacterLevel: Int,
    val defaultMaxCharacterLevel: Int,
    val characterLevelCaps: List<Int>,
    val rarities: List<Rarity>,
    val damageTypes: List<String>,
    val reactionDamageTypes: List<String>,
) {
    fun rarityColor(rarity: Int?): Color? =
        rarities.firstOrNull { it.rarity == rarity }
            ?.let { Color(android.graphics.Color.parseColor(it.color)) }
}
