package ru.sumin.terminal.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.TransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import ru.sumin.terminal.data.Bar
import kotlin.math.roundToInt

private const val MIN_VISIBLE_BARS_COUNT = 20
@Composable
fun Terminal(bars: List<Bar>) {
    var visibleBarCount by remember { mutableIntStateOf(100) }

    var scrolledBy by remember { mutableStateOf(0f) }

    var terminalWidth by remember {
        mutableStateOf(0f)
    }

    val barWidth by remember { derivedStateOf { terminalWidth / visibleBarCount } }

    val visibleBars by remember {
        derivedStateOf {
            val start = (scrolledBy / barWidth).roundToInt().coerceAtLeast(0)
            val end = (start + visibleBarCount).coerceAtMost(bars.size)
            bars.subList(start, end)
        }
    }

    val transformableState = TransformableState { zoomChange, panChange, _ ->
        visibleBarCount = (visibleBarCount / zoomChange)
            .roundToInt()
            .coerceAtLeast(MIN_VISIBLE_BARS_COUNT)
            .coerceAtMost(bars.size)
        scrolledBy = (scrolledBy + panChange.x).coerceIn(0f, (bars.size - visibleBarCount) * barWidth)
    }
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.Black)
            .transformable(transformableState)
    ) {
        terminalWidth = size.width
        val maxPrice = visibleBars.maxOf { it.high }
        val minPrice = visibleBars.minOf { it.low }
        val pxPerPoint = size.height / (maxPrice-minPrice)
        translate (left = scrolledBy){
            bars.forEachIndexed {index, bar ->
                val offsetX = size.width - index*barWidth
                drawLine(
                    color = Color.White,
                    start = Offset(x = offsetX, y = size.height - ((bar.low - minPrice) * pxPerPoint)),
                    end = Offset(x = offsetX, size.height - ((bar.high - minPrice) * pxPerPoint)),
                    strokeWidth = 1f
                )
                drawLine(
                    color = if (bar.open>bar.close) Color.Red else Color.Green,
                    start = Offset(x = offsetX, y = size.height - ((minOf(bar.open, bar.close) - minPrice) * pxPerPoint)),
                    end = Offset(x = offsetX, size.height - ((maxOf(bar.open, bar.close) - minPrice) * pxPerPoint)),
                    strokeWidth = barWidth/2
                )
            }
        }
    }
}