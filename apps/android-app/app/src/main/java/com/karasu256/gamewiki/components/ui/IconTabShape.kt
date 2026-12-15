package com.karasu256.gamewiki.components.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection

class IconTabShape(
    private val tabWidth: Dp,
    private val rise: Dp,
    private val tabCorner: Dp,
    private val fillet: Dp,
    private val bodyCorner: Dp,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val tabWidth = with(density) { tabWidth.toPx() }
        val rise = with(density) { rise.toPx() }
        val tabCorner = with(density) { tabCorner.toPx() }
        val fillet = with(density) { fillet.toPx() }
        val bodyCorner = with(density) { bodyCorner.toPx() }

        val path = Path().apply {
            moveTo(0f, size.height)
            lineTo(0f, tabCorner)
            arcTo(Rect(0f, 0f, 2 * tabCorner, 2 * tabCorner), 180f, 90f, false)
            lineTo(tabWidth - tabCorner, 0f)
            arcTo(Rect(tabWidth - 2 * tabCorner, 0f, tabWidth, 2 * tabCorner), 270f, 90f, false)
            lineTo(tabWidth, rise - fillet)
            arcTo(Rect(tabWidth, rise - 2 * fillet, tabWidth + 2 * fillet, rise), 180f, -90f, false)
            lineTo(size.width - bodyCorner, rise)
            arcTo(
                Rect(size.width - 2 * bodyCorner, rise, size.width, rise + 2 * bodyCorner),
                270f,
                90f,
                false
            )
            lineTo(size.width, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}
