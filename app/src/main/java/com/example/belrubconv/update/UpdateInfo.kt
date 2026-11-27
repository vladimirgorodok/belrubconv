package com.example.belrubconv.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.util.Log
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

object UpdateManager {

    private const val TAG = "UpdateManager"
    private const val VERSION_CODE = 1
    private const val VERSION_NAME = "1.0.0"

    fun checkForUpdates(context: Context): UpdateInfo? {
        try {
            val url = URL("https://update.belrubconv.com/version")
            val connection = url.openConnection() as HttpURLConnection
            connection.connect()

            val inputStream = connection.inputStream
            val gson = com.google.gson.Gson()
            val json = inputStream.bufferedReader().readText()
            val version = gson.fromJson(json, UpdateInfo::class.java)

            Log.d(TAG, "Update info: ${version.versionName}")
            return version
        } catch (e: Exception) {
            Log.e(TAG, "Error checking for updates", e)
            return null
        }
    }

    fun downloadUpdate(context: Context, updateInfo: UpdateInfo) {
        try {
            val url = URL(updateInfo.downloadUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.connect()

            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val apkFile = File(downloadsDir, "BelRubConv_${updateInfo.versionName}.apk")

            val inputStream = connection.inputStream
            val outputStream = FileOutputStream(apkFile)

            val buffer = ByteArray(1024 * 1024)
            var bytesRead: Int

            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                outputStream.write(buffer, 0, bytesRead)
            }

            outputStream.close()
            inputStream.close()

            Log.d(TAG, "Downloaded: ${apkFile.absolutePath}")

            // Save version info
            val prefs = UpdatePreferencesManager(context)
            prefs.saveLastDownloadedVersion(updateInfo.versionName)

            return apkFile
        } catch (e: Exception) {
            Log.e(TAG, "Error downloading update", e)
            return null
        }
    }

    fun installUpdate(context: Context, file: File) {
        if (!file.exists()) {
            Log.e(TAG, "Update file does not exist")
            return
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_VIEW).apply {
           .setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        }

        try {
            context.startActivity(intent)
            Log.d(TAG, "Update installation started")
        } catch (e: Exception) {
            Log.e(TAG, "Error installing update", e)
        }
    }

    fun isUpdateAvailable(context: Context): Boolean {
        val latestVersion = checkForUpdates(context)
        return latestVersion?.versionCode ?: 0 > VERSION_CODE
    }
}

data class UpdateInfo(
    val versionName: String,
    val versionCode: Int,
    val downloadUrl: String,
    val changelog: String,
    val forceUpdate: Boolean = false,
    val minVersion: Int? = null
)