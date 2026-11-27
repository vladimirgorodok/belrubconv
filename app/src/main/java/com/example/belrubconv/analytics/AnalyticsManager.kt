package com.example.belrubconv.analytics

import android.content.Context
import android.content.SharedPreferences
import com.example.belrubconv.utils.Logger
import java.util.*

class AnalyticsManager(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("BelRubConvAnalytics", Context.MODE_PRIVATE)
    
    private val gson = com.google.gson.Gson()
    
    fun logEvent(event: String, parameters: Map<String, Any>? = null) {
        val timestamp = System.currentTimeMillis()
        val eventData = mapOf(
            "event" to event,
            "timestamp" to timestamp,
            "date" to Date(timestamp).toString(),
            "parameters" to parameters
        )
        
        val json = gson.toJson(eventData)
        Logger.debug("Analytics event: $event")
        
        // Store in SharedPreferences for now
        val events = getStoredEvents().toMutableList()
        events.add(json)
        
        // Keep only last 1000 events
        if (events.size > 1000) {
            events.removeAt(0)
        }
        
        sharedPreferences.edit()
            .putString("analytics_events", gson.toJson(events))
            .apply()
    }
    
    private fun getStoredEvents(): List<String> {
        val json = sharedPreferences.getString("analytics_events", "[]")
        return try {
            gson.fromJson(json, Array<String>::class.java).toList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    fun getEventCounts(): Map<String, Int> {
        val events = getStoredEvents()
        return events.groupBy { 
            val eventData = gson.fromJson(it, Map::class.java)
            eventData["event"] as String 
        }.mapValues { it.value.size }
    }
    
    fun clearAnalyticsData() {
        sharedPreferences.edit().clear().apply()
        Logger.info("Analytics data cleared")
    }
    
    companion object {
        const val EVENT_APP_OPENED = "app_opened"
        const val EVENT_CAMERA_USED = "camera_used"
        const val EVENT_CURRENCY_CONVERTED = "currency_converted"
        const val EVENT_WIDGET_UPDATED = "widget_updated"
        const val EVENT_RATE_FETCHED = "rate_fetched"
        const val ERROR_CAMERA_PERMISSION_DENIED = "camera_permission_denied"
        const val ERROR_RATE_FETCH_FAILED = "rate_fetch_failed"
    }
}