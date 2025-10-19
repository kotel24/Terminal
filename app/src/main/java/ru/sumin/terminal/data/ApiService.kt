package ru.sumin.terminal.data

import retrofit2.http.GET
import retrofit2.http.Path
import ru.sumin.terminal.presentation.TimeFrame

interface ApiService {
    @GET("aggs/ticker/AAPL/range/{timeframe}/2023-01-01/2024-01-01?adjusted=true&sort=desc&limit=50000&apiKey=p6MW7RGVunyn7fyMdUDCrXXRMVmymDB1")
    suspend fun loadBars (
        @Path("timeframe") timeFrame: String
    ): Result
}