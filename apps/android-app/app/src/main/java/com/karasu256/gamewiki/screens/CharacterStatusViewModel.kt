package com.karasu256.gamewiki.screens

import androidx.lifecycle.ViewModel
import com.karasu256.gamewiki.components.ui.SlotNumberController
import com.karasu256.gamewiki.data.CharacterStatus
import com.karasu256.gamewiki.data.StatValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.roundToInt

data class StatSlot(
    val slot: SlotNumberController,
    val diff: Int,
)

data class CharacterStatusUiState(
    val hp: StatSlot? = null,
    val attack: StatSlot? = null,
)

private fun StatValue.toStatSlot(atMaxLevel: Boolean): StatSlot {
    val before = atMinLevel.roundToInt()
    val after = this.atMaxLevel.roundToInt()
    return StatSlot(
        slot = SlotNumberController(before = before, after = after, atAfter = atMaxLevel),
        diff = after - before,
    )
}

class CharacterStatusViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CharacterStatusUiState())
    val uiState: StateFlow<CharacterStatusUiState> = _uiState.asStateFlow()

    fun setStatus(status: CharacterStatus?, atMaxLevel: Boolean) {
        _uiState.update {
            it.copy(
                hp = status?.hp?.toStatSlot(atMaxLevel),
                attack = status?.attack?.toStatSlot(atMaxLevel),
            )
        }
    }

    fun setMaxLevel(atMaxLevel: Boolean) {
        val state = _uiState.value
        listOfNotNull(state.hp, state.attack).forEach {
            if (atMaxLevel) it.slot.toAfter() else it.slot.toBefore()
        }
    }
}
