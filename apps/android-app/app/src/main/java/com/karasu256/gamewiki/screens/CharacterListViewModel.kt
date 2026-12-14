package com.karasu256.gamewiki.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.data.Character
import com.karasu256.gamewiki.data.Game
import com.karasu256.gamewiki.repository.AttributeRepository
import com.karasu256.gamewiki.repository.CharacterRepository
import com.karasu256.gamewiki.repository.GameRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class CharacterListUiState(
    val characters: List<Character> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val endReached: Boolean = false,
    val attributes: Map<String, Attribute> = emptyMap(),
    val games: List<Game> = emptyList(),
    val selectedGame: String? = null,
)

class CharacterListViewModel(
    private val repository: CharacterRepository = CharacterRepository,
    private val attributeRepository: AttributeRepository = AttributeRepository,
    private val gameRepository: GameRepository = GameRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CharacterListUiState())
    val uiState: StateFlow<CharacterListUiState> = _uiState.asStateFlow()

    private var nextPage = 1
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            val games = gameRepository.getGames()
            _uiState.update { it.copy(games = games) }
        }
        loadNextPage()
    }

    fun selectGame(game: String?) {
        if (_uiState.value.selectedGame == game) return

        loadJob?.cancel()
        nextPage = 1
        _uiState.update {
            it.copy(
                selectedGame = game,
                characters = emptyList(),
                isLoading = false,
                endReached = false,
            )
        }
        loadNextPage()
    }

    fun refresh() {
        loadJob?.cancel()
        gameRepository.clearCache()
        repository.clearCache()
        attributeRepository.clearCache()
        nextPage = 1
        _uiState.update { it.copy(isRefreshing = true, isLoading = false, endReached = false) }
        loadJob = viewModelScope.launch {
            try {
                val games = gameRepository.getGames()
                val (characters, attributes) = fetchPage(_uiState.value.selectedGame)
                nextPage++
                _uiState.update {
                    it.copy(
                        games = games,
                        characters = characters,
                        endReached = characters.isEmpty(),
                        attributes = attributes,
                    )
                }
            } finally {
                if (isActive) _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    fun loadNextPage() {
        val current = _uiState.value
        if (current.isLoading || current.isRefreshing || current.endReached) return

        _uiState.update { it.copy(isLoading = true) }
        loadJob = viewModelScope.launch {
            try {
                val (characters, attributes) = fetchPage(current.selectedGame)
                nextPage++
                _uiState.update {
                    it.copy(
                        characters = it.characters + characters,
                        endReached = characters.isEmpty(),
                        attributes = it.attributes + attributes,
                    )
                }
            } finally {
                if (isActive) _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private suspend fun fetchPage(game: String?): Pair<List<Character>, Map<String, Attribute>> {
        val characters = repository.getCharacters(game = game, page = nextPage, pageSize = 10).items
        val attributes = characters
            .map { it.game }
            .distinct()
            .flatMap { attributeRepository.getAttributes(it) }
            .associateBy { it.id }
        return characters to attributes
    }
}
