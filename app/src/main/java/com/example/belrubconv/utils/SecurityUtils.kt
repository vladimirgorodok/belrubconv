package com.example.belrubconv.utils

import android.content.Context
import android.content.SharedPreferences
import android.security.KeyPairGeneratorSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.math.BigInteger
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.SecureRandom
import java.util.Calendar
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec
import javax.security.auth.x500.X500Principal

object SecurityUtils {
    
    private const val PREFS_NAME = "BelRubConvSecure"
    private const val KEY_ALIAS = "BelRubConvKey"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    
    private fun getKeyStore(): KeyStore {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
        keyStore.load(null)
        return keyStore
    }
    
    private fun getSharedPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    
    fun generateKeyPair(context: Context) {
        try {
            val start = Calendar.getInstance()
            val end = Calendar.getInstance()
            end.add(Calendar.YEAR, 1)
            
            val spec = KeyPairGeneratorSpec.Builder(context)
                .setAlias(KEY_ALIAS)
                .setSubject(X500Principal("CN=$KEY_ALIAS"))
                .setSerialNumber(BigInteger.ONE)
                .setStartDate(start.time)
                .setEndDate(end.time)
                .build()
            
            val keyPairGenerator = KeyPairGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_RSA, ANDROID_KEYSTORE
            )
            keyPairGenerator.initialize(spec)
            keyPairGenerator.generateKeyPair()
        } catch (e: Exception) {
            Logger.error("Error generating key pair", e)
        }
    }
    
    fun encryptData(data: String, context: Context): String? {
        return try {
            val keyStore = getKeyStore()
            val privateKey = keyStore.getKey(KEY_ALIAS, null) as java.security.PrivateKey
            
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, privateKey)
            
            val encryptedBytes = cipher.doFinal(data.toByteArray())
            Base64.encodeToString(encryptedBytes, Base64.DEFAULT)
        } catch (e: Exception) {
            Logger.error("Error encrypting data", e)
            null
        }
    }
    
    fun decryptData(encryptedData: String, context: Context): String? {
        return try {
            val keyStore = getKeyStore()
            val publicKey = keyStore.getCertificate(KEY_ALIAS)?.publicKey
            
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, publicKey)
            
            val encryptedBytes = Base64.decode(encryptedData, Base64.DEFAULT)
            val decryptedBytes = cipher.doFinal(encryptedBytes)
            String(decryptedBytes)
        } catch (e: Exception) {
            Logger.error("Error decrypting data", e)
            null
        }
    }
    
    fun saveSecureData(key: String, value: String, context: Context) {
        try {
            val encryptedValue = encryptData(value, context)
            if (encryptedValue != null) {
                getSharedPreferences(context).edit()
                    .putString(key, encryptedValue)
                    .apply()
            }
        } catch (e: Exception) {
            Logger.error("Error saving secure data", e)
        }
    }
    
    fun getSecureData(key: String, context: Context): String? {
        return try {
            val encryptedValue = getSharedPreferences(context).getString(key, null)
            if (encryptedValue != null) {
                decryptData(encryptedValue, context)
            } else {
                null
            }
        } catch (e: Exception) {
            Logger.error("Error getting secure data", e)
            null
        }
    }
    
    fun generateSecureRandom(): String {
        val secureRandom = SecureRandom()
        val bytes = ByteArray(32)
        secureRandom.nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }
    
    fun hashData(data: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(data.toByteArray())
        return Base64.encodeToString(hash, Base64.NO_WRAP)
    }
    
    fun isDataSecure(): Boolean {
        return try {
            val keyStore = getKeyStore()
            keyStore.containsAlias(KEY_ALIAS)
        } catch (e: Exception) {
            Logger.error("Error checking data security", e)
            false
        }
    }
    
    fun clearSecureData(context: Context) {
        try {
            getSharedPreferences(context).edit().clear().apply()
            val keyStore = getKeyStore()
            if (keyStore.containsAlias(KEY_ALIAS)) {
                keyStore.deleteEntry(KEY_ALIAS)
            }
        } catch (e: Exception) {
            Logger.error("Error clearing secure data", e)
        }
    }
}