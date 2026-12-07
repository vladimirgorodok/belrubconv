package com.example.belrubconv.update

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.belrubconv.MainActivity
import com.example.belrubconv.R

/**
 * Каналы и уведомления системы обновлений.
 * Каналы создаются заранее (в Application/Activity), т.к. начиная с Android 8
 * уведомление без существующего канала просто не показывается.
 */
object UpdateNotificationManager {

    const val CHANNEL_UPDATE = "update_channel"
    private const val UPDATE_NOTIFICATION_ID = 1001

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_UPDATE,
            "Обновления приложения",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Уведомления о доступных обновлениях BelRubConv"
        }
        manager.createNotificationChannel(channel)
    }

    fun showUpdateAvailable(context: Context, versionName: String) {
        createChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_UPDATE)
            .setSmallIcon(R.drawable.ic_update)
            .setContentTitle("Доступно обновление")
            .setContentText("Версия $versionName готова к установке")
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(UPDATE_NOTIFICATION_ID, notification)
    }
}
