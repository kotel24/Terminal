package ru.sumin.terminal.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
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
import kotlin.math.roundToInt

private const val MIN_VISIBLE_BARS_COUNT = 20
@Composable
fun Terminal(
    modifier: Modifier = Modifier,
    bars: List<Bar>
) {
    var terminalState by rememberTerminalState(bars)
    Chart(
        modifier,
        terminalState,
    ) { terminalState = it}
    bars.firstOrNull()?.let {
        Prices(
            modifier, terminalState.maxPrice, terminalState.minPrice, terminalState.pxPerPoint, it.close
        )
    }
}

@Composable
private fun Chart(
    modifier: Modifier = Modifier,
    terminalState: TerminalState,
    onTerminalStateChanged: (TerminalState) -> Unit
){
    val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
        val visibleBarCount = (terminalState.visibleBarCount / zoomChange)
            .roundToInt()
            .coerceAtLeast(MIN_VISIBLE_BARS_COUNT)
            .coerceAtMost(terminalState.barList.size)
        val scrolledBy = (terminalState.scrolledBy + panChange.x).coerceIn(0f, terminalState.barList.size * terminalState.barWidth - terminalState.terminalWidth)
        onTerminalStateChanged(
            terminalState.copy(visibleBarCount = visibleBarCount, scrolledBy = scrolledBy)
        )
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(color = Color.Black)
            .clipToBounds()
            .padding(
                top = 32.dp,
                bottom = 32.dp
            )
            .transformable(transformableState)
            .onSizeChanged{
                onTerminalStateChanged(
                    terminalState.copy(terminalWidth = it.width.toFloat(), terminalHeight = it.height.toFloat())
                )
            }
    ) {
        val minPrice = terminalState.minPrice
        val pxPerPoint = terminalState.pxPerPoint
        translate (left = terminalState.scrolledBy) {
            terminalState.barList.forEachIndexed { index, bar ->
                val offsetX = size.width - index * terminalState.barWidth
                drawLine(
                    color = Color.White,
                    start = Offset(
                        x = offsetX,
                        y = size.height - ((bar.low - minPrice) * pxPerPoint)
                    ),
                    end = Offset(x = offsetX, size.height - ((bar.high - minPrice) * pxPerPoint)),
                    strokeWidth = 1f
                )
                drawLine(
                    color = if (bar.open > bar.close) Color.Red else Color.Green,
                    start = Offset(
                        x = offsetX,
                        y = size.height - ((bar.open - minPrice) * pxPerPoint)
                    ),
                    end = Offset(x = offsetX, size.height - ((bar.close - minPrice) * pxPerPoint)),
                    strokeWidth = terminalState.barWidth / 2
                )
            }
        }
    }
}

@Composable
private fun Prices(
    modifier: Modifier = Modifier,
    max: Float,
    min: Float,
    pxPerPoint: Float,
    lastPrice: Float,
){
    val textMeasurer = rememberTextMeasurer()
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .padding( vertical = 32.dp)
    ) {
        drawPrices(max, min, pxPerPoint, lastPrice, textMeasurer)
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
        topLeft = Offset(x = size.width - textLayoutResult.size.width - 4.dp.toPx(), y = offsetY)
    )
}