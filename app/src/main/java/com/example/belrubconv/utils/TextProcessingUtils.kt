package com.example.belrubconv.utils

import java.util.regex.Pattern

object TextProcessingUtils {
    
    // Regex patterns for different price formats
    private val pricePatterns = listOf(
        Pattern.compile("""\b(\d+(?:[.,]\d{1,2})?)\s*(BYN|руб|р|₽)\b"""),  // 12.50 BYN, 15.50 руб, 20 р, 25 ₽
        Pattern.compile("""\b(\d+(?:[.,]\d{1,2})?)\b"""),  // Just numbers
        Pattern.compile("""\b(\d+)\s*(BYN|руб|р|₽)\b""")   // 20 BYN, 15 руб
    )
    
    fun extractPrice(text: String): Double? {
        for (pattern in pricePatterns) {
            val matcher = pattern.matcher(text)
            if (matcher.find()) {
                val priceStr = matcher.group(1)?.replace(',', '.')?.toDoubleOrNull()
                if (priceStr != null) {
                    Logger.debug("Extracted price: $priceStr from text: $text")
                    return priceStr
                }
            }
        }
        Logger.debug("No price found in text: $text")
        return null
    }
    
    fun extractCurrency(text: String): String? {
        val currencyPattern = Pattern.compile("""\b(BYN|руб|р|₽|RUB|BY)\b""")
        val matcher = currencyPattern.matcher(text.uppercase())
        if (matcher.find()) {
            val currency = matcher.group(1)
            Logger.debug("Extracted currency: $currency from text: $text")
            return currency
        }
        return null
    }
    
    fun cleanText(text: String): String {
        return text
            .replace(Regex("""\s+"""), " ")  // Multiple spaces to single space
            .replace(Regex("""[^\w\s.,₽BYNрубрRUB]"""), "")  // Remove special characters except price-related
            .trim()
    }
    
    fun isPriceText(text: String): Boolean {
        return pricePatterns.any { it.matcher(text).find() }
    }
    
    fun extractNumbers(text: String): List<Double> {
        val numberPattern = Pattern.compile("""\d+(?:[.,]\d{1,2})?""")
        val matcher = numberPattern.matcher(text)
        val numbers = mutableListOf<Double>()
        
        while (matcher.find()) {
            val number = matcher.group()?.replace(',', '.')?.toDoubleOrNull()
            if (number != null) {
                numbers.add(number)
            }
        }
        
        Logger.debug("Extracted numbers: $numbers from text: $text")
        return numbers
    }
    
    fun containsBelarusianCurrency(text: String): Boolean {
        val belarusianPattern = Pattern.compile("""\b(BYN|руб|р|₽)\b""", Pattern.CASE_INSENSITIVE)
        return belarusianPattern.matcher(text).find()
    }
}