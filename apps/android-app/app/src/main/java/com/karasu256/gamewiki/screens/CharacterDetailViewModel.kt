package com.karasu256.gamewiki.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.data.Character
import com.karasu256.gamewiki.components.ui.SlotNumberController
import com.karasu256.gamewiki.data.StatValue
import com.karasu256.gamewiki.repository.AttributeRepository
import com.karasu256.gamewiki.repository.CharacterRepository
import com.karasu256.gamewiki.repository.FavoriteRepository
import com.karasu256.gamewiki.repository.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class CharacterDetailUiState(
    val character: Character,
    val attribute: Attribute?,
    val isRefreshing: Boolean = false,
    val isFavorite: Boolean = false,
    val level: Int = 1,
    val minLevel: Int = 1,
    val maxLevel: Int = 1,
    val defaultMaxLevel: Int = 1,
    val levelCaps: List<Int> = emptyList(),
    val hpSlot: SlotNumberController? = null,
    val attackSlot: SlotNumberController? = null,
    val levelSlot: SlotNumberController? = null,
) {
    val isMaxLevel: Boolean get() = level >= defaultMaxLevel
    val isMinLevel: Boolean get() = level <= minLevel
}

private fun StatValue.toSlot(atMaxLevel: Boolean) = SlotNumberController(
    before = this.atMinLevel.roundToInt(),
    after = this.atMaxLevel.roundToInt(),
    atAfter = atMaxLevel,
)

class CharacterDetailViewModel(
    character: Character,
    attribute: Attribute?,
    private val favoriteRepository: FavoriteRepository,
    private val repository: CharacterRepository = CharacterRepository,
    private val attributeRepository: AttributeRepository = AttributeRepository,
    private val gameRepository: GameRepository = GameRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CharacterDetailUiState(character, attribute))
    val uiState: StateFlow<CharacterDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            favoriteRepository.favorites.collect { ids ->
                _uiState.update { it.copy(isFavorite = it.character.id in ids) }
            }
        }
        viewModelScope.launch {
            val current = _uiState.value.character
            val game = runCatching { gameRepository.getGames() }.getOrNull()
                ?.firstOrNull { it.id == current.game }
            val status = runCatching { repository.getCharacter(current.id) }.getOrNull()?.status
            _uiState.update {
                it.copy(
                    character = it.character.copy(status = status),
                    level = game?.minCharacterLevel ?: it.level,
                    minLevel = game?.minCharacterLevel ?: it.minLevel,
                    maxLevel = game?.maxCharacterLevel ?: it.maxLevel,
                    defaultMaxLevel = game?.defaultMaxCharacterLevel ?: it.defaultMaxLevel,
                    levelCaps = game?.characterLevelCaps ?: it.levelCaps,
                    hpSlot = status?.hp?.toSlot(atMaxLevel = false),
                    attackSlot = status?.attack?.toSlot(atMaxLevel = false),
                    levelSlot = game?.let { g ->
                        SlotNumberController(g.minCharacterLevel, g.defaultMaxCharacterLevel)
                    },
                )
            }
        }
    }

    fun toggleLevel() {
        val toMax = _uiState.value.isMinLevel
        _uiState.update { it.copy(level = if (toMax) it.defaultMaxLevel else it.minLevel) }
        listOfNotNull(_uiState.value.hpSlot, _uiState.value.attackSlot, _uiState.value.levelSlot)
            .forEach { if (toMax) it.toAfter() else it.toBefore() }
    }

    fun toggleFavorite() = favoriteRepository.toggle(_uiState.value.character.id)

    fun refresh() {
        if (_uiState.value.isRefreshing) return

        _uiState.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            try {
                attributeRepository.clearCache()
                val character = repository.getCharacter(_uiState.value.character.id, forceRefresh = true)
                val attribute = attributeRepository.getAttributes(character.game)
                    .firstOrNull { it.id == character.attributeId }
                _uiState.update {
                    it.copy(
                        character = character,
                        attribute = attribute,
                        hpSlot = character.status?.hp?.toSlot(it.isMaxLevel),
                        attackSlot = character.status?.attack?.toSlot(it.isMaxLevel),
                    )
                }
            } finally {
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }
}
