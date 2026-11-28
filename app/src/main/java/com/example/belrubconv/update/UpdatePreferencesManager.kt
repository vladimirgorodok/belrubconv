package com.example.belrubconv.update

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.belrubconv.utils.DateUtils
import java.util.*

class UpdatePreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("BelRubConvUpdatePrefs", Context.MODE_PRIVATE)

    fun isAutoUpdateEnabled(): Boolean {
        return prefs.getBoolean("auto_update_enabled", true)
    }

    fun saveAutoUpdateEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("auto_update_enabled", enabled).apply()
    }

    fun isWifiOnlyUpdate(): Boolean {
        return prefs.getBoolean("wifi_only_update", false)
    }

    fun saveWifiOnlyUpdate(enabled: Boolean) {
        prefs.edit().putBoolean("wifi_only_update", enabled).apply()
    }

    fun getLastUpdateTime(): Long {
        return prefs.getLong("last_update_check", 0L)
    }

    fun saveLastUpdateTime(timestamp: Long) {
        prefs.edit().putLong("last_update_check", timestamp).apply()
    }

    fun getUpdateHistory(): List<String> {
        val json = prefs.getString("update_history", "[]")
        return try {
            com.google.gson.Gson().fromJson(json, Array<String>::class.java).toList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun addUpdateEvent(message: String) {
        val history = getUpdateHistory().toMutableList()
        history.add(
            "${DateUtils.formatDateTime(java.util.Date(System.currentTimeMillis()))}: $message"
        )
        val json = com.google.gson.Gson().toJson(history)
        prefs.edit().putString("update_history", json).apply()
    }

    fun clearData() {
        prefs.edit().clear().apply()
    }

    fun getLastDownloadedVersion(): String? {
        return prefs.getString("last_downloaded_version", null)
    }

    fun saveLastDownloadedVersion(version: String) {
        prefs.edit().putString("last_downloaded_version", version).apply()
    }
}