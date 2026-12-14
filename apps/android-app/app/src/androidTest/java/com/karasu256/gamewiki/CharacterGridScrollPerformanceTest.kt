package com.karasu256.gamewiki

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.view.FrameMetrics
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.karasu256.gamewiki.components.ui.CharacterIcon
import com.karasu256.gamewiki.data.Attribute
import com.karasu256.gamewiki.data.Character
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.io.FileOutputStream

class CharacterGridScrollPerformanceTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun scrollingCharacterGridStaysSmooth() {
        val directory = File(
            InstrumentationRegistry.getInstrumentation().targetContext.cacheDir,
            "scroll-benchmark",
        ).apply { mkdirs() }
        val attribute = Attribute(
            id = "attribute",
            name = "Attribute",
            color = "#FF6A3D",
            iconUrl = fixtureImage(directory, "attribute.png", Color.WHITE),
        )
        val characters = List(400) { index ->
            Character(
                id = "character-$index",
                game = "game",
                externalId = "external-$index",
                attributeId = attribute.id,
                iconUrl = fixtureImage(directory, "icon-$index.png", Color.rgb(index % 256, 120, 200)),
                createdAt = "",
                name = "Character $index",
            )
        }

        lateinit var gridState: LazyGridState
        composeRule.setContent {
            gridState = rememberLazyGridState()
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 56.dp),
                state = gridState,
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.testTag("grid"),
            ) {
                items(characters, key = { it.id }) { character ->
                    CharacterIcon(character = character, attribute = attribute)
                }
            }
        }
        composeRule.waitForIdle()

        val durations = mutableListOf<Long>()
        val listener = Window.OnFrameMetricsAvailableListener { _, metrics, _ ->
            synchronized(durations) {
                durations += metrics.getMetric(FrameMetrics.TOTAL_DURATION) -
                    metrics.getMetric(FrameMetrics.UNKNOWN_DELAY_DURATION)
            }
        }
        composeRule.runOnUiThread {
            composeRule.activity.window.addOnFrameMetricsAvailableListener(
                listener,
                Handler(Looper.getMainLooper()),
            )
        }

        while (gridState.canScrollForward) {
            composeRule.onNodeWithTag("grid").performTouchInput { swipeUp(durationMillis = 800) }
            composeRule.waitForIdle()
        }

        composeRule.runOnUiThread {
            composeRule.activity.window.removeOnFrameMetricsAvailableListener(listener)
        }

        val jankyFrames = synchronized(durations) { durations.count { it > 16_666_667L } }
        assertTrue(
            "janky frames: $jankyFrames of ${durations.size}",
            jankyFrames.toDouble() / durations.size <= 0.05,
        )
    }

    private fun fixtureImage(directory: File, name: String, color: Int): String {
        val file = File(directory, name)
        val bitmap = Bitmap.createBitmap(1024, 1024, Bitmap.Config.ARGB_8888).apply { eraseColor(color) }
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return file.toURI().toString()
    }
}
