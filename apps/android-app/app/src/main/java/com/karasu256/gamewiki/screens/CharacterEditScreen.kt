package com.karasu256.gamewiki.screens

import android.content.Context
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.karasu256.gamewiki.R
import com.karasu256.gamewiki.components.ui.AttributeBar
import com.karasu256.gamewiki.components.ui.AttributeInserter
import com.karasu256.gamewiki.components.ui.BottomSheet
import com.karasu256.gamewiki.components.ui.CharacterPanel
import com.karasu256.gamewiki.components.ui.CharacterThumbnail
import com.karasu256.gamewiki.components.ui.DetailTopBar
import com.karasu256.gamewiki.components.ui.EditableText
import com.karasu256.gamewiki.components.ui.EditableValue
import com.karasu256.gamewiki.components.ui.LocalAttributeInserter
import com.karasu256.gamewiki.components.ui.LocalHitAreaTap
import com.karasu256.gamewiki.components.ui.LocalReactionResolver
import com.karasu256.gamewiki.components.ui.PanelEdit
import com.karasu256.gamewiki.components.ui.ReactionToggles
import com.karasu256.gamewiki.components.ui.SkillEdit
import com.karasu256.gamewiki.components.ui.SpecialGaugeEdit
import com.karasu256.gamewiki.data.CharacterDraft
import com.karasu256.gamewiki.images.ImageRepository
import com.karasu256.gamewiki.navigation.rememberFadeOverlay
import com.karasu256.gamewiki.navigation.rememberScreenViewModelStoreOwner

@Composable
fun CharacterEditScreen(
    draft: CharacterDraft,
    onSaved: (result: CharacterDraft) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    context: Context = LocalContext.current,
    viewModelStoreOwner: ViewModelStoreOwner = rememberScreenViewModelStoreOwner(),
    viewModel: CharacterEditViewModel = viewModel(
        viewModelStoreOwner = viewModelStoreOwner,
        factory = viewModelFactory { initializer { CharacterEditViewModel(draft) } },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val imageLoader = ImageRepository.loader(context)
    val overlay = rememberFadeOverlay(onClose)
    val focusManager = LocalFocusManager.current
    val inserter = remember { AttributeInserter() }
    var settingsOpen by remember { mutableStateOf(false) }

    CompositionLocalProvider(
        LocalHitAreaTap provides { focusManager.clearFocus() },
        LocalAttributeInserter provides inserter,
        LocalReactionResolver provides viewModel::resolveReactions,
    ) {
        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .graphicsLayer { alpha = overlay.alpha }
                .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } },
            topBar = {
                DetailTopBar(
                    hiddenFraction = { overlay.hiddenFraction },
                    title = state.name,
                    onBack = overlay::close,
                    favorite = false,
                    onToggleFavorite = {},
                    onTitleChange = viewModel::setName,
                    showFavorite = false,
                )
            },
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                CharacterThumbnail(
                    url = draft.character.thumbnailUrl,
                    contentDescription = state.name,
                    imageLoader = imageLoader,
                    offsetX = state.offsetX.toFloat(),
                    offsetY = state.offsetY.toFloat(),
                    scale = state.scale.toFloat(),
                    onTransform = viewModel::transform,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .imePadding()
                ) {
                    CharacterPanel(
                        modifier = Modifier.weight(1f, fill = false),
                        character = draft.character,
                        attribute = draft.attribute,
                        rarityColor = draft.rarityArgb?.let { Color(it) },
                        levelSlot = state.levelSlot,
                        skillCategories = state.skillCategories,
                        characterName = state.name,
                        maxLevel = draft.maxLevel,
                        isMaxLevel = state.isMaxLevel,
                        onReload = viewModel::toggleLevel,
                        onSettings = if (state.reactions != null && state.reactionDamageTypes.isNotEmpty()) {
                            { settingsOpen = !settingsOpen }
                        } else {
                            null
                        },
                        onEdit = {
                            viewModel.confirm { result ->
                                onSaved(result)
                                overlay.close()
                            }
                        },
                        edit = PanelEdit(
                            hp = state.hp?.let {
                                EditableValue(
                                    it, state.isMaxLevel, viewModel::setHp
                                )
                            },
                            attack = state.attack?.let {
                                EditableValue(it, state.isMaxLevel, viewModel::setAttack)
                            },
                            skill = SkillEdit(
                                name = EditableText(state.skillName, viewModel::setSkillName),
                                description = EditableText(
                                    state.skillDescription,
                                    viewModel::setSkillDescription,
                                ),
                            ),
                            upperSkill = SkillEdit(
                                name = EditableText(
                                    state.upperSkillName, viewModel::setUpperSkillName
                                ),
                                description = EditableText(
                                    state.upperSkillDescription,
                                    viewModel::setUpperSkillDescription,
                                ),
                            ),
                            specialGauge = SpecialGaugeEdit(
                                name = EditableText(state.gaugeName, viewModel::setGaugeName),
                                description = EditableText(
                                    state.gaugeDescription,
                                    viewModel::setGaugeDescription,
                                ),
                            ),
                        ),
                    )
                    AttributeBar(
                        gameId = draft.character.game,
                        attributes = state.attributes,
                        inserter = inserter,
                        damageTypes = state.damageTypes,
                        stats = state.stats,
                        characterName = state.name,
                        gaugeLabel = state.gaugeName.ifBlank { stringResource(R.string.special_gauge) },
                        supportsReactions = state.reactionDamageTypes.isNotEmpty(),
                        resolveReactions = viewModel::resolveReactions,
                    )
                }
                BottomSheet(
                    visible = settingsOpen && state.reactions != null,
                    onDismiss = { settingsOpen = false },
                ) {
                    ReactionToggles(
                        reactionIds = state.reactionDamageTypes,
                        enabled = state.reactions.orEmpty(),
                        onToggleAll = viewModel::setAllReactions,
                        onToggle = viewModel::setReaction,
                    )
                }
            }
        }
    }
}
