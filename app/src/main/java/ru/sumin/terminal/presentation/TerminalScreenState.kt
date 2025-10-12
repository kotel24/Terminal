package ru.sumin.terminal.presentation

import ru.sumin.terminal.data.Bar

sealed class TerminalScreenState {
    object Initial: TerminalScreenState()

    data class Content(val barList: List<Bar>): TerminalScreenState()
}