package com.example.belrubconv.update

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.belrubconv.utils.Logger
import com.example.belrubconv.utils.NotificationUtils

class UpdateCheckWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {
    
    private val updateManager = UpdateManager(context)
    
    override fun doWork(): Result {
        return try {
            Logger.info("Starting scheduled update check")
            
            val updateResponse = updateManager.checkForUpdates()
            
            if (updateResponse?.updateAvailable == true) {
                Logger.info("Update available: ${updateResponse.latestVersion.versionName}")
                
                // Show notification about available update
                NotificationUtils.showRateUpdateNotification(
                    context,
                    0.0 // Placeholder, would be actual rate in real app
                )
                
                // Download update if required
                if (updateResponse.updateRequired) {
                    updateManager.downloadUpdate(updateResponse.latestVersion)
                }
                
                Result.success()
            } else {
                Logger.info("No updates available")
                Result.success()
            }
        } catch (e: Exception) {
            Logger.error("Error in update check worker", e)
            Result.failure()
        }
    }
}