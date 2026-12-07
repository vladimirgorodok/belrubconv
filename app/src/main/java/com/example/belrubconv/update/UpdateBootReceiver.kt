package com.example.belrubconv.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.belrubconv.utils.Logger

class UpdateBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                Logger.info("UpdateBootReceiver: ${intent.action}")
                UpdateScheduler(context).schedulePeriodicUpdateChecks()
            }
        }
    }
}
