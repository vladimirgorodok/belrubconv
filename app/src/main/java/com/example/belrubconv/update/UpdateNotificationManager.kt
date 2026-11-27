package com.example.belrubconv.update

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.job.JobInfo
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.belrubconv.utils.Logger

class UpdateNotificationManager {

    companion object {
        private const val CHANNEL_ID = "update_notifications"
        private const val CHANNEL_NAME = "Обновления"
        private const val NOTIFICATION_ID = 1001

        fun createNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE低
                ).apply {
                    description = "Уведомления о обновлениях приложения"
                    enableLights(true)
                    lightColor = 0xFF4A90E2.toInt()
                    enableVibration(true)
                    vibrationPattern = longArrayOf(100, 200, 100, 200)
                }

                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.createNotificationChannel(channel)
            }
        }

        fun showUpdateNotification(context: Context, version: String) {
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setContentTitle("Обновление доступно")
                .setContentText("Версия $version доступна для скачивания")
                .setSmallIcon(android.R.drawable.ic_menu_agenda)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(NOTIFICATION_ID, notification)
        }

        fun showUpdateComplete(context: Context) {
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setContentTitle("Обновление установлено")
                .setContentText("Обновление успешно установлено")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build()

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(NOTIFICATION_ID + 1, notification)
        }

        fun showErrorNotification(context: Context, message: String) {
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setContentTitle("Ошибка")
                .setContentText(message)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(NOTIFICATION_ID + 2, notification)
        }
    }
}