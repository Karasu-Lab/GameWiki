package com.karasu256.gamewiki.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.karasu256.gamewiki.components.ui.CharacterIcon
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.data.Character
import com.karasu256.gamewiki.images.ImageRepository
import com.karasu256.gamewiki.navigation.ScreenWrapper
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph

@Destination<RootGraph>(wrappers = [ScreenWrapper::class])
@Composable
fun CharacterDetailScreen(
    character: Character,
    attribute: Attribute?,
    modifier: Modifier = Modifier,
    viewModel: CharacterDetailViewModel = viewModel(
        factory = viewModelFactory {
            initializer { CharacterDetailViewModel(character, attribute) }
        },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val imageLoader = ImageRepository.loader(LocalContext.current)

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = viewModel::refresh,
        modifier = modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CharacterIcon(
                    character = state.character,
                    attribute = state.attribute,
                    modifier = Modifier.size(72.dp),
                )
                Text(
                    text = state.character.name ?: state.character.externalId,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f, fill = false),
                )
                state.attribute?.name?.let {
                    Box {
                        Text(text = it, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}
