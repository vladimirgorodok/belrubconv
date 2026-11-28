package com.example.belrubconv.update

import android.content.Context
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import com.example.belrubconv.utils.Logger
import java.util.concurrent.TimeUnit

class UpdateDownloadManager(private val context: Context) {
    
    companion object {
        private const val TAG = "UpdateDownloadManager"
        private const val DOWNLOAD_WORK_TAG = "update_download"
    }
    
    fun startDownload(downloadUrl: String, versionName: String): String {
        Logger.info("Starting download for version: $versionName")
        
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()
        
        val downloadRequest = OneTimeWorkRequest.Builder(UpdateDownloadWorker::class.java)
            .setConstraints(constraints)
            .setInputData(
                androidx.work.Data.Builder()
                    .putString("download_url", downloadUrl)
                    .putString("version_name", versionName)
                    .build()
            )
            .addTag(DOWNLOAD_WORK_TAG)
            .build()
        
        WorkManager.getInstance(context).enqueue(downloadRequest)
        Logger.info("Download request enqueued with ID: ${downloadRequest.id}")
        
        return downloadRequest.id.toString()
    }
    
    fun cancelDownload(downloadId: String) {
        Logger.info("Cancelling download: $downloadId")
        val id = try {
            java.util.UUID.fromString(downloadId)
        } catch (e: Exception) {
            Logger.error("Invalid download ID: $downloadId")
            return
        }
        WorkManager.getInstance(context).cancelWorkById(id)
    }
    
    fun getDownloadStatus(downloadId: String): androidx.work.WorkInfo.State? {
        return try {
            val workInfos = WorkManager.getInstance(context)
                .getWorkInfosForUniqueWork(downloadId)
                .get()
            
            workInfos.firstOrNull()?.state
        } catch (e: Exception) {
            Logger.error("Error getting download status", e)
            null
        }
    }
    
    fun isDownloadInProgress(): Boolean {
        return try {
            val workInfos = WorkManager.getInstance(context)
                .getWorkInfosByTag(DOWNLOAD_WORK_TAG)
                .get()
            
            workInfos.any { it.state == androidx.work.WorkInfo.State.RUNNING }
        } catch (e: Exception) {
            Logger.error("Error checking download status", e)
            false
        }
    }
    
    fun getDownloadProgress(downloadId: String): Int {
        // In real implementation, this would track actual download progress
        return 0
    }
}