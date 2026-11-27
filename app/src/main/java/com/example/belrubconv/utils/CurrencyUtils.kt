package com.example.belrubconv.utils

import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale

object CurrencyUtils {
    
    private val belarusianFormat = NumberFormat.getCurrencyInstance(Locale("by", "BY"))
    private val russianFormat = NumberFormat.getCurrencyInstance(Locale("ru", "RU"))
    private val decimalFormat = DecimalFormat("#.##")
    
    fun formatBelarusianRubles(amount: Double): String {
        return decimalFormat.format(amount)
    }
    
    fun formatRussianRubles(amount: Double): String {
        return decimalFormat.format(amount)
    }
    
    fun extractPriceFromText(text: String): Double? {
        // Regex to match price patterns: 12.50, 15.99, 25, 120,50 (European format)
        val regex = Regex("""(\d+(?:[.,]\d{1,2})?)""")
        val match = regex.find(text)
        return match?.value?.replace(',', '.')?.toDoubleOrNull()
    }
    
    fun convertBelarusianToRussian(amount: Double, rate: Double): Double {
        return amount * rate
    }
}