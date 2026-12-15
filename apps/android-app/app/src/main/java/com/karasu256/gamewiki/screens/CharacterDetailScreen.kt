package com.karasu256.gamewiki.screens

import android.content.Context
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.karasu256.gamewiki.components.ui.CharacterPanel
import com.karasu256.gamewiki.components.ui.CharacterThumbnail
import com.karasu256.gamewiki.components.ui.DetailTopBar
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.data.Character
import com.karasu256.gamewiki.data.CharacterDraft
import com.karasu256.gamewiki.data.copyBySerialization
import com.karasu256.gamewiki.images.ImageRepository
import com.karasu256.gamewiki.navigation.rememberFadeOverlay
import com.karasu256.gamewiki.navigation.rememberScreenViewModelStoreOwner
import com.karasu256.gamewiki.repository.FavoriteRepository

@Composable
fun CharacterDetailScreen(
    character: Character,
    attribute: Attribute?,
    onClose: () -> Unit,
    onEdit: (CharacterDraft) -> Unit,
    edited: CharacterDraft?,
    modifier: Modifier = Modifier,
    context: Context = LocalContext.current,
    viewModelStoreOwner: ViewModelStoreOwner = rememberScreenViewModelStoreOwner(),
    viewModel: CharacterDetailViewModel = viewModel(
        viewModelStoreOwner = viewModelStoreOwner,
        factory = viewModelFactory {
            initializer {
                CharacterDetailViewModel(
                    character,
                    attribute,
                    FavoriteRepository.of(context),
                )
            }
        },
    ),
    statusViewModel: CharacterStatusViewModel = viewModel(
        viewModelStoreOwner = viewModelStoreOwner,
        factory = viewModelFactory { initializer { CharacterStatusViewModel() } },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val statusState by statusViewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.character.status) {
        statusViewModel.setStatus(state.character.status, atMaxLevel = state.isMaxLevel)
    }
    LaunchedEffect(state.isMaxLevel) { statusViewModel.setMaxLevel(state.isMaxLevel) }
    LaunchedEffect(edited) { edited?.let(viewModel::applyEdited) }
    val imageLoader = ImageRepository.loader(context)
    val overlay = rememberFadeOverlay(onClose)

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlay.alpha }
            .pointerInput(Unit) { detectTapGestures { if (!overlay.closing) overlay.close() } },
        topBar = {
            DetailTopBar(
                hiddenFraction = { overlay.hiddenFraction },
                title = state.character.name ?: state.character.externalId,
                onBack = overlay::close,
                favorite = state.isFavorite,
                onToggleFavorite = viewModel::toggleFavorite,
            )
        },
    ) { contentPadding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val viewportHeight = maxHeight
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .height(viewportHeight)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CharacterThumbnail(
                        url = state.character.thumbnailUrl,
                        contentDescription = state.character.name,
                        imageLoader = imageLoader,
                        offsetX = state.character.thumbnailOffsetX.toFloat(),
                        offsetY = state.character.thumbnailOffsetY.toFloat(),
                        scale = state.character.thumbnailScale.toFloat(),
                    )
                }
                CharacterPanel(
                    character = state.character,
                    attribute = state.attribute,
                    status = statusState,
                    rarityColor = state.rarityColor,
                    levelSlot = state.levelSlot,
                    skillCategories = state.skillCategories,
                    specialGauge = state.character.specialGauge,
                    maxLevel = state.maxLevel,
                    isMaxLevel = state.isMaxLevel,
                    onReload = viewModel::toggleLevel,
                    onEdit = {
                        onEdit(
                            CharacterDraft(
                                character = state.character,
                                attribute = state.attribute,
                                minLevel = state.minLevel,
                                maxLevel = state.maxLevel,
                                defaultMaxLevel = state.defaultMaxLevel,
                                atMaxLevel = state.isMaxLevel,
                                rarityArgb = state.rarityColor?.toArgb(),
                            ).copyBySerialization(),
                        )
                    },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}
