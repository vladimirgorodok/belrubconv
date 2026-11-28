package com.example.belrubconv.update

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.belrubconv.R
import com.example.belrubconv.utils.Logger

class UpdateNotificationManager(private val context: Context) {

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun showDownloadNotification(progress: Int) {
        val channelId = "update_download"
        createNotificationChannel(channelId, "Обновление")

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Скачивание обновления")
            .setContentText("Прогресс: $progress%")
            .setProgress(100, progress, false)
            .build()

        notificationManager.notify(DOWNLOAD_NOTIFICATION_ID, notification)
    }

    fun showCompleteNotification() {
        val channelId = "update_complete"
        createNotificationChannel(channelId, "Обновление завершено")

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Обновление готово")
            .setContentText("Нажмите для установки")
            .setAutoCancel(true)
            .build()

        notificationManager.notify(COMPLETE_NOTIFICATION_ID, notification)
    }

    @SuppressLint("NewApi")
    private fun createNotificationChannel(channelId: String, channelName: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_LOW
            )
            notificationManager.createNotificationChannel(channel)
        }
    }

    companion object {
        private const val DOWNLOAD_NOTIFICATION_ID = 1001
        private const val COMPLETE_NOTIFICATION_ID = 1002
    }
}