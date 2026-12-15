package com.karasu256.gamewiki.components.ui

import androidx.compose.runtime.compositionLocalOf

data class RichTextSubjects(
    val characterName: String? = null,
    val gaugeName: String? = null,
)

val LocalRichTextSubjects = compositionLocalOf { RichTextSubjects() }
