package com.example.belrubconv.reporting

import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.belrubconv.utils.Logger
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.*

class CrashReporter(private val context: Context) : Thread.UncaughtExceptionHandler {
    
    private val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
    
    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        Logger.error("Uncaught exception", throwable)
        
        // Save crash report
        saveCrashReport(throwable)
        
        // Restart app
        restartApp()
        
        // Call default handler
        defaultHandler?.uncaughtException(thread, throwable)
    }
    
    private fun saveCrashReport(throwable: Throwable) {
        val crashReport = generateCrashReport(throwable)
        
        // Save to SharedPreferences for now (in a real app, this would be sent to a server)
        val sharedPreferences = context.getSharedPreferences("BelRubConvCrashes", Context.MODE_PRIVATE)
        val crashCount = sharedPreferences.getInt("crash_count", 0) + 1
        
        sharedPreferences.edit()
            .putInt("crash_count", crashCount)
            .putString("crash_$crashCount", crashReport)
            .apply()
        
        Logger.info("Crash report saved: crash_$crashCount")
    }
    
    private fun generateCrashReport(throwable: Throwable): String {
        val stringWriter = StringWriter()
        val printWriter = PrintWriter(stringWriter)
        
        throwable.printStackTrace(printWriter)
        
        val crashReport = StringBuilder().apply {
            append("=== BelRubCrash Report ===\n")
            append("Time: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}\n")
            append("Android Version: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n")
            append("Device: ${Build.MANUFACTURER} ${Build.MODEL}\n")
            append("App Version: 1.0.0\n\n")
            append("Stack Trace:\n")
            append(stringWriter.toString())
        }.toString()
        
        return crashReport
    }
    
    private fun restartApp() {
        val intent = Intent(context, Class.forName("com.example.belrubconv.MainActivity"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        context.startActivity(intent)
    }
    
    companion object {
        fun initialize(context: Context) {
            val crashReporter = CrashReporter(context)
            Thread.setDefaultUncaughtExceptionHandler(crashReporter)
        }
    }
}