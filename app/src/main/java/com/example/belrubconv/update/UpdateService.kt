package com.example.belrubconv.update

import android.app.job.JobParameters
import android.app.job.JobService
import com.example.belrubconv.utils.Logger

class UpdateService : JobService() {

    private lateinit var updateManager: UpdateManager

    override fun onCreate() {
        super.onCreate()
        updateManager = UpdateManager(applicationContext)
    }

    override fun onStartJob(jobId: Int): Boolean {
        Logger.info("UpdateService running, jobId: $jobId")

        val prefs = UpdatePreferencesManager(applicationContext)
        val lastCheck = prefs.getLastUpdateTime()
        val now = System.currentTimeMillis()

        // Check if enough time has passed since last check
        if (now - lastCheck < UpdateManager.UPDATE_CHECK_INTERVAL) {
            jobFinished(null, false)
            return false
        }

        // Check for updates
        val updateCheckResult = updateManager.checkForUpdates()

        // If update is available, download it
        if (updateCheckResult != null && updateCheckResult.updateAvailable) {
            Logger.info("Update available: ${updateCheckResult.latestVersion.versionName}")
            updateManager.downloadUpdate(updateCheckResult.latestVersion)
        }

        // Update last check time
        prefs.saveLastUpdateTime(now)

        jobFinished(null, false)
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        Logger.info("UpdateService stopped")
        return false
    }

    override fun onInterrupt() {
        Logger.info("UpdateService interrupted")
    }

    @Suppress("DEPRECATION")
    private fun jobFinished(params: JobParameters?, wantsReschedule: Boolean) {
        if (params != null) {
            jobFinished(params, wantsReschedule)
        }
    }
}