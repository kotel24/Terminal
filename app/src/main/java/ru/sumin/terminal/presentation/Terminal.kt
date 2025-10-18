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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.onSizeChanged
import ru.sumin.terminal.data.Bar
import kotlin.math.roundToInt

private const val MIN_VISIBLE_BARS_COUNT = 20
@Composable
fun Terminal(bars: List<Bar>) {
    var terminalState by rememberTerminalState(bars)

    val transformableState = TransformableState { zoomChange, panChange, _ ->
        val visibleBarCount = (terminalState.visibleBarCount / zoomChange)
            .roundToInt()
            .coerceAtLeast(MIN_VISIBLE_BARS_COUNT)
            .coerceAtMost(bars.size)
        val scrolledBy = (terminalState.scrolledBy + panChange.x).coerceIn(0f, bars.size * terminalState.barWidth - terminalState.terminalWidth)
        terminalState = terminalState.copy(visibleBarCount = visibleBarCount, scrolledBy = scrolledBy)
    }
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.Black)
            .transformable(transformableState)
            .onSizeChanged{
                terminalState = terminalState.copy(terminalWidth = it.width.toFloat())
            }
    ) {

        val maxPrice = terminalState.visibleBars.maxOf { it.high }
        val minPrice = terminalState.visibleBars.minOf { it.low }
        val pxPerPoint = size.height / (maxPrice-minPrice)
        translate (left = terminalState.scrolledBy){
            bars.forEachIndexed {index, bar ->
                val offsetX = size.width - index*terminalState.barWidth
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
                    strokeWidth = terminalState.barWidth/2
                )
            }
        }
    }
}