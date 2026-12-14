package com.karasu256.gamewiki.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karasu256.gamewiki.api.GameWikiApi
import com.karasu256.gamewiki.data.Character
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CharacterListUiState(
    val characters: List<Character> = emptyList(),
    val isLoading: Boolean = false,
    val endReached: Boolean = false,
)

class CharacterListViewModel(
    private val api: GameWikiApi = GameWikiApi(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(CharacterListUiState())
    val uiState: StateFlow<CharacterListUiState> = _uiState.asStateFlow()

    private var nextPage = 1

    init {
        loadNextPage()
    }

    fun loadNextPage() {
        val current = _uiState.value
        if (current.isLoading || current.endReached) return

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val result = api.getCharacters(page = nextPage, pageSize = 10)
                nextPage++
                _uiState.update {
                    it.copy(
                        characters = it.characters + result.items,
                        endReached = result.items.isEmpty(),
                    )
                }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
