package com.example.belrubconv.update

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.belrubconv.utils.Logger
import java.util.concurrent.TimeUnit

class UpdateScheduler(private val context: Context) {

    companion object {
        private const val UPDATE_CHECK_WORK = "belrubconv_update_check"
        private const val UPDATE_CHECK_INTERVAL_HOURS = 24L
    }

    fun schedulePeriodicUpdateChecks() {
        Logger.info("Scheduling periodic update checks")

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        val request = PeriodicWorkRequestBuilder<UpdateCheckWorker>(
            UPDATE_CHECK_INTERVAL_HOURS,
            TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .setInitialDelay(1, TimeUnit.HOURS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UPDATE_CHECK_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun scheduleUpdateChecks(context: Context = this.context) {
        schedulePeriodicUpdateChecks()
    }

    fun cancelScheduledUpdateChecks() {
        WorkManager.getInstance(context).cancelUniqueWork(UPDATE_CHECK_WORK)
    }

    fun checkForUpdatesNow() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<UpdateCheckWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            UPDATE_CHECK_WORK + "_now",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
