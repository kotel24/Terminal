package ru.sumin.terminal.presentation

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.sumin.terminal.data.ApiFactory
import ru.sumin.terminal.data.ApiService

class TerminalViewModel: ViewModel() {
    private val apiService = ApiFactory.apiService

    private val _state = MutableStateFlow<TerminalScreenState>(TerminalScreenState.Initial)
    val state = _state.asStateFlow()

    private val exceptionHandler = CoroutineExceptionHandler{_, throwable ->
        Log.d("TerminalViewModel", "exceptionHandler catch: $throwable")
    }
    init {
        loadBarList()
    }
    fun loadBarList() {
        viewModelScope.launch(exceptionHandler) {
            val barList = apiService.loadBars().barList
            _state.value = TerminalScreenState.Content(barList)
        }
    }
}