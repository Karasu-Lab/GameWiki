package com.karasu256.gamewiki.components.ui

import androidx.annotation.StringRes
import com.karasu256.gamewiki.R

enum class StatType(val id: String, @StringRes val labelRes: Int) {
    Hp("hp", R.string.hp), Attack("attack", R.string.attack), Defense(
        "defense",
        R.string.defense
    ),
    ElementalMastery(
        "elemental-mastery",
        R.string.elemental_mastery
    ),
    EnergyRecharge("energy-recharge", R.string.energy_recharge), CritRate(
        "crit-rate",
        R.string.crit_rate
    ),
    CritDamage("crit-damage", R.string.crit_damage), ElementalDamageBonus(
        "elemental-damage-bonus",
        R.string.elemental_damage_bonus
    ),
    Speed("speed", R.string.speed), AttributeDamageBonus(
        "attribute-damage-bonus",
        R.string.attribute_damage_bonus
    ),
    BreakEffect("break-effect", R.string.break_effect), Elation(
        "elation",
        R.string.elation
    ),
    OutgoingHealing(
        "outgoing-healing",
        R.string.outgoing_healing
    ),
    EnergyRegenerationRate(
        "energy-regeneration-rate",
        R.string.energy_regeneration_rate
    ),
    EffectHitRate(
        "effect-hit-rate",
        R.string.effect_hit_rate
    ),
    EffectResistance("effect-resistance", R.string.effect_resistance), Impact(
        "impact",
        R.string.impact
    ),
    AnomalyMastery(
        "anomaly-mastery",
        R.string.anomaly_mastery
    ),
    AnomalyProficiency("anomaly-proficiency", R.string.anomaly_proficiency), PenRatio(
        "pen-ratio",
        R.string.pen_ratio
    ),
    Pen("pen", R.string.pen), EnergyRegeneration(
        "energy-regeneration",
        R.string.energy_regeneration
    ), ;

    companion object {
        fun of(id: String?): StatType? = entries.firstOrNull { it.id == id }
    }
}
