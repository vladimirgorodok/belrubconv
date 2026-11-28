package com.example.belrubconv.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.util.Log
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

object UpdateHelper {

    private const val TAG = "UpdateHelper"

    fun downloadUpdateFile(context: Context, urlString: String, fileName: String): File? {
        return try {
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            connection.connect()

            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(downloadsDir, fileName)

            val inputStream = connection.inputStream
            val outputStream = FileOutputStream(file)

            val buffer = ByteArray(1024 * 1024)
            var bytesRead: Int

            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                outputStream.write(buffer, 0, bytesRead)
            }

            outputStream.close()
            inputStream.close()

            Log.d(TAG, "Downloaded: ${file.absolutePath}")
            file
        } catch (e: Exception) {
            Log.e(TAG, "Error downloading update", e)
            null
        }
    }

    fun installUpdate(context: Context, file: File) {
        if (!file.exists()) {
            Log.e(TAG, "Update file does not exist")
            return
        }

        val intent = Intent(Intent.ACTION_VIEW).apply {
            dataAndType = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            type = "application/vnd.android.package-archive"
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        }

        try {
            context.startActivity(intent)
            Log.d(TAG, "Update installation started")
        } catch (e: Exception) {
            Log.e(TAG, "Error installing update", e)
        }
    }

    fun getDownloadedFile(context: Context): File? {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        return File(downloadsDir, "BelRubConv_latest.apk")
    }

    fun getUpdateInfo(context: Context): Map<String, String>? {
        return try {
            val url = URL("https://update.belrubconv.com/info")
            val connection = url.openConnection() as HttpURLConnection
            connection.connect()

            val inputStream = connection.inputStream
            val reader = inputStream.bufferedReader()
            val json = reader.readText()
            reader.close()

            val jsonObject = com.google.gson.JsonParser.parseString(json).asJsonObject
            // Log entries
            Log.d(TAG, "Version: ${jsonObject.get("version")?.asString}")
            Log.d(TAG, "Download URL: ${jsonObject.get("download_url")?.asString}")

            mapOf(
                "version" to jsonObject.get("version")?.asString ?: "unknown",
                "download_url" to jsonObject.get("download_url")?.asString ?: "",
                "changelog" to jsonObject.get("changelog")?.asString ?: "",
                "force_update" to jsonObject.get("force_update")?.asString ?: "false"
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error getting update info", e)
            null
        }
    }
}