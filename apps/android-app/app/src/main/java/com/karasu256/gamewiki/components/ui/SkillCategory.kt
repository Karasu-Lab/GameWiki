package com.karasu256.gamewiki.components.ui

import androidx.annotation.StringRes
import com.karasu256.gamewiki.R

enum class SkillCategory(val id: String, @StringRes val labelRes: Int) {
    ElementalSkill("elemental-skill", R.string.skill_category_elemental_skill),
    ElementalBurst("elemental-burst", R.string.skill_category_elemental_burst),
    ;

    companion object {
        fun of(id: String?): SkillCategory? = entries.firstOrNull { it.id == id }
    }
}
