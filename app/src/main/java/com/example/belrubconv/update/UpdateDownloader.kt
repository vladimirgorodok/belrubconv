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
import kotlinx.coroutines.*

class UpdateDownloader {
    
    companion object {
        private const val TAG = "UpdateDownloader"
        private var isDownloading = false
        private var downloadProgressListener: ((Int) -> Unit)? = null
        
        fun downloadUpdate(
            context: Context,
            downloadUrl: String,
            onProgress: (Int) -> Unit,
            onComplete: (File) -> Unit
        ) {
            if (isDownloading) {
                Log.w(TAG, "Download already in progress")
                return
            }
            
            isDownloading = true
            downloadProgressListener = onProgress
            
            val tempFile = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "BelRubConv_latest.apk"
            )
            
            try {
                downloadAPK(context, downloadUrl, tempFile, onComplete)
            } catch (e: Exception) {
                Log.e(TAG, "Download failed", e)
                isDownloading = false
            }
        }
        
        private fun downloadAPK(
            context: Context,
            urlString: String,
            outputFile: File,
            onComplete: (File) -> Unit
        ) {
            Thread(Runnable {
                try {
                    val url = URL(urlString)
                    val connection = url.openConnection() as HttpURLConnection
                    connection.connect()
                    
                    val totalSize = connection.contentLength
                    val inputStream = connection.inputStream
                    val outputStream = FileOutputStream(outputFile)
                    
                    val bufferSize = 1024 * 1024
                    val buffer = ByteArray(bufferSize)
                    var bytesRead = 0
                    var downloaded = 0
                    
                    while (true) {
                        val bytesReadCount = inputStream.read(buffer)
                        if (bytesReadCount == -1) break
                        
                        outputStream.write(buffer, 0, bytesReadCount)
                        downloaded += bytesReadCount
                        
                        val progress = (downloaded.toFloat() / totalSize.toFloat()) * 100f
                        downloadProgressListener?.invoke(((progress * 100).toInt()))
                    }
                    
                    outputStream.flush()
                    outputStream.close()
                    inputStream.close()
                    
                    Log.d(TAG, "Download complete: ${outputFile.absolutePath}")
                    onComplete(outputFile)
                    
                } catch (e: Exception) {
                    Log.e(TAG, "Download failed", e)
                    if (outputFile.exists()) {
                        outputFile.delete()
                    }
                } finally {
                    isDownloading = false
                    downloadProgressListener = null
                }
            }).start()
        }
        
        fun cancelDownload() {
            isDownloading = false
        }
        
        fun isDownloading(): Boolean {
            return isDownloading
        }
        
        fun getDownloadedApkFile(): File? {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS
            )
            return File(downloadsDir, "BelRubConv_latest.apk")
        }
        
        fun getDownloadedApkPath(): String? {
            val file = getDownloadedApkFile()
            return file?.path
        }
    }
}