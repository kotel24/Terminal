package ru.sumin.terminal.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.TransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import ru.sumin.terminal.data.Bar
import kotlin.math.roundToInt

private const val MIN_VISIBLE_BARS_COUNT = 20
@Composable
fun Terminal(bars: List<Bar>) {
    var visibleBarCount by remember { mutableIntStateOf(100) }
    val transformableState = TransformableState { zoomChange, _, _ ->
        visibleBarCount = (visibleBarCount / zoomChange)
            .roundToInt()
            .coerceAtLeast(MIN_VISIBLE_BARS_COUNT)
            .coerceAtMost(bars.size)
    }
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.Black)
            .transformable(transformableState)
    ) {
        val maxPrice = bars.maxOf { it.high }
        val minPrice = bars.minOf { it.low }
        val barWidth = size.width / visibleBarCount
        val pxPerPoint = size.height / (maxPrice-minPrice)
        bars.take(visibleBarCount).forEachIndexed {index, bar ->
            val offsetX = size.width - index*barWidth
            drawLine(
                color = Color.White,
                start = Offset(x = offsetX, y = size.height - ((bar.low - minPrice) * pxPerPoint)),
                end = Offset(x = offsetX, size.height - ((bar.high - minPrice) * pxPerPoint)),
                strokeWidth = 1f
            )
        }
    }
}