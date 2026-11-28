package com.example.belrubconv.update

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.belrubconv.R
import com.example.belrubconv.utils.Logger
import java.io.File

class UpdateActivity : AppCompatActivity() {

    private var currentVersion: String = "1.0.0"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update)

        // Get version info from intent
        val versionName = intent.getStringExtra("version_name") ?: "1.0.0"
        currentVersion = versionName

        // Check for updates
        checkForUpdates()
    }

    private fun checkForUpdates() {
        val updateManager = UpdateManager(this)
        val updateInfo = updateManager.checkForUpdates()

        if (updateInfo != null) {
            if (updateInfo.updateAvailable) {
                Toast.makeText(this, "Обновление доступно: ${updateInfo.latestVersion.versionName}", Toast.LENGTH_LONG).show()
                findViewById<Button>(R.id.downloadButton)?.visibility = View.VISIBLE
                findViewById<Button>(R.id.installButton)?.visibility = View.VISIBLE
            } else {
                Toast.makeText(this, "Текущая версия актуальна", Toast.LENGTH_SHORT).show()
                findViewById<Button>(R.id.downloadButton)?.visibility = View.GONE
                findViewById<Button>(R.id.installButton)?.visibility = View.GONE
            }
        } else {
            Toast.makeText(this, "Ошибка проверки обновлений", Toast.LENGTH_SHORT).show()
        }
    }

    fun downloadUpdate() {
        val updateManager = UpdateManager(this)
        val response = updateManager.checkForUpdates()

        if (response != null && response.updateAvailable) {
            updateManager.downloadUpdate(response.latestVersion)
        }

        // Show download progress
        val progressDialog = android.app.AlertDialog.Builder(this)
            .setTitle("Скачивание обновления")
            .setMessage("Скачивание обновления...")
            .setCancelable(false)
            .setView(android.widget.ProgressBar(this))
            .create()

        progressDialog.show()

        // Simulate download progress
        Thread {
            for (i in 1..100 step 10) {
                Logger.info("Download progress: $i%")
                Thread.sleep(100)
            }
            progressDialog.dismiss()
            // Install the downloaded file
            val apkFile = updateManager.getApkFile()
            if (apkFile != null) {
                installUpdate(apkFile)
            }
        }.start()
    }

    private fun installUpdate(file: File) {
        val uri = androidx.core.content.FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)

        val intent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
            data = uri
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        }

        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        val updateHelper = UpdateHelper()
        val apkFile = updateHelper.getDownloadedFile(this)
        apkFile?.delete()
    }
}