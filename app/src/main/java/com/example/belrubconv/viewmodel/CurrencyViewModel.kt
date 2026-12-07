package com.example.belrubconv.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.belrubconv.repository.CurrencyRepository
import kotlinx.coroutines.launch

class CurrencyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CurrencyRepository(application)

    private val _exchangeRate = MutableLiveData<Double>()
    val exchangeRate: LiveData<Double> = _exchangeRate

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _convertedAmount = MutableLiveData<Double>()
    val convertedAmount: LiveData<Double> = _convertedAmount

    fun loadExchangeRate() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            repository.getExchangeRate().fold(
                onSuccess = { rate ->
                    _exchangeRate.value = rate
                },
                onFailure = { error ->
                    _error.value = "Ошибка загрузки курса: ${error.message}"
                }
            )

            _isLoading.value = false
        }
    }

    fun convertCurrency(amount: Double) {
        val rate = _exchangeRate.value ?: run {
            _error.value = "Курс ещё не загружен"
            return
        }
        _convertedAmount.value = amount * rate
    }

    fun clearError() {
        _error.value = null
    }
}
