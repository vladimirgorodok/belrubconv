package com.example.belrubconv.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.example.belrubconv.R
import com.example.belrubconv.repository.CurrencyRepository
import com.example.belrubconv.utils.Logger
import kotlinx.coroutines.*

class ExchangeRateWidget : AppWidgetProvider() {
    
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        Logger.info("Updating exchange rate widget")
        
        coroutineScope.launch {
            updateWidget(context, appWidgetManager, appWidgetIds)
        }
    }
    
    private suspend fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val repository = CurrencyRepository(context)
        repository.getExchangeRate().fold(
            onSuccess = { rate ->
                for (appWidgetId in appWidgetIds) {
                    updateAppWidget(context, appWidgetManager, appWidgetId, rate)
                }
            },
            onFailure = { error ->
                Logger.error("Failed to update widget", error)
                // Show error in widget
                for (appWidgetId in appWidgetIds) {
                    updateAppWidgetWithError(context, appWidgetManager, appWidgetId)
                }
            }
        )
    }
    
    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        rate: Double
    ) {
        val views = RemoteViews(context.packageName, R.layout.exchange_rate_widget)
        
        views.setTextViewText(
            R.id.rateTextView,
            String.format("1 BYN = %.2f RUB", rate)
        )
        
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
    
    private fun updateAppWidgetWithError(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val views = RemoteViews(context.packageName, R.layout.exchange_rate_widget)
        
        views.setTextViewText(
            R.id.rateTextView,
            "Ошибка загрузки"
        )
        
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
    
    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        Logger.info("ExchangeRateWidget enabled")
    }
    
    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        Logger.info("ExchangeRateWidget disabled")
        coroutineScope.cancel()
    }
}