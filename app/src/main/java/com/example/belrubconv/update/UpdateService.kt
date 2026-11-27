package com.example.belrubconv.update

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import com.example.belrubconv.utils.Logger

class UpdateService : android.app.JobService() {

    private var lastCheckTime: Long = 0L

    override fun onStartJob(jobId: Int): Boolean {
        Logger.info("UpdateService running, jobId: $jobId")

        val prefs = UpdatePreferencesManager(applicationContext)
        val lastCheck = prefs.getLastUpdateTime()
        val now = System.currentTimeMillis()

        // Check if enough time has passed since last check
        if (now - lastCheck < UpdateManager.UPDATE_CHECK_INTERVAL) {
            JobCompletion(jobId).run {
                finish()
                return false
            }
            return false
        }

        // Check for updates
        UpdateManager.checkForUpdates()
        val updateCheckResult = UpdateManager.checkForUpdates()

        // If update is available, download it
        if (updateCheckResult != null && updateCheckResult.updateAvailable) {
            Logger.info("Update available: ${updateCheckResult.latestVersion.versionName}")
            UpdateManager.downloadUpdate(updateCheckResult.latestVersion)
        }

        // Update last check time
        prefs.saveLastUpdateTime(now)

        JobCompletion(jobId).run {
            finish()
            return false
        }
        return true
    }

    override fun onInterrupt() {
        Logger.info("UpdateService interrupted")
    }
}