package com.example.belrubconv.update

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import com.example.belrubconv.BuildConfig
import com.example.belrubconv.utils.Logger
import com.example.belrubconv.utils.NotificationUtils
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.InputStreamReader
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

data class AppVersion(
    val versionCode: Int,
    val versionName: String,
    val downloadUrl: String,
    val changelog: String,
    val forceUpdate: Boolean = false,
    val minVersion: Int? = null
)

data class UpdateResponse(
    val currentVersion: AppVersion,
    val latestVersion: AppVersion,
    val updateAvailable: Boolean,
    val updateRequired: Boolean
)

class UpdateManager(private val context: Context) {
    
    companion object {
        private const val TAG = "UpdateManager"
        private const val UPDATE_SERVER_URL = "https://your-update-server.com/api/version"
        private const val APK_FILE_NAME = "BelRubConv.apk"
        private const val APK_MIME_TYPE = "application/vnd.android.package-archive"

        const val UPDATE_CHECK_INTERVAL: Long = 24 * 60 * 60 * 1000L // 24 hours
    }
    
    private val gson = Gson()
    private val packageManager: PackageManager = context.packageManager
    
    fun checkForUpdates(): UpdateResponse? {
        return try {
            Logger.info("Checking for updates...")
            
            // Get current version info
            val currentVersion = getCurrentVersion()
            
            // Fetch latest version from server
            val latestVersion = fetchLatestVersion()
            
            if (latestVersion != null) {
                val updateAvailable = isUpdateAvailable(currentVersion, latestVersion)
                val updateRequired = latestVersion.forceUpdate || 
                    (latestVersion.minVersion != null && currentVersion.versionCode < latestVersion.minVersion)
                
                UpdateResponse(
                    currentVersion = currentVersion,
                    latestVersion = latestVersion,
                    updateAvailable = updateAvailable,
                    updateRequired = updateRequired
                )
            } else {
                Logger.warning("Failed to fetch latest version")
                null
            }
        } catch (e: Exception) {
            Logger.error("Error checking for updates", e)
            null
        }
    }
    
    private fun getCurrentVersion(): AppVersion {
        val packageInfo = packageManager.getPackageInfo(context.packageName, 0)
        return AppVersion(
            versionCode = packageInfo.versionCode,
            versionName = packageInfo.versionName,
            downloadUrl = "",
            changelog = ""
        )
    }
    
    private fun fetchLatestVersion(): AppVersion? {
        return try {
            val url = URL(UPDATE_SERVER_URL)
            val connection = url.openConnection()
            connection.connect()
            
            val reader = InputStreamReader(connection.getInputStream())
            val type = object : TypeToken<AppVersion>() {}.type
            gson.fromJson(reader, type)
        } catch (e: Exception) {
            Logger.error("Error fetching latest version", e)
            null
        }
    }
    
    private fun isUpdateAvailable(current: AppVersion, latest: AppVersion): Boolean {
        return latest.versionCode > current.versionCode
    }
    
    fun downloadUpdate(update: AppVersion) {
        Logger.info("Starting download of update: ${update.versionName}")
        
        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val request = DownloadManager.Request(Uri.parse(update.downloadUrl))
        
        request.setTitle("BelRubConv Обновление")
        request.setDescription("Скачивание версии ${update.versionName}")
        request.setMimeType(APK_MIME_TYPE)
        request.setDestinationInExternalPublicDir(
            Environment.DIRECTORY_DOWNLOADS,
            APK_FILE_NAME
        )
        
        // Show notification for download progress
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        
        val downloadId = downloadManager.enqueue(request)
        Logger.info("Download started with ID: $downloadId")
        
        // Save download ID for later reference
        saveDownloadId(downloadId)
        
        // Show notification
        NotificationUtils.showRateUpdateNotification(context, 0.0) // Placeholder notification
    }
    
    fun installUpdate() {
        Logger.info("Installing update...")
        
        val downloadId = getDownloadId()
        if (downloadId == null) {
            Logger.warning("No download ID found")
            return
        }
        
        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val query = DownloadManager.Query()
        query.setFilterById(downloadId)
        
        val cursor = downloadManager.query(query)
        if (cursor.moveToFirst()) {
            val columnIndex = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
            val status = cursor.getInt(columnIndex)
            
            if (status == DownloadManager.STATUS_SUCCESSFUL) {
                val columnIndex = cursor.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI)
                val localUri = cursor.getString(columnIndex)
                
                if (localUri != null) {
                    val apkFile = File(Uri.parse(localUri).path)
                    installApk(apkFile)
                }
            }
        }
        cursor.close()
    }
    
    private fun installApk(apkFile: File) {
        Logger.info("Installing APK: ${apkFile.absolutePath}")
        
        val intent = Intent(Intent.ACTION_VIEW)
        intent.setDataAndType(
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            ),
            APK_MIME_TYPE
        )
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Logger.error("Error installing APK", e)
            NotificationUtils.showErrorNotification(
                context,
                "Ошибка установки обновления: ${e.message}"
            )
        }
    }
    
    private fun saveDownloadId(downloadId: Long) {
        val prefs = context.getSharedPreferences("UpdatePrefs", Context.MODE_PRIVATE)
        prefs.edit().putLong("last_download_id", downloadId).apply()
    }
    
    private fun getDownloadId(): Long? {
        val prefs = context.getSharedPreferences("UpdatePrefs", Context.MODE_PRIVATE)
        return prefs.getLong("last_download_id", -1L).takeIf { it != -1L }
    }
    
    fun clearDownloadData() {
        val prefs = context.getSharedPreferences("UpdatePrefs", Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }
    
    fun isUpdateRequired(): Boolean {
        val updateResponse = checkForUpdates()
        return updateResponse?.updateRequired ?: false
    }
    
    fun getUpdateInfo(): UpdateResponse? {
        return checkForUpdates()
    }
    
    fun getApkFile(): File? {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val apkFile = File(downloadsDir, APK_FILE_NAME)
        return if (apkFile.exists()) apkFile else null
    }
    
    fun deleteOldApkFiles() {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val apkFile = File(downloadsDir, APK_FILE_NAME)
        
        if (apkFile.exists() && apkFile.name != APK_FILE_NAME) {
            apkFile.delete()
            Logger.info("Deleted old APK file: ${apkFile.name}")
        }
    }
}