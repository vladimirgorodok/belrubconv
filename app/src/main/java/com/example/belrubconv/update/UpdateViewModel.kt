package com.example.belrubconv.update

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.example.belrubconv.repository.CurrencyRepository
import com.example.belrubconv.utils.Logger
import kotlinx.coroutines.Dispatchers
import java.text.DecimalFormat

class UpdateViewModel : ViewModel() {

    private val repository = CurrencyRepository(applicationContext)

    private val _updateStatus = MutableLiveData<String>()
    val updateStatus: LiveData<String> = _updateStatus

    private val _isUpdating = MutableLiveData<Boolean>()
    val isUpdating: LiveData<Boolean> = _isUpdating

    private val _updateAvailable = MutableLiveData<Boolean>()
    val updateAvailable: LiveData<Boolean> = _updateAvailable

    private val _updateVersion = MutableLiveData<String>()
    val updateVersion: LiveData<String> = _updateVersion

    fun checkForUpdates() {
        viewModelScope.launch {
            _isUpdating.value = true
            try {
                // Check for updates using the update manager
                val updateInfo = checkForNewVersion()
                _updateVersion.value = updateInfo?.versionName ?: "1.0.0"
                _updateAvailable.value = updateInfo?.updateAvailable ?: false
                _updateStatus.value = updateInfo?.message ?: "Обновлений нет"
            } catch (e: Exception) {
                _updateStatus.value = "Ошибка: ${e.message}"
            } finally {
                _isUpdating.value = false
            }
        }
    }

    fun downloadUpdate(versionName: String) {
        viewModelScope.launch {
            _isUpdating.value = true
            try {
                // Download update
                val updateManager = UpdateManager(applicationContext)
                updateManager.downloadUpdate(versionName)

                _updateStatus.value = "Скачивание обновления: $versionName"
                _updateAvailable.value = true
            } catch (e: Exception) {
                _updateStatus.value = "Ошибка: ${e.message}"
            } finally {
                _isUpdating.value = false
            }
        }
    }

    fun installUpdate() {
        viewModelScope.launch {
            _isUpdating.value = true
            try {
                val updateManager = UpdateManager(applicationContext)
                updateManager.installUpdate()

                _updateStatus.value = "Установка обновления..."
            } catch (e: Exception) {
                _updateStatus.value = "Ошибка: ${e.message}"
            } finally {
                _isUpdating.value = false
            }
        }
    }

    private fun checkForNewVersion(): UpdateInfo? {
        val latest = UpdateManager.checkForUpdates()
        return latest
    }
}