package com.karasu256.gamewiki.components.ui

import androidx.annotation.StringRes
import com.karasu256.gamewiki.R

enum class StatType(val id: String, @StringRes val labelRes: Int) {
    Hp("hp", R.string.hp),
    Attack("attack", R.string.attack),
    Defense("defense", R.string.defense),
    ElementalMastery("elemental-mastery", R.string.elemental_mastery),
    CritRate("crit-rate", R.string.crit_rate),
    CritDamage("crit-damage", R.string.crit_damage),
    ElementalDamageBonus("elemental-damage-bonus", R.string.elemental_damage_bonus),
    ;

    companion object {
        fun of(id: String?): StatType? = entries.firstOrNull { it.id == id }
    }
}
