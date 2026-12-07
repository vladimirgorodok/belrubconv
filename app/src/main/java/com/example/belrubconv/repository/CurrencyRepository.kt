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

    companion object {
        /** Курс считается устаревшим через 6 часов. */
        private const val CACHE_TTL_MS = 6 * 60 * 60 * 1000L

        /**
         * НБРБ отдаёт официальный курс за Cur_Scale единиц валюты
         * (для RUB это 100 рублей). Переводим в «сколько RUB за 1 BYN».
         */
        fun rubPerByn(response: NationalBankResponse): Double {
            require(response.Cur_OfficialRate > 0.0) { "Некорректный курс НБРБ" }
            require(response.Cur_Scale > 0) { "Некорректный масштаб курса НБРБ" }
            return response.Cur_Scale / response.Cur_OfficialRate
        }
    }

    private val apiService: NationalBankApiService = Retrofit.Builder()
        .baseUrl("https://www.nbrb.by/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(NationalBankApiService::class.java)

    private val databaseHelper = ExchangeRateDatabaseHelper(context)

    suspend fun getExchangeRate(): Result<Double> {
        return try {
            withContext(Dispatchers.IO) {
                val cachedRate = databaseHelper.getLatestExchangeRate()
                val cacheAge = System.currentTimeMillis() - databaseHelper.getLatestExchangeRateTimestamp()

                // Свежий кэш — не ходим в сеть
                if (cachedRate != null && cacheAge in 0 until CACHE_TTL_MS) {
                    Logger.debug("Using cached exchange rate: $cachedRate")
                    return@withContext Result.success(cachedRate)
                }

                // Пробуем получить актуальный курс; при ошибке отдаём устаревший кэш
                try {
                    val response = apiService.getExchangeRate("RUB").execute()
                    val body = response.body()
                    if (response.isSuccessful && body != null) {
                        val rate = rubPerByn(body)
                        databaseHelper.insertExchangeRate(rate, System.currentTimeMillis())
                        Logger.info("Fetched new exchange rate: $rate")
                        Result.success(rate)
                    } else if (cachedRate != null) {
                        Logger.warning("API error, using stale cache: $cachedRate")
                        Result.success(cachedRate)
                    } else {
                        Result.failure(Exception("Failed to get exchange rate from API"))
                    }
                } catch (e: Exception) {
                    if (cachedRate != null) {
                        Logger.warning("Network error, using stale cache: $cachedRate")
                        Result.success(cachedRate)
                    } else {
                        throw e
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
