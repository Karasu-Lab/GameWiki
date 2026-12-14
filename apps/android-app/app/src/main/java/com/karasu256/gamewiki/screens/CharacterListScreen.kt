package com.karasu256.gamewiki.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.karasu256.gamewiki.components.ui.CharacterIcon
import com.karasu256.gamewiki.navigation.DetailController
import com.karasu256.gamewiki.navigation.ScreenWrapper
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@Destination<RootGraph>(start = true, wrappers = [ScreenWrapper::class])
@Composable
fun CharacterListScreen(
    detailController: DetailController,
    modifier: Modifier = Modifier,
    viewModel: CharacterListViewModel = viewModel(),
    itemDelay: Duration = 0.5.milliseconds,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val gridState = rememberLazyGridState()
    val shown = remember(state.selectedGame) { mutableSetOf<String>() }
    val revealQueue = remember(itemDelay, state.selectedGame) { RevealQueue(itemDelay) }

    LoadMoreEffect(
        gridState = gridState,
        itemCount = state.characters.size,
        onLoadMore = viewModel::loadNextPage,
    )

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = viewModel::refresh,
        modifier = modifier.fillMaxSize(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.games, key = { it.id }) { game ->
                    val selected = state.selectedGame == game.id
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.selectGame(if (selected) null else game.id) },
                        label = { Text(game.abbreviation ?: game.id) },
                    )
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 56.dp),
                state = gridState,
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(state.characters, key = { it.id }) { character ->
                    val attribute = state.attributes[character.attributeId]
                    DelayedItem(
                        id = character.id,
                        resetKey = state.selectedGame,
                        queue = revealQueue,
                        shown = shown,
                        modifier = Modifier.animateItem(),
                    ) {
                        CharacterIcon(
                            character = character,
                            attribute = attribute,
                            backgroundColor = state.games
                                .firstOrNull { it.id == character.game }
                                ?.rarityColor(character.rarity),
                            onLongClick = { detailController.open(character, attribute) },
                        )
                    }
                }
            }
        }
    }
}

private class RevealQueue(private val interval: Duration) {
    private val mutex = Mutex()

    suspend fun awaitTurn() = mutex.withLock { delay(interval) }
}

@Composable
private fun DelayedItem(
    id: String,
    resetKey: Any?,
    queue: RevealQueue,
    shown: MutableSet<String>,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var visible by remember(id, resetKey) { mutableStateOf(id in shown) }
    LaunchedEffect(id, resetKey) {
        if (!visible) {
            queue.awaitTurn()
            shown += id
            visible = true
        }
    }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "itemAlpha",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .graphicsLayer { this.alpha = alpha },
    ) {
        if (visible) content()
    }
}

@Composable
private fun LoadMoreEffect(
    gridState: LazyGridState,
    itemCount: Int,
    onLoadMore: () -> Unit,
) {
    LaunchedEffect(gridState, itemCount) {
        snapshotFlow {
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            lastVisible >= itemCount - 4
        }
            .distinctUntilChanged()
            .collect { nearEnd -> if (nearEnd) onLoadMore() }
    }
}
