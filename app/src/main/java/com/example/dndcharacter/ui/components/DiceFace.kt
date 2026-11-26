
package com.example.dndcharacter.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.dndcharacter.ui.theme.Background
import com.example.dndcharacter.ui.theme.Gold
import com.example.dndcharacter.ui.theme.SurfaceLight
import com.example.dndcharacter.ui.theme.TextSecondary

@Composable
fun DiceFace(
    value: Int,
    dropped: Boolean = false,
    modifier: Modifier = Modifier
) {
    require(value in 1..6)

    val droppedColor = Color(0xFFCE7777)

    val faceColor =
        if (dropped) SurfaceLight else Gold

    val dotColor =
        if (dropped) TextSecondary else Background

    Canvas(
        modifier = modifier.size(40.dp)
    ) {
        val side = minOf(size.width, size.height)

        val left = (size.width - side) / 2f
        val top = (size.height - side) / 2f

        drawRoundRect(
            color = faceColor,
            topLeft = Offset(left, top),
            size = Size(side, side),
            cornerRadius = CornerRadius(
                side * 0.18f
            )
        )

        val positions = when (value) {
            1 -> listOf(
                0.5f to 0.5f
            )

            2 -> listOf(
                0.27f to 0.27f,
                0.73f to 0.73f
            )

            3 -> listOf(
                0.27f to 0.27f,
                0.5f to 0.5f,
                0.73f to 0.73f
            )

            4 -> listOf(
                0.27f to 0.27f,
                0.73f to 0.27f,
                0.27f to 0.73f,
                0.73f to 0.73f
            )

            5 -> listOf(
                0.27f to 0.27f,
                0.73f to 0.27f,
                0.5f to 0.5f,
                0.27f to 0.73f,
                0.73f to 0.73f
            )

            else -> listOf(
                0.27f to 0.23f,
                0.73f to 0.23f,
                0.27f to 0.5f,
                0.73f to 0.5f,
                0.27f to 0.77f,
                0.73f to 0.77f
            )
        }

        positions.forEach { (x, y) ->
            drawCircle(
                color = dotColor,
                radius = side * 0.08f,
                center = Offset(
                    left + side * x,
                    top + side * y
                )
            )
        }

        if (dropped) {
            drawLine(
                color = droppedColor,
                start = Offset(
                    left + side * 0.1f,
                    top + side * 0.9f
                ),
                end = Offset(
                    left + side * 0.9f,
                    top + side * 0.1f
                ),
                strokeWidth = side * 0.055f
            )
        }
    }
}
