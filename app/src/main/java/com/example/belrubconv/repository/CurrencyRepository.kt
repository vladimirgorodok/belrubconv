package com.example.belrubconv.repository

import com.example.belrubconv.data.NationalBankApiService
import com.example.belrubconv.data.NationalBankResponse
import com.example.belrubconv.database.ExchangeRateDatabaseHelper
import com.example.belrubconv.utils.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class CurrencyRepository(private val context: android.content.Context) {
    private val apiService: NationalBankApiService = Retrofit.Builder()
        .baseUrl("https://www.nbrb.by/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(NationalBankApiService::class.java)
    
    private val databaseHelper = ExchangeRateDatabaseHelper(context)

    suspend fun getExchangeRate(): Result<Double> {
        return try {
            withContext(Dispatchers.IO) {
                // First check database for cached rate
                val cachedRate = databaseHelper.getLatestExchangeRate()
                if (cachedRate != null) {
                    Logger.debug("Using cached exchange rate: $cachedRate")
                    Result.success(cachedRate)
                } else {
                    // Fetch from API
                    val call = apiService.getExchangeRate("RUB")
                    val response = call.execute()
                    if (response.isSuccessful && response.body() != null) {
                        val rate = response.body()!!.Cur_OfficialRate
                        // Save to database
                        databaseHelper.insertExchangeRate(rate, System.currentTimeMillis())
                        Logger.info("Fetched new exchange rate: $rate")
                        Result.success(rate)
                    } else {
                        Result.failure(Exception("Failed to get exchange rate from API"))
                    }
                }
            }
        } catch (e: Exception) {
            Logger.error("Error getting exchange rate", e)
            Result.failure(e)
        }
    }

    fun getHistoricalRates(hours: Int): List<ExchangeRateDatabaseHelper.ExchangeRate> {
        return databaseHelper.getExchangeRatesForPeriod(hours)
    }

    fun clearOldData(keepDays: Int) {
        databaseHelper.clearOldExchangeRates(keepDays)
    }
}