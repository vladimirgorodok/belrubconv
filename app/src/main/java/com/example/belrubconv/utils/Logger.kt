package com.example.belrubconv.utils

import android.util.Log

object Logger {
    private const val TAG = "BelRubConv"
    
    fun debug(message: String) {
        Log.d(TAG, message)
    }
    
    fun info(message: String) {
        Log.i(TAG, message)
    }
    
    fun warning(message: String) {
        Log.w(TAG, message)
    }
    
    fun error(message: String, throwable: Throwable? = null) {
        if (throwable != null) {
            Log.e(TAG, message, throwable)
        } else {
            Log.e(TAG, message)
        }
    }
    
    fun verbose(message: String) {
        Log.v(TAG, message)
    }
}