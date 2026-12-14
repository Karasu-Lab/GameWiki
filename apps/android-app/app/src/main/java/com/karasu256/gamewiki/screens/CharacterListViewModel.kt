package com.karasu256.gamewiki.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.data.Character
import com.karasu256.gamewiki.repository.AttributeRepository
import com.karasu256.gamewiki.repository.CharacterRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CharacterListUiState(
    val characters: List<Character> = emptyList(),
    val isLoading: Boolean = false,
    val endReached: Boolean = false,
    val attributes: Map<String, Attribute> = emptyMap(),
)

class CharacterListViewModel(
    private val repository: CharacterRepository = CharacterRepository,
    private val attributeRepository: AttributeRepository = AttributeRepository,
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
                val result = repository.getCharacters(page = nextPage, pageSize = 10)
                val attributes = result.items
                    .map { it.game }
                    .distinct()
                    .flatMap { attributeRepository.getAttributes(it) }
                    .associateBy { it.id }
                nextPage++
                _uiState.update {
                    it.copy(
                        characters = it.characters + result.items,
                        endReached = result.items.isEmpty(),
                        attributes = it.attributes + attributes,
                    )
                }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
