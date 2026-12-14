package com.karasu256.gamewiki.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.data.Character
import com.karasu256.gamewiki.data.Game
import com.karasu256.gamewiki.repository.AttributeRepository
import com.karasu256.gamewiki.repository.CharacterRepository
import com.karasu256.gamewiki.repository.GameRepository
import com.karasu256.gamewiki.repository.LocalCharacterStore
import com.karasu256.gamewiki.repository.StoredCharacters
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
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

class CharacterListViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CharacterRepository
    private val attributeRepository = AttributeRepository
    private val gameRepository = GameRepository
    private val store = LocalCharacterStore.of(application)

    private val _uiState = MutableStateFlow(CharacterListUiState())
    val uiState: StateFlow<CharacterListUiState> = _uiState.asStateFlow()

    private var nextPage = 1
    private var loadJob: Job? = null
    private val seenIds = mutableSetOf<String>()

    init {
        viewModelScope.launch {
            val games = gameRepository.getGames()
            _uiState.update { it.copy(games = games) }
        }
        viewModelScope.launch {
            repository.updates.collect { updated ->
                val local = updated.copy(status = null)
                _uiState.update { state ->
                    state.copy(
                        characters = state.characters.map { if (it.id == local.id) local else it },
                    )
                }
                store.replace(local)
            }
        }
        load(null)
    }

    fun selectGame(game: String?) {
        if (_uiState.value.selectedGame == game) return

        loadJob?.cancel()
        _uiState.update {
            it.copy(
                selectedGame = game,
                characters = emptyList(),
                isLoading = false,
                endReached = false,
            )
        }
        load(game)
    }

    fun refresh() {
        loadJob?.cancel()
        gameRepository.clearCache()
        repository.clearCache()
        attributeRepository.clearCache()
        nextPage = 1
        seenIds.clear()
        _uiState.update { it.copy(isRefreshing = true, isLoading = false, endReached = false) }
        loadJob = viewModelScope.launch {
            try {
                val games = gameRepository.getGames()
                _uiState.update { it.copy(games = games) }
                loadPages(_uiState.value.selectedGame, untilEnd = true)
            } finally {
                if (isActive) _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    fun loadNextPage() {
        val current = _uiState.value
        if (current.isLoading || current.isRefreshing || current.endReached) return

        _uiState.update { it.copy(isLoading = true) }
        loadJob = viewModelScope.launch { loadPages(current.selectedGame, untilEnd = false) }
    }

    private fun load(game: String?) {
        nextPage = 1
        seenIds.clear()
        _uiState.update { it.copy(isLoading = true) }
        loadJob = viewModelScope.launch {
            val stored = store.read(game)
            if (stored != null) {
                _uiState.update {
                    it.copy(
                        characters = stored.characters,
                        attributes = it.attributes + stored.attributes,
                    )
                }
            }
            loadPages(game, untilEnd = stored != null)
        }
    }

    private suspend fun loadPages(game: String?, untilEnd: Boolean) {
        _uiState.update { it.copy(isLoading = true) }
        try {
            do {
                val (page, attributes) = fetchPage(game)
                nextPage++
                seenIds += page.map { it.id }
                val end = page.isEmpty()
                _uiState.update { state ->
                    state.copy(
                        characters = merge(state.characters, page, finished = end),
                        endReached = end,
                        attributes = state.attributes + attributes,
                    )
                }
                persist(game)
            } while (untilEnd && !end)
        } finally {
            if (currentCoroutineContext().isActive) _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun merge(
        local: List<Character>,
        server: List<Character>,
        finished: Boolean,
    ): List<Character> {
        val serverById = server.associateBy { it.id }
        val localIds = local.mapTo(HashSet()) { it.id }
        val merged = local.map { character ->
            serverById[character.id]?.takeIf { it != character } ?: character
        } + server.filter { it.id !in localIds }
        if (!finished) return merged

        val order = seenIds.withIndex().associate { (index, id) -> id to index }
        return merged.filter { it.id in order }.sortedBy { order.getValue(it.id) }
    }

    private suspend fun persist(game: String?) {
        val state = _uiState.value
        store.write(game, StoredCharacters(state.characters, state.attributes))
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
