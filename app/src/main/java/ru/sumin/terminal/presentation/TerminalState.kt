package ru.sumin.terminal.presentation

import android.os.Parcelable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.parcelize.Parcelize
import ru.sumin.terminal.data.Bar
import kotlin.math.roundToInt
@Parcelize
data class TerminalState (
    val barList: List<Bar>,
    val visibleBarCount: Int = 100,
    val scrolledBy: Float = 0f,
    val terminalWidth: Float = 1f,
    val terminalHeight: Float = 1f
): Parcelable{
    val barWidth: Float
        get() {
            return terminalWidth / visibleBarCount
        }
    private val visibleBars: List<Bar>
        get() {
            val start = (scrolledBy / barWidth).roundToInt().coerceAtLeast(0)
            val end = (start + visibleBarCount).coerceAtMost(barList.size)
            return barList.subList(start, end)
        }
    val maxPrice: Float
    get() = visibleBars.maxOf { it.high }
    val minPrice: Float
        get() = visibleBars.minOf { it.low }
    val pxPerPoint: Float
        get() = terminalHeight / (maxPrice-minPrice)
}
@Composable
fun rememberTerminalState(bars: List<Bar>): MutableState<TerminalState>{
    return rememberSaveable { mutableStateOf(TerminalState(bars)) }
}