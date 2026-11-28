package com.example.belrubconv.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.belrubconv.ui.CameraFragment
import androidx.fragment.app.Fragment

object PermissionUtils {
    
    fun hasCameraPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    fun requestCameraPermission(fragment: CameraFragment): ActivityResultLauncher<String> {
        return (fragment as Fragment).registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                CameraUtils.startCamera(fragment)
            } else {
                Logger.warning("Camera permission denied")
            }
        }
    }
    
    fun hasInternetPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.INTERNET
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    fun requestInternetPermission(fragment: Fragment): ActivityResultLauncher<String> {
        return fragment.registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                Logger.info("Internet permission granted")
            } else {
                Logger.warning("Internet permission denied")
            }
        }
    }
}