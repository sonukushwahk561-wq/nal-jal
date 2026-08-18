package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs

@Composable
fun QrCodeCanvas(
    contentData: String,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 140.dp
) {
    val gridSize = 21
    val hash = contentData.hashCode()

    Box(
        modifier = modifier
            .size(sizeDp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.size(sizeDp - 16.dp)) {
            val cellWidth = size.width / gridSize
            val cellHeight = size.height / gridSize

            // Draw Finder Patterns (Top-Left, Top-Right, Bottom-Left)
            fun drawFinderPattern(startCol: Int, startRow: Int) {
                // Outer 7x7 square
                drawRect(
                    color = Color.Black,
                    topLeft = Offset(startCol * cellWidth, startRow * cellHeight),
                    size = Size(7 * cellWidth, 7 * cellHeight)
                )
                // Inner 5x5 white square
                drawRect(
                    color = Color.White,
                    topLeft = Offset((startCol + 1) * cellWidth, (startRow + 1) * cellHeight),
                    size = Size(5 * cellWidth, 5 * cellHeight)
                )
                // Center 3x3 black square
                drawRect(
                    color = Color.Black,
                    topLeft = Offset((startCol + 2) * cellWidth, (startRow + 2) * cellHeight),
                    size = Size(3 * cellWidth, 3 * cellHeight)
                )
            }

            // Draw 3 Corner Finders
            drawFinderPattern(0, 0)
            drawFinderPattern(gridSize - 7, 0)
            drawFinderPattern(0, gridSize - 7)

            // Draw pseudo-random QR matrix data based on input hash
            val seed = abs(hash)
            for (row in 0 until gridSize) {
                for (col in 0 until gridSize) {
                    // Skip finder zones
                    val inTopLeftFinder = row in 0..7 && col in 0..7
                    val inTopRightFinder = row in 0..7 && col in (gridSize - 8) until gridSize
                    val inBottomLeftFinder = row in (gridSize - 8) until gridSize && col in 0..7

                    if (!inTopLeftFinder && !inTopRightFinder && !inBottomLeftFinder) {
                        val cellHash = (seed * 31 + row * 17 + col * 13) % 100
                        if (cellHash > 45) {
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(col * cellWidth, row * cellHeight),
                                size = Size(cellWidth, cellHeight)
                            )
                        }
                    }
                }
            }
        }
    }
}
