package com.example.belrubconv.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.belrubconv.utils.Logger

class UpdateBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        Logger.info("UpdateBootReceiver triggered")

        // Schedule periodic updates using WorkManager
        val scheduler = UpdateScheduler(context)
        scheduler.schedulePeriodicUpdateChecks()
    }
}