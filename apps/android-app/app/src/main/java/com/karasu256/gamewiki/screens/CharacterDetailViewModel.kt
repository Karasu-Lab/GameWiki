package com.karasu256.gamewiki.screens

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karasu256.gamewiki.components.ui.SlotNumberController
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.data.Character
import com.karasu256.gamewiki.data.CharacterDraft
import com.karasu256.gamewiki.data.SkillCategories
import com.karasu256.gamewiki.repository.AttributeRepository
import com.karasu256.gamewiki.repository.CharacterRepository
import com.karasu256.gamewiki.repository.FavoriteRepository
import com.karasu256.gamewiki.repository.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
    val rarityColor: Color? = null,
    val levelSlot: SlotNumberController? = null,
    val skillCategories: SkillCategories = SkillCategories(),
) {
    val isMaxLevel: Boolean get() = defaultMaxLevel in (minLevel + 1)..level
    val isMinLevel: Boolean get() = level <= minLevel
}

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
            val fetched = runCatching { repository.getCharacter(current.id) }.getOrNull()
            _uiState.update {
                it.copy(
                    character = fetched ?: it.character,
                    level = game?.minCharacterLevel ?: it.level,
                    minLevel = game?.minCharacterLevel ?: it.minLevel,
                    maxLevel = game?.maxCharacterLevel ?: it.maxLevel,
                    defaultMaxLevel = game?.defaultMaxCharacterLevel ?: it.defaultMaxLevel,
                    levelCaps = game?.characterLevelCaps ?: it.levelCaps,
                    rarityColor = game?.rarityColor(it.character.rarity),
                    skillCategories = game?.skillCategories ?: it.skillCategories,
                    levelSlot = game?.let { g ->
                        SlotNumberController(g.minCharacterLevel, g.defaultMaxCharacterLevel)
                    },
                )
            }
        }
    }

    fun toggleLevel() {
        val levelSlot = _uiState.value.levelSlot ?: return
        val toMax = _uiState.value.isMinLevel
        _uiState.update { it.copy(level = if (toMax) it.defaultMaxLevel else it.minLevel) }
        if (toMax) levelSlot.toAfter() else levelSlot.toBefore()
    }

    fun applyEdited(draft: CharacterDraft) {
        val toMax = draft.atMaxLevel
        _uiState.update {
            it.copy(
                character = draft.character,
                level = if (toMax) it.defaultMaxLevel else it.minLevel,
            )
        }
        _uiState.value.levelSlot?.let { if (toMax) it.toAfter() else it.toBefore() }
    }

    fun toggleFavorite() = favoriteRepository.toggle(_uiState.value.character.id)

    fun refresh() {
        if (_uiState.value.isRefreshing) return

        _uiState.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            try {
                attributeRepository.clearCache()
                val character =
                    repository.getCharacter(_uiState.value.character.id, forceRefresh = true)
                val attribute = attributeRepository.getAttributes(character.game)
                    .firstOrNull { it.id == character.attributeId }
                _uiState.update { it.copy(character = character, attribute = attribute) }
            } finally {
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }
}
