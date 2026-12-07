package com.example.belrubconv.update

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.belrubconv.BuildConfig
import com.example.belrubconv.utils.Logger
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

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

/**
 * Проверяет обновления по последнему GitHub Release репозитория
 * и скачивает APK через системный DownloadManager.
 *
 * Сетевые методы помечены suspend и всегда выполняются на IO-диспетчере,
 * чтобы не ронять приложение NetworkOnMainThreadException.
 */
class UpdateManager(private val context: Context) {

    companion object {
        private const val GITHUB_REPO = "vladimirgorodok/belrubconv"
        private const val RELEASES_URL = "https://api.github.com/repos/$GITHUB_REPO/releases/latest"
        private const val APK_FILE_NAME = "BelRubConv-update.apk"
        private const val APK_MIME_TYPE = "application/vnd.android.package-archive"
        private const val CONNECT_TIMEOUT_MS = 15_000
        private const val READ_TIMEOUT_MS = 15_000

        const val UPDATE_CHECK_INTERVAL: Long = 24 * 60 * 60 * 1000L // 24 часа
    }

    private val gson = Gson()
    private val packageManager: PackageManager = context.packageManager

    private data class GithubAsset(
        val name: String? = null,
        val browser_download_url: String? = null
    )

    private data class GithubRelease(
        val tag_name: String? = null,
        val name: String? = null,
        val body: String? = null,
        val draft: Boolean = false,
        val prerelease: Boolean = false,
        val assets: List<GithubAsset>? = null
    )

    suspend fun checkForUpdates(): UpdateResponse? = withContext(Dispatchers.IO) {
        checkForUpdatesBlocking()
    }

    /** Для Worker/JobService: вызывать только с фонового потока. */
    fun checkForUpdatesBlocking(): UpdateResponse? {
        return try {
            Logger.info("Checking for updates...")

            val currentVersion = getCurrentVersion()
            val latestVersion = fetchLatestVersion() ?: return null

            val updateAvailable = isVersionNewer(latestVersion.versionName, currentVersion.versionName)
            val updateRequired = latestVersion.forceUpdate ||
                (latestVersion.minVersion != null && currentVersion.versionCode < latestVersion.minVersion)

            UpdateResponse(
                currentVersion = currentVersion,
                latestVersion = latestVersion,
                updateAvailable = updateAvailable,
                updateRequired = updateRequired
            )
        } catch (e: Exception) {
            Logger.error("Error checking for updates", e)
            null
        }
    }

    private fun getCurrentVersion(): AppVersion {
        val packageInfo = packageManager.getPackageInfo(context.packageName, 0)
        return AppVersion(
            versionCode = packageInfo.versionCode,
            versionName = packageInfo.versionName ?: BuildConfig.VERSION_NAME,
            downloadUrl = "",
            changelog = ""
        )
    }

    private fun fetchLatestVersion(): AppVersion? {
        val connection = URL(RELEASES_URL).openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = CONNECT_TIMEOUT_MS
        connection.readTimeout = READ_TIMEOUT_MS
        connection.setRequestProperty("Accept", "application/vnd.github+json")
        connection.setRequestProperty("User-Agent", "BelRubConv/${BuildConfig.VERSION_NAME}")

        try {
            connection.connect()
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                Logger.warning("Update server responded with ${connection.responseCode}")
                return null
            }

            val release = connection.inputStream.reader().use {
                gson.fromJson(it, GithubRelease::class.java)
            } ?: return null

            if (release.draft || release.prerelease) return null

            val versionName = release.tag_name?.removePrefix("v")?.trim().orEmpty()
            if (versionName.isEmpty()) return null

            val apkAsset = release.assets
                ?.firstOrNull { it.name?.lowercase(Locale.US)?.endsWith(".apk") == true }
                ?: return null
            val downloadUrl = apkAsset.browser_download_url ?: return null

            return AppVersion(
                versionCode = versionCodeOf(versionName),
                versionName = versionName,
                downloadUrl = downloadUrl,
                changelog = release.body.orEmpty()
            )
        } finally {
            connection.disconnect()
        }
    }

    fun downloadUpdate(update: AppVersion) {
        if (update.downloadUrl.isBlank()) {
            Logger.warning("Empty update download URL")
            return
        }

        Logger.info("Starting download of update: ${update.versionName}")

        // DownloadManager не перезаписывает существующий файл.
        apkFile().delete()

        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val request = DownloadManager.Request(Uri.parse(update.downloadUrl))
            .setTitle("BelRubConv ${update.versionName}")
            .setDescription("Скачивание обновления")
            .setMimeType(APK_MIME_TYPE)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, APK_FILE_NAME)

        val downloadId = downloadManager.enqueue(request)
        saveDownloadId(downloadId)
        Logger.info("Download started with ID: $downloadId")
    }

    fun isUpdateDownloaded(): Boolean {
        val downloadId = getDownloadId() ?: return apkFile().exists()
        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val cursor = downloadManager.query(DownloadManager.Query().setFilterById(downloadId))
        return try {
            if (cursor.moveToFirst()) {
                val statusIndex = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                statusIndex >= 0 && cursor.getInt(statusIndex) == DownloadManager.STATUS_SUCCESSFUL
            } else {
                false
            }
        } finally {
            cursor.close()
        }
    }

    /**
     * Запускает установку скачанного APK. На Android 8+ приложение сначала
     * должно получить разрешение «Установка неизвестных приложений».
     */
    fun installUpdate() {
        Logger.info("Installing update...")

        val apkFile = apkFile()
        if (!apkFile.exists()) {
            Logger.warning("Update APK not found: ${apkFile.absolutePath}")
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !packageManager.canRequestPackageInstalls()
        ) {
            requestInstallPermission()
            return
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, APK_MIME_TYPE)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Logger.error("Error installing APK", e)
        }
    }

    private fun requestInstallPermission() {
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (e: Exception) {
            Logger.error("Cannot open install permission settings", e)
        }
    }

    fun isUpdateRequired(): Boolean {
        return getUpdateInfo()?.updateRequired ?: false
    }

    fun getUpdateInfo(): UpdateResponse? = checkForUpdatesBlocking()

    fun getApkFile(): File? = apkFile().takeIf { it.exists() }

    fun clearDownloadData() {
        context.getSharedPreferences("UpdatePrefs", Context.MODE_PRIVATE).edit().clear().apply()
        apkFile().delete()
    }

    fun deleteOldApkFiles() {
        val apkFile = apkFile()
        if (apkFile.exists()) {
            apkFile.delete()
            Logger.info("Deleted old APK file: ${apkFile.name}")
        }
    }

    private fun apkFile(): File {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: File(context.filesDir, "downloads").apply { mkdirs() }
        return File(dir, APK_FILE_NAME)
    }

    private fun saveDownloadId(downloadId: Long) {
        context.getSharedPreferences("UpdatePrefs", Context.MODE_PRIVATE)
            .edit()
            .putLong("last_download_id", downloadId)
            .apply()
    }

    private fun getDownloadId(): Long? {
        val prefs = context.getSharedPreferences("UpdatePrefs", Context.MODE_PRIVATE)
        return prefs.getLong("last_download_id", -1L).takeIf { it != -1L }
    }

    private fun versionCodeOf(versionName: String): Int {
        val parts = versionName.split('.', '-').mapNotNull { it.toIntOrNull() }
        val major = parts.getOrElse(0) { 0 }
        val minor = parts.getOrElse(1) { 0 }
        val patch = parts.getOrElse(2) { 0 }
        return major * 10_000 + minor * 100 + patch
    }

    private fun isVersionNewer(latest: String, current: String): Boolean {
        val latestParts = latest.split('.', '-').mapNotNull { it.toIntOrNull() }
        val currentParts = current.split('.', '-').mapNotNull { it.toIntOrNull() }
        for (index in 0 until maxOf(latestParts.size, currentParts.size)) {
            val latestPart = latestParts.getOrElse(index) { 0 }
            val currentPart = currentParts.getOrElse(index) { 0 }
            if (latestPart != currentPart) return latestPart > currentPart
        }
        return false
    }
}
