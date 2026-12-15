package com.karasu256.gamewiki.components.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.karasu256.gamewiki.R

@Composable
fun skillCategoryLabel(id: String?): String? =
    SkillCategory.of(id)?.let { stringResource(it.labelRes) }

enum class SkillCategory(val id: String, @StringRes val labelRes: Int) {
    ElementalSkill(
        "elemental-skill",
        R.string.skill_category_elemental_skill
    ),
    ElementalBurst("elemental-burst", R.string.skill_category_elemental_burst), ;

    companion object {
        fun of(id: String?): SkillCategory? = entries.firstOrNull { it.id == id }
    }
}
