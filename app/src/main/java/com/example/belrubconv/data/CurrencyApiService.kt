package com.example.belrubconv.data

import retrofit2.Call
import retrofit2.http.GET

interface CurrencyApiService {
    @GET("api/v1/currency/rate")
    fun getExchangeRate(): Call<ExchangeRateResponse>
}

data class ExchangeRateResponse(
    val success: Boolean,
    val rate: Double,
    val timestamp: Long,
    val source: String,
    val target: String
)