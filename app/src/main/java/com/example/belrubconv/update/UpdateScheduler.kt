package com.example.belrubconv.update

import android.content.Context
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import com.example.belrubconv.utils.Logger
import java.util.concurrent.TimeUnit

class UpdateScheduler(private val context: Context) {
    
    companion object {
        private const val TAG = "UpdateScheduler"
        private const val UPDATE_CHECK_INTERVAL = 24L // 24 hours
        private const val UPDATE_CHECK_WORK_TAG = "update_check"
    }
    
    fun schedulePeriodicUpdateChecks() {
        Logger.info("Scheduling periodic update checks")
        
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()
        
        val updateCheckRequest = PeriodicWorkRequest.Builder(
            UpdateCheckWorker::class.java,
            UPDATE_CHECK_INTERVAL,
            TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .setInitialDelay(1, TimeUnit.HOURS) // First check after 1 hour
            .addTag(UPDATE_CHECK_WORK_TAG)
            .build()
        
        WorkManager.getInstance(context).enqueue(updateCheckRequest)
        Logger.info("Periodic update checks scheduled")
    }
    
    fun cancelScheduledUpdateChecks() {
        Logger.info("Cancelling scheduled update checks")
        WorkManager.getInstance(context).cancelAllWorkByTag(UPDATE_CHECK_WORK_TAG)
    }
    
    fun checkForUpdatesNow() {
        Logger.info("Triggering immediate update check")
        
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        
        val updateCheckRequest = androidx.work.OneTimeWorkRequestBuilder<UpdateCheckWorker>()
            .setConstraints(constraints)
            .addTag(UPDATE_CHECK_WORK_TAG)
            .build()
        
        WorkManager.getInstance(context).enqueue(updateCheckRequest)
    }
    
    fun isUpdateCheckScheduled(): Boolean {
        val workManager = WorkManager.getInstance(context)
        val workInfos = workManager.getWorkInfosByTag(UPDATE_CHECK_WORK_TAG).get()
        
        return workInfos.any { it.state == androidx.work.WorkInfo.State.RUNNING || 
                              it.state == androidx.work.WorkInfo.State.ENQUEUED }
    }
    
    fun getUpdateCheckStatus(): androidx.work.WorkInfo.State? {
        val workManager = WorkManager.getInstance(context)
        val workInfos = workManager.getWorkInfosByTag(UPDATE_CHECK_WORK_TAG).get()
        
        return workInfos.firstOrNull()?.state
    }
}