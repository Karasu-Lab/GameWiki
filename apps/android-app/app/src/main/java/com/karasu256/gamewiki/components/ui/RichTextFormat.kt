package com.karasu256.gamewiki.components.ui

import androidx.compose.ui.graphics.Color
import com.karasu256.gamewiki.R

enum class PercentType(val richTextId: String, val sign: String, val color: Color) {
    Buff("percent-buff", "+", Color(0xFF34C759)), Debuff("percent-debuff", "-", Color(0xFFFF453A)),
}

enum class DamageType(val richTextId: String, val labelRes: Int) {
    Area("damage-area", R.string.damage_area), Wide(
        "damage-wide",
        R.string.damage_wide
    ),
    Local("damage-local", R.string.damage_local), Homing(
        "damage-homing",
        R.string.damage_homing
    ),
    Vaporize("damage-vaporize", R.string.damage_vaporize), Melt(
        "damage-melt",
        R.string.damage_melt
    ),
    Swirl("damage-swirl", R.string.damage_swirl), Crystallize(
        "damage-crystallize",
        R.string.damage_crystallize
    ),
    Bloom("damage-bloom", R.string.damage_bloom), Burgeon(
        "damage-burgeon",
        R.string.damage_burgeon
    ),
    Hyperbloom("damage-hyperbloom", R.string.damage_hyperbloom), Spread(
        "damage-spread",
        R.string.damage_spread
    ),
    Burning("damage-burning", R.string.damage_burning), Frozen(
        "damage-frozen",
        R.string.damage_frozen
    ),
    LunarBloom(
        "damage-lunar-bloom",
        R.string.damage_lunar_bloom
    ),
    LunarCharged(
        "damage-lunar-charged",
        R.string.damage_lunar_charged
    ),
    LunarCrystallize(
        "damage-lunar-crystallize",
        R.string.damage_lunar_crystallize
    ),
    StarElectro("damage-star-electro", R.string.damage_star_electro),
}

data class RichToken(
    val start: Int,
    val end: Int,
    val richTextId: String,
    val value: String,
) {
    val attributeId: String? get() = value.takeIf { richTextId == "attribute" }

    val isCombine: Boolean get() = richTextId == "combine" && value == "plus"

    val percentType: PercentType? get() = PercentType.entries.firstOrNull { it.richTextId == richTextId }

    val damageType: DamageType? get() = DamageType.entries.firstOrNull { it.richTextId == richTextId }

    val isGauge: Boolean get() = richTextId == "gauge" && value == "special"

    val isCharacterName: Boolean get() = richTextId == "character" && value == "name"

    val statType: StatType? get() = StatType.of(value.takeIf { richTextId == "stat" })

    val damagePercent: String? get() = value.substringBefore(',').ifEmpty { null }

    val damageExtra: String? get() = value.substringAfter(',', "").ifEmpty { null }
}

object RichTextFormat {
    private val richTextIds = (listOf(
        "attribute",
        "combine",
        "stat",
        "gauge",
        "character"
    ) + PercentType.entries.map { it.richTextId } + DamageType.entries.map { it.richTextId }).sortedByDescending { it.length }
    private val pattern = Regex("<(${richTextIds.joinToString("|")})-([a-z0-9.,-]*)>")
    private val attributeValue = Regex("[a-z0-9]+")
    private val damageValue = Regex("(\\d+(\\.\\d+)?)?(,-?\\d+(\\.\\d+)?)?")

    fun attributeToken(attributeId: String) = "<attribute-$attributeId>"

    fun combineToken() = "<combine-plus>"

    fun statToken(type: StatType) = "<stat-${type.id}>"

    fun gaugeToken() = "<gauge-special>"

    fun characterNameToken() = "<character-name>"

    fun percentToken(type: PercentType, value: String) = "<${type.richTextId}-$value>"

    fun damageToken(type: DamageType, percent: String?, extra: String?) =
        "<${type.richTextId}-${percent.orEmpty()}${extra?.let { ",$it" }.orEmpty()}>"

    fun tokens(text: String): List<RichToken> = pattern.findAll(text).map {
            RichToken(
                it.range.first, it.range.last + 1, it.groupValues[1], it.groupValues[2]
            )
        }.filter { isValid(it) }.toList()

    private fun isValid(token: RichToken): Boolean = when {
        token.attributeId != null -> attributeValue.matches(token.value)
        token.richTextId == "combine" -> token.isCombine
        token.percentType != null -> token.value.toDoubleOrNull() != null
        token.damageType != null -> damageValue.matches(token.value)
        token.richTextId == "stat" -> token.statType != null
        token.richTextId == "gauge" -> token.isGauge
        token.richTextId == "character" -> token.isCharacterName
        else -> false
    }

    fun adjacentAttributeIds(textBeforeCursor: String): List<String> {
        val ids = mutableListOf<String>()
        var end = textBeforeCursor.length
        for (token in tokens(textBeforeCursor).asReversed()) {
            if (ids.size == 3 || token.end != end) break
            if (token.attributeId != null) {
                ids += token.value
            } else if (!token.isCombine) {
                break
            }
            end = token.start
        }
        return ids
    }

    fun endsWithAttribute(textBeforeCursor: String): Boolean = tokens(textBeforeCursor).lastOrNull()
        ?.let { it.end == textBeforeCursor.length && it.attributeId != null } == true
}
