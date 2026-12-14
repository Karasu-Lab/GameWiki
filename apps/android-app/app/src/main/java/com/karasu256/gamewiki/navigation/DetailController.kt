package com.karasu256.gamewiki.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.data.Character
import com.karasu256.gamewiki.data.CharacterDraft

data class DetailSelection(
    val character: Character,
    val attribute: Attribute?,
)

class DetailController {
    var selection by mutableStateOf<DetailSelection?>(null)
        private set

    var editing by mutableStateOf<CharacterDraft?>(null)
        private set

    var edited by mutableStateOf<CharacterDraft?>(null)
        private set

    fun open(character: Character, attribute: Attribute?) {
        selection = DetailSelection(character, attribute)
    }

    fun close() {
        selection = null
        edited = null
    }

    fun edit(draft: CharacterDraft) {
        editing = draft
    }

    fun closeEdit() {
        editing = null
    }

    fun saved(result: CharacterDraft) {
        edited = result
    }
}
