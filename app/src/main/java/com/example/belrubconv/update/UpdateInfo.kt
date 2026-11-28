package com.example.belrubconv.update

data class UpdateInfo(
    val versionName: String,
    val versionCode: Int,
    val downloadUrl: String,
    val changelog: String,
    val forceUpdate: Boolean = false,
    val minVersion: Int? = null
)