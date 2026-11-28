package com.example.belrubconv.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.belrubconv.R
import com.example.belrubconv.repository.CurrencyRepository
import com.example.belrubconv.utils.Logger
import kotlinx.coroutines.*

class CurrencyUpdateService : Service() {
    
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val repository = CurrencyRepository(this)
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Logger.info("CurrencyUpdateService started")
        
        startForeground(NOTIFICATION_ID, createNotification())
        
        coroutineScope.launch {
            updateExchangeRate()
        }
        
        return START_STICKY
    }
    
    private suspend fun updateExchangeRate() {
        repository.getExchangeRate().fold(
            onSuccess = { rate ->
                Logger.info("Exchange rate updated: $rate")
                // Save rate to preferences or database
                stopSelf()
            },
            onFailure = { error ->
                Logger.error("Failed to update exchange rate", error)
                stopSelf()
            }
        )
    }
    
    private fun createNotification(): Notification {
        val channelId = "currency_update_channel"
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Currency Update",
                NotificationManager.IMPORTANCE_LOW
            )
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
        
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("BelRubConv")
            .setContentText("Updating exchange rate...")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()
    }
    
    override fun onBind(intent: Intent): IBinder? = null
    
    override fun onDestroy() {
        super.onDestroy()
        coroutineScope.cancel()
        Logger.info("CurrencyUpdateService destroyed")
    }
    
    companion object {
        private const val NOTIFICATION_ID = 1
        
        fun startService(context: Context) {
            Intent(context, CurrencyUpdateService::class.java).also { intent ->
                context.startService(intent)
            }
        }
        
        fun stopService(context: Context) {
            Intent(context, CurrencyUpdateService::class.java).also { intent ->
                context.stopService(intent)
            }
        }
    }
}