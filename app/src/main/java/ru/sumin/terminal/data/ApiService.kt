package ru.sumin.terminal.data

import retrofit2.http.GET

interface ApiService {
    @GET("aggs/ticker/AAPL/range/1/hour/2023-01-01/2024-01-01?adjusted=true&sort=desc&limit=50000&apiKey=p6MW7RGVunyn7fyMdUDCrXXRMVmymDB1")
    suspend fun loadBars (): Result
}