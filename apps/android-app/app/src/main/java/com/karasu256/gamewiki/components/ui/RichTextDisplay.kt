package com.karasu256.gamewiki.components.ui

import androidx.compose.ui.graphics.Color

class RichTextEnv(
    val damageLabels: Map<DamageType, String>,
    val attributeColors: Map<String, Color>,
    val combineLabel: String,
    val statLabels: Map<StatType, String>,
    val gaugeLabel: String,
    val characterName: String,
    val iconPlaceholder: String = " ",
)

data class TokenDisplay(val text: String, val color: Color?)

fun RichToken.display(env: RichTextEnv, previous: RichToken?): TokenDisplay? {
    if (isCombine) return TokenDisplay(env.combineLabel, null)
    if (isGauge) return TokenDisplay(env.gaugeLabel, null)
    if (isCharacterName) return TokenDisplay(env.characterName, null)
    statType?.let { return TokenDisplay(env.statLabels[it].orEmpty(), null) }
    percentType?.let { return TokenDisplay("${it.sign}$value%", it.color) }
    damageType?.let { type ->
        val extra = damageExtra?.let { if (it.startsWith("-")) it else "+$it" }.orEmpty()
        val color = previous
            ?.takeIf { it.end == start && it.attributeId != null }
            ?.let { env.attributeColors[it.value] }
        val percent = damagePercent?.let { "$it%" }.orEmpty()
        return TokenDisplay("${env.damageLabels[type].orEmpty()}$percent$extra", color)
    }
    return null
}

fun List<RichToken>.displays(env: RichTextEnv): List<TokenDisplay?> =
    mapIndexed { index, token -> token.display(env, getOrNull(index - 1)) }

fun List<RichToken>.replacementLengths(env: RichTextEnv): List<Int> =
    displays(env).map { it?.text?.length ?: env.iconPlaceholder.length }
