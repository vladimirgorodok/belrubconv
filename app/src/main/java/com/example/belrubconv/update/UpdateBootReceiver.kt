package com.example.belrubconv.update

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.WorkManager
import com.example.belrubconv.utils.Logger
import com.example.belrubconv.utils.NetworkUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class UpdateBootReceiver : android.content.BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        Logger.info("UpdateBootReceiver received action: ${intent.action}")
        
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                Logger.info("Device booted, scheduling update checks")
                scheduleUpdateChecks(context)
            }
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                Logger.info("App updated, rescheduling update checks")
                scheduleUpdateChecks(context)
            }
        }
    }
    
    private fun scheduleUpdateChecks(context: Context) {
        val updateService = UpdateService(context)
        updateService.schedulePeriodicUpdates()
        
        // Perform initial update check after boot
        CoroutineScope(Dispatchers.IO).launch {
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                updateService.checkForUpdates()
            }, 5000) // Wait 5 seconds before first check
        }
    }
}