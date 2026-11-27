package com.example.belrubconv.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.belrubconv.update.UpdateManager
import com.example.belrubconv.update.UpdateResponse
import com.example.belrubconv.utils.Logger
import kotlinx.coroutines.launch

class UpdateViewModel : ViewModel() {
    
    private val updateManager = UpdateManager(getApplication())
    
    private val _updateInfo = MutableLiveData<UpdateResponse?>()
    val updateInfo: LiveData<UpdateResponse?> = _updateInfo
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    private val _downloadProgress = MutableLiveData<Int>()
    val downloadProgress: LiveData<Int> = _downloadProgress
    
    private val _updateAvailable = MutableLiveData<Boolean>()
    val updateAvailable: LiveData<Boolean> = _updateAvailable
    
    private val _updateRequired = MutableLiveData<Boolean>()
    val updateRequired: LiveData<Boolean> = _updateRequired
    
    fun checkForUpdates() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val updateResponse = updateManager.checkForUpdates()
                _updateInfo.value = updateResponse
                _updateAvailable.value = updateResponse?.updateAvailable ?: false
                _updateRequired.value = updateResponse?.updateRequired ?: false
                
                Logger.info("Update check completed: ${updateResponse?.updateAvailable}")
            } catch (e: Exception) {
                _error.value = "Ошибка при проверке обновлений: ${e.message}"
                Logger.error("Error checking for updates", e)
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun downloadUpdate() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val updateResponse = _updateInfo.value
                if (updateResponse?.updateAvailable == true) {
                    updateManager.downloadUpdate(updateResponse.latestVersion)
                    _downloadProgress.value = 100 // In real app, this would be updated based on download progress
                }
            } catch (e: Exception) {
                _error.value = "Ошибка при скачивании обновления: ${e.message}"
                Logger.error("Error downloading update", e)
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun installUpdate() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                updateManager.installUpdate()
                _updateRequired.value = false
            } catch (e: Exception) {
                _error.value = "Ошибка при установке обновления: ${e.message}"
                Logger.error("Error installing update", e)
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun clearError() {
        _error.value = null
    }
    
    fun getUpdateInfo(): UpdateResponse? {
        return _updateInfo.value
    }
    
    fun isUpdateAvailable(): Boolean {
        return _updateAvailable.value ?: false
    }
    
    fun isUpdateRequired(): Boolean {
        return _updateRequired.value ?: false
    }
    
    override fun onCleared() {
        super.onCleared()
        Logger.info("UpdateViewModel cleared")
    }
}