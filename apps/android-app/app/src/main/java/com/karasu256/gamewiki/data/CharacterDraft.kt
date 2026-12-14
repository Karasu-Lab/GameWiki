package com.karasu256.gamewiki.data

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream

data class CharacterDraft(
    val character: Character,
    val attribute: Attribute?,
    val minLevel: Int,
    val maxLevel: Int,
    val defaultMaxLevel: Int,
    val atMaxLevel: Boolean,
    val rarityArgb: Int?,
) : java.io.Serializable

@Suppress("UNCHECKED_CAST")
fun <T : java.io.Serializable> T.copyBySerialization(): T {
    val bytes = ByteArrayOutputStream().also { output ->
        ObjectOutputStream(output).use { it.writeObject(this) }
    }.toByteArray()
    return ObjectInputStream(ByteArrayInputStream(bytes)).use { it.readObject() as T }
}
