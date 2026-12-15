package com.karasu256.gamewiki.components.ui

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import org.junit.Assert.assertEquals
import org.junit.Test

class RichTextBoundaryTest {
    private val fire = "<:attribute-:fire>"
    private val water = "<:attribute-:water>"
    private val plus = "<:combine-:plus>"

    private fun edit(old: String, oldCursor: Int, new: String, newCursor: Int): TextFieldValue =
        repairBrokenTokens(
            TextFieldValue(old, TextRange(oldCursor)),
            TextFieldValue(new, TextRange(newCursor)),
        )

    @Test
    fun backspaceOnStrayCharBeforeTokenKeepsToken() {
        val result = edit("<$fire", 1, fire, 0)
        assertEquals(fire, result.text)
        assertEquals(0, result.selection.start)
    }

    @Test
    fun deleteOnStrayCharAfterTokenKeepsToken() {
        val result = edit("$fire>", fire.length, fire, fire.length)
        assertEquals(fire, result.text)
    }

    @Test
    fun backspaceInsideTokenRemovesWholeToken() {
        val old = "a$fire"
        val result = edit(old, old.length, old.dropLast(1), old.length - 1)
        assertEquals("a", result.text)
        assertEquals(1, result.selection.start)
    }

    @Test
    fun backspaceBetweenAdjacentTokensRemovesOnlyThePrecedingToken() {
        val old = fire + water
        val result = edit(old, fire.length, old.removeRange(fire.length - 1, fire.length), fire.length - 1)
        assertEquals(water, result.text)
    }

    @Test
    fun backspaceOnTextBetweenIdenticalTokensKeepsBothTokens() {
        val old = "$fire-$fire"
        val result = edit(old, fire.length + 1, old.removeRange(fire.length, fire.length + 1), fire.length)
        assertEquals(fire + fire, result.text)
    }

    @Test
    fun insertWithCursorInsideTokenDoesNotSplitIt() {
        val old = TextFieldValue("$fire$water", TextRange(fire.length + 5))
        val result = insertToken(old, plus)
        assertEquals(fire + water + plus, result.text)
        assertEquals(fire.length + water.length + plus.length, result.selection.start)
    }

    @Test
    fun insertWithSelectionPartiallyCoveringTokenReplacesWholeToken() {
        val old = TextFieldValue("a$fire", TextRange(0, 5))
        val result = insertToken(old, plus)
        assertEquals(plus, result.text)
    }

    @Test
    fun insertAtTokenBoundaryKeepsBothTokens() {
        val old = TextFieldValue(fire + water, TextRange(fire.length))
        val result = insertToken(old, plus)
        assertEquals(fire + plus + water, result.text)
    }

    @Test
    fun tokenGluedToPlainTextIsStillRecognised() {
        val text = "x<$fire"
        val tokens = RichTextFormat.tokens(text)
        assertEquals(listOf(2 to 2 + fire.length), tokens.map { it.start to it.end })
    }

    @Test
    fun invalidTokenDoesNotSwallowFollowingValidToken() {
        val text = "<:attribute-:Fire>$water"
        val tokens = RichTextFormat.tokens(text)
        assertEquals(listOf("water"), tokens.map { it.value })
    }

    @Test
    fun unterminatedTokenIsNotRecognised() {
        assertEquals(emptyList<RichToken>(), RichTextFormat.tokens("<:attribute-:fire"))
    }

    @Test
    fun adjacentAttributesAreResolvedAcrossCombine() {
        val inserter = AttributeInserter()
        inserter.lastTextBeforeCursor = { fire + plus + water }
        assertEquals(listOf("water", "fire"), inserter.adjacentAttributeIds())
    }

    @Test
    fun adjacentAttributesStopAtPlainText() {
        val inserter = AttributeInserter()
        inserter.lastTextBeforeCursor = { "$fire $water" }
        assertEquals(listOf("water"), inserter.adjacentAttributeIds())
    }

    @Test
    fun cursorInsideTokenDoesNotCountAsAdjacent() {
        val inserter = AttributeInserter()
        inserter.lastTextBeforeCursor = { fire + water.dropLast(3) }
        assertEquals(emptyList<String>(), inserter.adjacentAttributeIds())
    }
}
