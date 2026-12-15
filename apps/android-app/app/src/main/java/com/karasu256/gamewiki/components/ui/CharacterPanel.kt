package com.karasu256.gamewiki.components.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.karasu256.gamewiki.R
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.data.Character
import com.karasu256.gamewiki.data.SkillCategories
import com.karasu256.gamewiki.screens.CharacterStatusUiState
import com.karasu256.gamewiki.screens.StatSlot
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

data class EditableValue(
    val value: Int,
    val resetKey: Any,
    val onChange: (Int) -> Unit,
)

data class EditableText(
    val value: String,
    val onChange: (String) -> Unit,
)

data class SkillEdit(
    val name: EditableText,
    val description: EditableText,
)

data class PanelEdit(
    val hp: EditableValue?,
    val attack: EditableValue?,
    val skill: SkillEdit?,
    val upperSkill: SkillEdit?,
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

    Box(modifier = modifier.fillMaxWidth().height(bodyHeight + rise)) {
        Surface(
            color = color,
            shape = IconTabShape(
                tabWidth = tabWidth,
                rise = rise,
                tabCorner = tabCorner,
                fillet = fillet,
                bodyCorner = bodyCorner,
            ),
            modifier = Modifier.fillMaxWidth().height(bodyHeight + rise),
        ) {
            Box(modifier = Modifier.fillMaxSize().hitArea())
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 16.dp, top = rise + 12.dp)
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
                LevelContainer(levelSlot = levelSlot, maxLevel = maxLevel, isMaxLevel = isMaxLevel)
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp),
            ) {
                SkillContainer(
                    gameId = character.game,
                    category = SkillCategory.of(skillCategories.skill)?.let { stringResource(it.labelRes) },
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
                    category = SkillCategory.of(skillCategories.upperSkill)?.let { stringResource(it.labelRes) },
                    name = character.upperSkillName,
                    nameHint = stringResource(R.string.upper_skill_name_hint),
                    description = character.upperSkillDescription,
                    descriptionHint = stringResource(R.string.upper_skill_hint),
                    editable = edit?.upperSkill,
                    editing = edit != null,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        val reloadBottomGap = with(LocalDensity.current) { reloadButtonMargin.roundToPx() }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(reloadButtonMargin, Alignment.Bottom),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = DetailTopBarEndPadding + (FavoriteButtonSize - reloadButtonSize) / 2)
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    layout(placeable.width, 0) {
                        placeable.place(0, -placeable.height - reloadBottomGap)
                    }
                },
        ) {
            if (edit != null && onSettings != null) {
                FilledIconButton(
                    onClick = onSettings,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                    modifier = Modifier.size(reloadButtonSize),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.settings),
                    )
                }
            }
            FilledIconButton(
                onClick = onEdit,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
                modifier = Modifier.size(reloadButtonSize),
            ) {
                if (edit == null) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = stringResource(R.string.edit),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = stringResource(R.string.confirm),
                    )
                }
            }
            FilledIconButton(
                onClick = onReload,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = reloadColor,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
                modifier = Modifier.size(reloadButtonSize),
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = stringResource(R.string.reload),
                )
            }
        }
        CharacterIcon(
            character = character,
            attribute = attribute,
            backgroundColor = rarityColor,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = iconMargin, bottom = bodyHeight - iconSize)
                .offset(y = -iconLift)
                .size(iconSize),
        )
    }
}

@Composable
private fun StatItem(
    icon: ImageVector,
    label: String,
    stat: StatSlot?,
    showDiff: Boolean,
    editable: EditableValue?,
    editing: Boolean,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(20.dp))
        if (editing) {
            if (editable != null) {
                NumberField(
                    value = editable.value,
                    resetKey = editable.resetKey,
                    onChange = editable.onChange,
                    modifier = Modifier.weight(1f),
                )
            }
        } else if (stat != null) {
            Crossfade(
                targetState = showDiff,
                modifier = Modifier.weight(1f),
                animationSpec = tween(durationMillis = 600),
                label = "statDiff",
            ) { diff ->
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    if (diff) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(text = stat.diff.toString(), style = MaterialTheme.typography.bodyLarge)
                        }
                    } else {
                        SlotNumberText(controller = stat.slot, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberField(
    value: Int,
    resetKey: Any,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var text by remember(resetKey) { mutableStateOf(value.toString()) }
    val color = MaterialTheme.colorScheme.onSurface
    BasicTextField(
        value = text,
        onValueChange = { input ->
            val digits = input.filter(Char::isDigit).take(9)
            text = digits
            onChange(digits.toIntOrNull() ?: 0)
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = color, textAlign = TextAlign.End),
        cursorBrush = SolidColor(color),
        modifier = modifier,
    )
}

@Composable
private fun LevelContainer(
    levelSlot: SlotNumberController?,
    maxLevel: Int,
    isMaxLevel: Boolean,
    maxLevelTextColor: Color = Color(0xFF34FFF1),
) {
    val levelColor by animateColorAsState(
        targetValue = if (isMaxLevel) maxLevelTextColor else MaterialTheme.colorScheme.onSurface,
        label = "levelTextColor",
    )
    val levelStyle = MaterialTheme.typography.bodyLarge.copy(color = levelColor)
    BorderedContainer(modifier = Modifier.fillMaxHeight()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.level_label), style = levelStyle)
            Spacer(modifier = Modifier.weight(1f))
            if (levelSlot != null) {
                SlotNumberText(controller = levelSlot, style = levelStyle)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.max_level_label),
                style = MaterialTheme.typography.bodyMedium,
                color = maxLevelTextColor,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = maxLevel.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = maxLevelTextColor,
            )
        }
    }
}

private fun Modifier.widthFractionAtLeastContent(fraction: Float): Modifier =
    layout { measurable, constraints ->
        val limit = if (constraints.hasBoundedWidth) {
            (constraints.maxWidth * fraction).roundToInt()
        } else {
            0
        }
        val required = measurable.maxIntrinsicWidth(constraints.maxHeight)
        val width = maxOf(limit, required).coerceAtMost(constraints.maxWidth)
        val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = width))
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

@Composable
private fun SkillContainer(
    gameId: String,
    category: String?,
    name: String?,
    nameHint: String,
    description: String?,
    descriptionHint: String,
    editable: SkillEdit?,
    editing: Boolean,
    modifier: Modifier = Modifier,
    descriptionLines: Int = 2,
) {
    val nameStyle = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.onSurface)
    val descriptionStyle = MaterialTheme.typography.bodyMedium
        .copy(color = MaterialTheme.colorScheme.onSurface)
    BorderedContainer(widthFraction = null, modifier = modifier) {
        if (editing && editable != null) {
            SkillHeader(category = category, style = nameStyle) { headerModifier ->
                RichTextField(
                    value = editable.name.value,
                    onValueChange = editable.name.onChange,
                    gameId = gameId,
                    hint = nameHint,
                    style = nameStyle,
                    lines = 1,
                    modifier = headerModifier,
                )
            }
            RichTextField(
                value = editable.description.value,
                onValueChange = editable.description.onChange,
                gameId = gameId,
                hint = descriptionHint,
                style = descriptionStyle,
                lines = descriptionLines,
            )
        } else {
            SkillHeader(category = category, style = nameStyle) { headerModifier ->
                RichText(
                    text = name,
                    gameId = gameId,
                    style = nameStyle,
                    maxLines = 1,
                    modifier = headerModifier,
                )
            }
            RichText(
                text = description,
                gameId = gameId,
                style = descriptionStyle,
                minLines = descriptionLines,
                maxLines = descriptionLines,
            )
        }
    }
}

@Composable
private fun SkillHeader(
    category: String?,
    style: TextStyle,
    content: @Composable (Modifier) -> Unit,
) {
    if (category == null) {
        content(Modifier.fillMaxWidth())
        return
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = category, style = style, maxLines = 1)
        Icon(
            imageVector = Icons.Filled.Circle,
            contentDescription = null,
            modifier = Modifier.padding(horizontal = 6.dp).size(6.dp),
        )
        content(Modifier.weight(1f))
    }
}

@Composable
private fun BorderedContainer(
    widthFraction: Float? = 0.4f,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder(),
        modifier = if (widthFraction == null) {
            modifier
        } else {
            modifier.widthFractionAtLeastContent(widthFraction)
        },
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            content = content,
        )
    }
}
