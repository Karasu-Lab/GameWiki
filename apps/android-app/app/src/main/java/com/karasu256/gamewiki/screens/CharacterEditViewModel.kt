package com.karasu256.gamewiki.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karasu256.gamewiki.components.ui.SlotNumberController
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.data.Character
import com.karasu256.gamewiki.data.CharacterDraft
import com.karasu256.gamewiki.data.CharacterStatus
import com.karasu256.gamewiki.data.CharacterUpdate
import com.karasu256.gamewiki.data.SkillCategories
import com.karasu256.gamewiki.data.SkillUpdate
import com.karasu256.gamewiki.data.SpecialGaugeUpdate
import com.karasu256.gamewiki.data.StatValue
import com.karasu256.gamewiki.data.StatValueUpdate
import com.karasu256.gamewiki.data.StatusUpdate
import com.karasu256.gamewiki.data.ThumbnailUpdate
import com.karasu256.gamewiki.data.copyBySerialization
import com.karasu256.gamewiki.repository.AttributeRepository
import com.karasu256.gamewiki.repository.CharacterRepository
import com.karasu256.gamewiki.repository.GameRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class CharacterEditUiState(
    val name: String,
    val skillName: String,
    val skillDescription: String,
    val upperSkillName: String,
    val upperSkillDescription: String,
    val gaugeName: String,
    val gaugeDescription: String,
    val reactions: List<String>?,
    val status: CharacterStatus?,
    val isMaxLevel: Boolean,
    val offsetX: Double,
    val offsetY: Double,
    val scale: Double,
    val levelSlot: SlotNumberController,
    val isSaving: Boolean = false,
    val attributes: List<Attribute> = emptyList(),
    val damageTypes: List<String> = emptyList(),
    val reactionDamageTypes: List<String> = emptyList(),
    val skillCategories: SkillCategories = SkillCategories(),
    val stats: List<String> = emptyList(),
) {
    val hp: Int? get() = status?.hp?.valueAt(isMaxLevel)
    val attack: Int? get() = status?.attack?.valueAt(isMaxLevel)
}

private fun StatValue.valueAt(atMaxLevel: Boolean): Int =
    (if (atMaxLevel) this.atMaxLevel else atMinLevel).roundToInt()

private fun StatValue.with(atMaxLevel: Boolean, value: Int): StatValue =
    if (atMaxLevel) copy(atMaxLevel = value.toDouble()) else copy(atMinLevel = value.toDouble())

class CharacterEditViewModel(
    private val draft: CharacterDraft,
    private val repository: CharacterRepository = CharacterRepository,
    private val attributeRepository: AttributeRepository = AttributeRepository,
    private val gameRepository: GameRepository = GameRepository,
) : ViewModel() {
    private val original = draft.character
    private val originalName = original.name ?: original.externalId

    private val _uiState = MutableStateFlow(
        CharacterEditUiState(
            name = originalName,
            skillName = original.skillName.orEmpty(),
            skillDescription = original.skillDescription.orEmpty(),
            upperSkillName = original.upperSkillName.orEmpty(),
            upperSkillDescription = original.upperSkillDescription.orEmpty(),
            gaugeName = original.specialGauge?.name.orEmpty(),
            gaugeDescription = original.specialGauge?.description.orEmpty(),
            reactions = original.reactions,
            status = original.status,
            isMaxLevel = draft.atMaxLevel,
            offsetX = original.thumbnailOffsetX,
            offsetY = original.thumbnailOffsetY,
            scale = original.thumbnailScale,
            levelSlot = SlotNumberController(
                before = draft.minLevel,
                after = draft.defaultMaxLevel,
                atAfter = draft.atMaxLevel,
            ),
        ),
    )
    val uiState: StateFlow<CharacterEditUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching { attributeRepository.getAttributes(original.game) }.onSuccess { attributes ->
                    _uiState.update {
                        it.copy(
                            attributes = attributes
                        )
                    }
                }
        }
        viewModelScope.launch {
            runCatching { gameRepository.getGames() }.getOrNull()
                ?.firstOrNull { it.id == original.game }?.let { game ->
                    _uiState.update {
                        it.copy(
                            damageTypes = game.damageTypes,
                            reactionDamageTypes = game.reactionDamageTypes,
                            skillCategories = game.skillCategories,
                            stats = game.stats.map { stat -> stat.id },
                        )
                    }
                }
        }
    }

    fun setReaction(richTextId: String, enabled: Boolean) = _uiState.update { state ->
        state.copy(
            reactions = state.reactions?.let { current ->
                if (enabled) (current - richTextId) + richTextId else current - richTextId
            },
        )
    }

    fun setAllReactions(enabled: Boolean) = _uiState.update { state ->
        state.copy(reactions = state.reactions?.let { if (enabled) state.reactionDamageTypes else emptyList() })
    }

    suspend fun resolveReactions(attributeIds: List<String>): List<String> =
        runCatching { gameRepository.getReactions(original.game, attributeIds) }.getOrDefault(
                emptyList()
            ).filter { it.ability == null || it.ability in _uiState.value.reactions.orEmpty() }
            .map { it.richTextId }

    fun setName(name: String) = _uiState.update { it.copy(name = name) }

    fun setSkillName(value: String) = _uiState.update { it.copy(skillName = value) }

    fun setSkillDescription(value: String) = _uiState.update { it.copy(skillDescription = value) }

    fun setUpperSkillName(value: String) = _uiState.update { it.copy(upperSkillName = value) }

    fun setUpperSkillDescription(value: String) =
        _uiState.update { it.copy(upperSkillDescription = value) }

    fun setGaugeName(value: String) = _uiState.update { it.copy(gaugeName = value) }

    fun setGaugeDescription(value: String) = _uiState.update { it.copy(gaugeDescription = value) }

    fun setHp(value: Int) = _uiState.update { state ->
        state.copy(status = state.status?.let { it.copy(hp = it.hp.with(state.isMaxLevel, value)) })
    }

    fun setAttack(value: Int) = _uiState.update { state ->
        state.copy(status = state.status?.let {
            it.copy(
                attack = it.attack.with(
                    state.isMaxLevel, value
                )
            )
        })
    }

    fun toggleLevel() {
        val toMax = !_uiState.value.isMaxLevel
        _uiState.update { it.copy(isMaxLevel = toMax) }
        _uiState.value.levelSlot.let { if (toMax) it.toAfter() else it.toBefore() }
    }

    fun transform(panX: Float, panY: Float, zoom: Float) {
        _uiState.update {
            it.copy(
                offsetX = it.offsetX + panX,
                offsetY = it.offsetY + panY,
                scale = (it.scale * zoom).coerceIn(MIN_SCALE, MAX_SCALE),
            )
        }
    }

    fun confirm(onSaved: (CharacterDraft) -> Unit) {
        val state = _uiState.value
        if (state.isSaving) return

        val update = differenceFrom(state)
        if (update.isEmpty) {
            onSaved(resultOf(original, state))
            return
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                val updated = repository.updateCharacter(original.id, update)
                onSaved(resultOf(updated, state))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    private fun resultOf(character: Character, state: CharacterEditUiState): CharacterDraft =
        draft.copy(character = character, atMaxLevel = state.isMaxLevel).copyBySerialization()

    private fun differenceFrom(state: CharacterEditUiState): CharacterUpdate {
        val thumbnail = ThumbnailUpdate(
            offsetX = state.offsetX.takeIf { it != original.thumbnailOffsetX },
            offsetY = state.offsetY.takeIf { it != original.thumbnailOffsetY },
            scale = state.scale.takeIf { it != original.thumbnailScale },
        )
        val status = StatusUpdate(
            hp = statDifference(original.status?.hp, state.status?.hp),
            attack = statDifference(original.status?.attack, state.status?.attack),
        )
        return CharacterUpdate(
            name = state.name.trim().takeIf { it.isNotEmpty() && it != originalName },
            reactions = state.reactions?.takeIf {
                it.toSet() != original.reactions.orEmpty().toSet()
            },
            skill = SkillUpdate(
                name = state.skillName.takeIf { it != original.skillName.orEmpty() },
                description = state.skillDescription.takeIf { it != original.skillDescription.orEmpty() },
            ).takeUnless { it.isEmpty },
            upperSkill = SkillUpdate(
                name = state.upperSkillName.takeIf { it != original.upperSkillName.orEmpty() },
                description = state.upperSkillDescription.takeIf { it != original.upperSkillDescription.orEmpty() },
            ).takeUnless { it.isEmpty },
            specialGauge = SpecialGaugeUpdate(
                name = state.gaugeName.takeIf { it != original.specialGauge?.name.orEmpty() },
                description = state.gaugeDescription.takeIf { it != original.specialGauge?.description.orEmpty() },
            ).takeUnless { it.isEmpty },
            thumbnail = thumbnail.takeUnless { it.isEmpty },
            status = status.takeUnless { it.isEmpty },
        )
    }

    private fun statDifference(before: StatValue?, after: StatValue?): StatValueUpdate? {
        if (before == null || after == null) return null
        return StatValueUpdate(
            atMinLevel = after.atMinLevel.takeIf { it != before.atMinLevel },
            atMaxLevel = after.atMaxLevel.takeIf { it != before.atMaxLevel },
        ).takeUnless { it.isEmpty }
    }

    private companion object {
        const val MIN_SCALE = 0.5
        const val MAX_SCALE = 4.0
    }
}
