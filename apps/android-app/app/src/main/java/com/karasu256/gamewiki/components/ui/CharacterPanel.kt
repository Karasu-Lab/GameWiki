package com.karasu256.gamewiki.components.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.karasu256.gamewiki.R
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.data.Character
import com.karasu256.gamewiki.data.SkillCategories
import com.karasu256.gamewiki.data.SpecialGauge
import com.karasu256.gamewiki.screens.CharacterStatusUiState
import kotlinx.coroutines.delay

data class PanelEdit(
    val hp: EditableValue?,
    val attack: EditableValue?,
    val skill: SkillEdit?,
    val upperSkill: SkillEdit?,
    val specialGauge: SpecialGaugeEdit?,
)

@Composable
fun CharacterPanel(
    character: Character,
    attribute: Attribute?,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    bodyHeight: Dp = 272.dp,
    iconSize: Dp = 72.dp,
    iconLift: Dp = 30.dp,
    iconMargin: Dp = 8.dp,
    tabCorner: Dp = 10.dp,
    fillet: Dp = 8.dp,
    bodyCorner: Dp = 24.dp,
    status: CharacterStatusUiState = CharacterStatusUiState(),
    rarityColor: Color? = null,
    levelSlot: SlotNumberController? = null,
    skillCategories: SkillCategories = SkillCategories(),
    characterName: String? = null,
    specialGauge: SpecialGauge? = null,
    maxLevel: Int = 1,
    isMaxLevel: Boolean = false,
    onReload: () -> Unit = {},
    onEdit: () -> Unit = {},
    onSettings: (() -> Unit)? = null,
    edit: PanelEdit? = null,
    reloadButtonSize: Dp = 48.dp,
    reloadButtonMargin: Dp = 12.dp,
    maxLevelColor: Color = Color(0xFF89FF93),
    diffIntervalMillis: Long = 1500,
) {
    val rise = iconLift + iconMargin
    val tabWidth = iconSize + iconMargin * 2
    var showDiff by remember { mutableStateOf(false) }
    LaunchedEffect(isMaxLevel, edit == null) {
        showDiff = false
        while (isMaxLevel && edit == null) {
            delay(diffIntervalMillis)
            showDiff = !showDiff
        }
    }
    val reloadColor by animateColorAsState(
        targetValue = if (isMaxLevel) maxLevelColor else MaterialTheme.colorScheme.secondaryContainer,
        label = "reloadColor",
    )

    val subjects = RichTextSubjects(
        characterName = characterName ?: character.name ?: character.externalId,
        gaugeName = edit?.specialGauge?.name?.value ?: specialGauge?.name,
    )
    CompositionLocalProvider(LocalRichTextSubjects provides subjects) {
        val panelHeight = if (edit == null) {
            Modifier.height(bodyHeight + rise)
        } else {
            Modifier.heightIn(min = bodyHeight + rise)
        }
        Box(
            modifier = modifier
                .fillMaxWidth()
                .then(panelHeight)
        ) {
            Surface(
                color = color,
                shape = IconTabShape(
                    tabWidth = tabWidth,
                    rise = rise,
                    tabCorner = tabCorner,
                    fillet = fillet,
                    bodyCorner = bodyCorner,
                ),
                modifier = Modifier.matchParentSize(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .hitArea()
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 16.dp, top = rise + 12.dp, bottom = 12.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .padding(start = tabWidth + 8.dp),
                ) {
                    BorderedContainer(modifier = Modifier.fillMaxHeight()) {
                        StatItem(
                            icon = Icons.Filled.Favorite,
                            label = stringResource(R.string.hp),
                            stat = status.hp,
                            showDiff = showDiff,
                            editable = edit?.hp,
                            editing = edit != null,
                        )
                        StatItem(
                            icon = Icons.Filled.Bolt,
                            label = stringResource(R.string.attack),
                            stat = status.attack,
                            showDiff = showDiff,
                            editable = edit?.attack,
                            editing = edit != null,
                        )
                    }
                    LevelContainer(
                        levelSlot = levelSlot, maxLevel = maxLevel, isMaxLevel = isMaxLevel
                    )
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp),
                ) {
                    SkillContainer(
                        gameId = character.game,
                        category = skillCategoryLabel(skillCategories.skill),
                        name = character.skillName,
                        nameHint = stringResource(R.string.skill_name_hint),
                        description = character.skillDescription,
                        descriptionHint = stringResource(R.string.skill_hint),
                        editable = edit?.skill,
                        editing = edit != null,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SkillContainer(
                        gameId = character.game,
                        category = skillCategoryLabel(skillCategories.upperSkill),
                        name = character.upperSkillName,
                        nameHint = stringResource(R.string.upper_skill_name_hint),
                        description = character.upperSkillDescription,
                        descriptionHint = stringResource(R.string.upper_skill_hint),
                        editable = edit?.upperSkill,
                        editing = edit != null,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SpecialGaugeContainer(
                        gameId = character.game,
                        name = specialGauge?.name,
                        description = specialGauge?.description,
                        editable = edit?.specialGauge,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            PanelActionButtons(
                editing = edit != null,
                reloadColor = reloadColor,
                onReload = onReload,
                onEdit = onEdit,
                onSettings = onSettings,
                buttonSize = reloadButtonSize,
                margin = reloadButtonMargin,
                modifier = Modifier.align(Alignment.TopEnd),
            )
            CharacterIcon(
                character = character,
                attribute = attribute,
                backgroundColor = rarityColor,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = iconMargin, top = iconMargin)
                    .size(iconSize),
            )
        }
    }
}
