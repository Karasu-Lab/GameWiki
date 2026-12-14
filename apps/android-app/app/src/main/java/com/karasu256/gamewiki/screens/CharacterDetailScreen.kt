package com.karasu256.gamewiki.screens

import android.content.Context
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.karasu256.gamewiki.components.ui.CharacterPanel
import com.karasu256.gamewiki.components.ui.DetailTopBar
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.data.Character
import com.karasu256.gamewiki.images.ImageRepository
import com.karasu256.gamewiki.repository.FavoriteRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
private fun rememberScreenViewModelStoreOwner(): ViewModelStoreOwner {
    val owner = remember {
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
    }
    DisposableEffect(owner) { onDispose { owner.viewModelStore.clear() } }
    return owner
}

@Composable
fun CharacterDetailScreen(
    character: Character,
    attribute: Attribute?,
    onClose: () -> Unit,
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
    val imageLoader = ImageRepository.loader(context)
    val scope = rememberCoroutineScope()
    val entering = remember { Animatable(1f) }
    val leaving = remember { Animatable(0f) }
    var closing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { entering.animateTo(0f, tween(300)) }
    LaunchedEffect(closing) {
        if (closing) {
            leaving.animateTo(1f, tween(300))
            onClose()
        }
    }
    PredictiveBackHandler(enabled = !closing) { progress ->
        try {
            progress.collect { leaving.snapTo(it.progress) }
            closing = true
        } catch (cancelled: CancellationException) {
            scope.launch { leaving.animateTo(0f, tween(150)) }
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = (1f - entering.value) * (1f - leaving.value) }
            .pointerInput(Unit) { detectTapGestures { if (!closing) closing = true } },
        topBar = {
            DetailTopBar(
                hiddenFraction = { maxOf(entering.value, leaving.value) },
                title = state.character.name ?: state.character.externalId,
                onBack = { closing = true },
                favorite = state.isFavorite,
                onToggleFavorite = viewModel::toggleFavorite,
            )
        },
    ) {
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.fillMaxSize(),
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
                    AsyncImage(
                        model = state.character.thumbnailUrl,
                        imageLoader = imageLoader,
                        contentDescription = state.character.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp)),
                    )
                }
                CharacterPanel(
                    character = state.character,
                    attribute = state.attribute,
                    status = statusState,
                    rarityColor = state.rarityColor,
                    levelSlot = state.levelSlot,
                    maxLevel = state.maxLevel,
                    isMaxLevel = state.isMaxLevel,
                    onReload = viewModel::toggleLevel,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}
