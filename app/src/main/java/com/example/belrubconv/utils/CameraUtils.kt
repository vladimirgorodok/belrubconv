package com.example.belrubconv.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Camera
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.belrubconv.ui.CameraFragment

object CameraUtils {
    
    private const val TAG = "CameraUtils"
    
    fun hasCameraHardware(context: Context): Boolean {
        return context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }
    
    fun getCameraCount(): Int {
        return try {
            val camera = Camera.open()
            val count = Camera.getNumberOfCameras()
            camera.release()
            count
        } catch (e: Exception) {
            Log.e(TAG, "Error getting camera count", e)
            0
        }
    }
    
    fun isCameraAvailable(context: Context): Boolean {
        return hasCameraHardware(context) && hasCameraPermission(context)
    }
    
    fun hasCameraPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    fun startCamera(fragment: CameraFragment) {
        // This would start the camera in the fragment
        // Implementation would be in the fragment itself
        Logger.info("Starting camera")
    }
    
    fun getOptimalPreviewSize(width: Int, height: Int): Camera.Size? {
        // This would return the optimal preview size for the camera
        // Implementation would depend on the specific camera hardware
        return null
    }
}