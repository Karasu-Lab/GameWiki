package com.karasu256.gamewiki.navigation

import androidx.annotation.StringRes
import com.karasu256.gamewiki.R
import com.ramcosta.composedestinations.generated.destinations.CharacterListScreenDestination
import com.ramcosta.composedestinations.spec.DestinationSpec

@get:StringRes
val DestinationSpec?.titleRes: Int
    get() = when (this) {
        CharacterListScreenDestination -> R.string.app_name
        else -> R.string.app_name
    }
