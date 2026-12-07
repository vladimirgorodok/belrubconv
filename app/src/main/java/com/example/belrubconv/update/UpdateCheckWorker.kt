package com.example.belrubconv.update

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.belrubconv.utils.Logger

class UpdateCheckWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : Worker(appContext, workerParams) {

    override fun doWork(): Result {
        return try {
            val prefs = UpdatePreferencesManager(applicationContext)
            if (!prefs.isAutoUpdateEnabled()) {
                Logger.info("Auto update disabled, skipping")
                return Result.success()
            }

            Logger.info("Starting scheduled update check")
            val manager = UpdateManager(applicationContext)
            val response = manager.checkForUpdatesBlocking()

            if (response?.updateAvailable == true) {
                Logger.info("Update available: ${response.latestVersion.versionName}")
                UpdateNotificationManager.showUpdateAvailable(
                    applicationContext,
                    response.latestVersion.versionName
                )
                prefs.addUpdateEvent("Найдена версия ${response.latestVersion.versionName}")

                if (response.updateRequired) {
                    manager.downloadUpdate(response.latestVersion)
                }
                prefs.saveLastUpdateTime(System.currentTimeMillis())
            } else {
                Logger.info("No updates available")
                prefs.saveLastUpdateTime(System.currentTimeMillis())
            }
            Result.success()
        } catch (e: Exception) {
            Logger.error("Error in update check worker", e)
            Result.retry()
        }
    }
}
