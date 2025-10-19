package ru.sumin.terminal.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.TransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.sumin.terminal.data.Bar
import kotlin.math.max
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

    val textMeasurer = rememberTextMeasurer()
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.Black)
            .padding(
                top = 32.dp,
                bottom = 32.dp
            )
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
                    start = Offset(x = offsetX, y = size.height - ((bar.open - minPrice) * pxPerPoint)),
                    end = Offset(x = offsetX, size.height - ((bar.close - minPrice) * pxPerPoint)),
                    strokeWidth = terminalState.barWidth/2
                )
            }
        }
        bars.firstOrNull()?.let {
            drawPrices(
                max = maxPrice,
                min = minPrice,
                pxPerPoint = pxPerPoint,
                lastPrice = it.close,
                textMeasurer = textMeasurer
            )
        }
    }
}

private fun DrawScope.drawPrices(
    max: Float,
    min: Float,
    pxPerPoint: Float,
    lastPrice: Float,
    textMeasurer: TextMeasurer
){
    //max
    drawLine(
        color = Color.White,
        start = Offset(x = 0f, y = 0f),
        end = Offset(x = size.width, y = 0f),
        strokeWidth = 1f,
        pathEffect = PathEffect.dashPathEffect(
            intervals = floatArrayOf(
                4.dp.toPx(), 4.dp.toPx()
            )
        )
    )
    drawTextPrice(textMeasurer, max, 0f)
    //last price
    drawLine(
        color = Color.White,
        start = Offset(x = 0f, y = size.height - (lastPrice - min) * pxPerPoint),
        end = Offset(x = size.width, y = size.height - (lastPrice - min) * pxPerPoint),
        strokeWidth = 1f,
        pathEffect = PathEffect.dashPathEffect(
            intervals = floatArrayOf(
                4.dp.toPx(), 4.dp.toPx()
            )
        )
    )
    drawTextPrice(textMeasurer, lastPrice, size.height - (lastPrice - min) * pxPerPoint)
    //min
    drawLine(
        color = Color.White,
        start = Offset(x = 0f, y = size.height),
        end = Offset(x = size.width, y = size.height),
        strokeWidth = 1f,
        pathEffect = PathEffect.dashPathEffect(
            intervals = floatArrayOf(
                4.dp.toPx(), 4.dp.toPx()
            )
        )
    )
    drawTextPrice(textMeasurer, max, size.height)
}

private fun DrawScope.drawTextPrice(
    textMeasurer: TextMeasurer,
    price: Float,
    offsetY: Float
){
    val textLayoutResult = textMeasurer.measure(
        text = price.toString(),
        style = TextStyle(
            color = Color.White,
            fontSize = 12.sp
        )
    )
    drawText(
        textLayoutResult = textLayoutResult,
        topLeft = Offset(x = size.width - textLayoutResult.size.width, y = offsetY)
    )
}