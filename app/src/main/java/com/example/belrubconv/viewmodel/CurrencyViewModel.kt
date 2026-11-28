package com.example.belrubconv.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.belrubconv.repository.CurrencyRepository
import kotlinx.coroutines.launch
import java.text.DecimalFormat

class CurrencyViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CurrencyRepository(application)
    
    private val _exchangeRate = MutableLiveData<Double>()
    val exchangeRate: LiveData<Double> = _exchangeRate
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error
    
    private val _convertedAmount = MutableLiveData<Double>()
    val convertedAmount: LiveData<Double> = _convertedAmount
    
    private val decimalFormat = DecimalFormat("#.##")

    fun loadExchangeRate() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getExchangeRate().fold(
                onSuccess = { rate ->
                    _exchangeRate.value = rate
                    _isLoading.value = false
                    _error.value = null
                },
                onFailure = { error ->
                    _error.value = "Ошибка загрузки курса: ${error.message}"
                    _isLoading.value = false
                }
            )
        }
    }

    fun convertCurrency(amount: Double) {
        val rate = _exchangeRate.value ?: return
        val result = amount * rate
        _convertedAmount.value = decimalFormat.format(result).toDouble()
    }

    fun clearError() {
        _error.value = null
    }
}