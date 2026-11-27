package com.example.belrubconv.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.example.belrubconv.BuildConfig
import com.example.belrubconv.utils.Logger
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

class UpdateActivity : AppCompatActivity() {

    private var currentVersion: String = "1.0.0"
    private var latestVersion: String = "1.0.0"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update)

        // Get version info from intent
        val versionCode = intent.getIntExtra("version_code", 0)
        val versionName = intent.getStringExtra("version_name") ?: "1.0.0"

        currentVersion = versionName
        latestVersion = versionName

        // Check for updates
        checkForUpdates()
    }

    private fun checkForUpdates() {
        // Check for new updates via API
        // If a new version is found, show download notification
        val updateManager = UpdateManager(this)
        val updateInfo = updateManager.checkForUpdates()

        if (updateInfo != null) {
            if (updateInfo.versionCode > currentVersion.toInt()) {
                // Update available
                Toast.makeText(this, "Обновление доступно: ${updateInfo.versionName}", Toast.LENGTH_LONG).show()
                // Show download button
                findViewById<Button>(R.id.downloadButton)?.visibility = View.VISIBLE
                findViewById<Button>(R.id.installButton)?.visibility = View.VISIBLE
            }
        } else {
            Toast.makeText(this, "Обновлений нет", Toast.LENGTH_SHORT).show()
            findViewById<Button>(R.id.downloadButton)?.visibility = View.GONE
            findViewById<Button>(R.id.installButton)?.visibility = View.GONE
        }
    }

    fun downloadUpdate() {
        // Download the APK
        val updateManager = UpdateManager(this)
        updateManager.downloadUpdate(currentVersion)

        // Show download progress
        val progressDialog = android.app.AlertDialog.Builder(this)
            .setTitle("Скачивание обновления")
            .setMessage("Скачивание обновления...")
            .setCancelable(false)
            .setView(android.widget.LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                val progressBar = android.widget.ProgressBar(this)
                addView(progressBar)
            })
            .create()

        progressDialog.show()

        // Simulate download progress
        Thread(Runnable {
            for (i in 1..100 step 10) {
                Log.d("Update", "Download progress: $i%")
                Thread.sleep(100)
            }
            progressDialog.dismiss()
            // Install the downloaded file
            val apkFile = updateManager.getDownloadedFile()
            if (apkFile != null) {
                installUpdate(apkFile)
            }
        }).start()
    }

    private fun installUpdate(file: File) {
        // Install the downloaded APK
        val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)

        val intent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
            data = uri
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        }

        startActivity(intent)

        // Finish the activity
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Clean up any downloaded files
        val apkFile = UpdateHelper.getDownloadedFile(this)
        apkFile?.delete()
    }
}