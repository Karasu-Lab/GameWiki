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

data class CharacterDetailUiState(
    val character: Character,
    val attribute: Attribute?,
    val isRefreshing: Boolean = false,
)

class CharacterDetailViewModel(
    character: Character,
    attribute: Attribute?,
    private val repository: CharacterRepository = CharacterRepository,
    private val attributeRepository: AttributeRepository = AttributeRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CharacterDetailUiState(character, attribute))
    val uiState: StateFlow<CharacterDetailUiState> = _uiState.asStateFlow()

    fun refresh() {
        if (_uiState.value.isRefreshing) return

        _uiState.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            try {
                attributeRepository.clearCache()
                val character = repository.getCharacter(_uiState.value.character.id, forceRefresh = true)
                val attribute = attributeRepository.getAttributes(character.game)
                    .firstOrNull { it.id == character.attributeId }
                _uiState.update { it.copy(character = character, attribute = attribute) }
            } finally {
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }
}
