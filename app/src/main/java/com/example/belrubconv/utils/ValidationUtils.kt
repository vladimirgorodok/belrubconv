package com.example.belrubconv.utils

import java.util.regex.Pattern

object ValidationUtils {
    
    // Pattern for validating numeric input (including decimals)
    private val numberPattern = Pattern.compile("""^\d+(?:[.,]\d{1,2})?$""")
    
    // Pattern for validating email addresses
    private val emailPattern = Pattern.compile(
        """^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$"""
    )
    
    // Pattern for validating phone numbers (simplified)
    private val phonePattern = Pattern.compile(
        """^[\+]?[1-9][\d]{0,15}$"""
    )
    
    fun isValidNumber(input: String): Boolean {
        return numberPattern.matcher(input).matches()
    }
    
    fun isValidPrice(input: String): Boolean {
        return numberPattern.matcher(input).matches() && input.toDoubleOrNull() ?: 0.0 > 0
    }
    
    fun isValidEmail(input: String): Boolean {
        return emailPattern.matcher(input).matches()
    }
    
    fun isValidPhone(input: String): Boolean {
        return phonePattern.matcher(input).matches()
    }
    
    fun isValidCurrencyCode(code: String): Boolean {
        val validCodes = setOf("BYN", "RUB", "USD", "EUR", "GBP", "CNY")
        return validCodes.contains(code.uppercase())
    }
    
    fun validateAmount(amount: String): Result<Double> {
        return try {
            if (!isValidNumber(amount)) {
                Result.failure(Exception("Неверный формат суммы"))
            }
            val value = amount.replace(',', '.').toDouble()
            if (value <= 0) {
                Result.failure(Exception("Сумма должна быть больше нуля"))
            }
            Result.success(value)
        } catch (e: Exception) {
            Result.failure(Exception("Ошибка при обработке суммы: ${e.message}"))
        }
    }
    
    fun validateExchangeRate(rate: String): Result<Double> {
        return try {
            if (!isValidNumber(rate)) {
                Result.failure(Exception("Неверный формат курса"))
            }
            val value = rate.replace(',', '.').toDouble()
            if (value <= 0) {
                Result.failure(Exception("Курс должен быть больше нуля"))
            }
            Result.success(value)
        } catch (e: Exception) {
            Result.failure(Exception("Ошибка при обработке курса: ${e.message}"))
        }
    }
    
    fun sanitizeInput(input: String): String {
        return input
            .trim()
            .replace(Regex("""\s+"""), " ")  // Multiple spaces to single space
            .replace(Regex("""[^\w\s.,\-+]"""), "")  // Remove special characters except allowed ones
    }
    
    fun containsInvalidCharacters(input: String): Boolean {
        val invalidPattern = Pattern.compile("""[^\w\s.,\-+]""")
        return invalidPattern.matcher(input).find()
    }
}