package com.example.belrubconv.utils

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PreferencesManager(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("BelRubConvPrefs", Context.MODE_PRIVATE)
    
    private val gson = Gson()
    
    fun saveExchangeRate(rate: Double) {
        sharedPreferences.edit().putLong("last_exchange_rate", java.lang.Double.doubleToLongBits(rate)).apply()
    }
    
    fun getExchangeRate(): Double? {
        val bits = sharedPreferences.getLong("last_exchange_rate", 0L)
        return if (bits != 0L) java.lang.Double.longBitsToDouble(bits) else null
    }
    
    fun saveLastUpdateTime(timestamp: Long) {
        sharedPreferences.edit().putLong("last_update_time", timestamp).apply()
    }
    
    fun getLastUpdateTime(): Long {
        return sharedPreferences.getLong("last_update_time", 0L)
    }
    
    fun saveCurrencyHistory(history: List<Double>) {
        val json = gson.toJson(history)
        sharedPreferences.edit().putString("currency_history", json).apply()
    }
    
    fun getCurrencyHistory(): List<Double> {
        val json = sharedPreferences.getString("currency_history", "[]")
        val type = object : TypeToken<List<Double>>() {}.type
        return gson.fromJson(json, type)
    }
    
    fun clearAllData() {
        sharedPreferences.edit().clear().apply()
    }
}