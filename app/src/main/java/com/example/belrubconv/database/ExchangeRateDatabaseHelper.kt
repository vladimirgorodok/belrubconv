package com.example.belrubconv.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.belrubconv.utils.Logger

class ExchangeRateDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(CREATE_TABLE_EXCHANGE_RATES)
        Logger.info("Database created successfully")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL(DROP_TABLE_EXCHANGE_RATES)
        onCreate(db)
        Logger.info("Database upgraded from version $oldVersion to $newVersion")
    }

    fun insertExchangeRate(rate: Double, timestamp: Long): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_RATE, rate)
            put(COLUMN_TIMESTAMP, timestamp)
        }
        
        val id = db.insert(TABLE_EXCHANGE_RATES, null, values)
        Logger.debug("Inserted exchange rate: $rate at timestamp: $timestamp, ID: $id")
        return id
    }

    fun getLatestExchangeRate(): Double? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_EXCHANGE_RATES,
            arrayOf(COLUMN_RATE),
            null,
            null,
            null,
            null,
            "$COLUMN_TIMESTAMP DESC",
            "1"
        )

        var rate: Double? = null
        if (cursor.moveToFirst()) {
            rate = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_RATE))
        }
        cursor.close()

        Logger.debug("Latest exchange rate: $rate")
        return rate
    }

    fun getLatestExchangeRateTimestamp(): Long {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_EXCHANGE_RATES,
            arrayOf(COLUMN_TIMESTAMP),
            null,
            null,
            null,
            null,
            "$COLUMN_TIMESTAMP DESC",
            "1"
        )

        var timestamp = 0L
        if (cursor.moveToFirst()) {
            timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP))
        }
        cursor.close()
        return timestamp
    }

    fun getExchangeRatesForPeriod(hours: Int): List<ExchangeRate> {
        val db = this.readableDatabase
        val cutoffTime = System.currentTimeMillis() - (hours * 60 * 60 * 1000L)
        
        val cursor = db.query(
            TABLE_EXCHANGE_RATES,
            null,
            "$COLUMN_TIMESTAMP > ?",
            arrayOf(cutoffTime.toString()),
            null,
            null,
            "$COLUMN_TIMESTAMP ASC"
        )
        
        val rates = mutableListOf<ExchangeRate>()
        while (cursor.moveToNext()) {
            val rate = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_RATE))
            val timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP))
            rates.add(ExchangeRate(rate, timestamp))
        }
        cursor.close()
        
        Logger.debug("Retrieved ${rates.size} exchange rates for last $hours hours")
        return rates
    }

    fun clearOldExchangeRates(keepDays: Int) {
        val db = this.writableDatabase
        val cutoffTime = System.currentTimeMillis() - (keepDays * 24 * 60 * 60 * 1000L)
        
        val deletedRows = db.delete(
            TABLE_EXCHANGE_RATES,
            "$COLUMN_TIMESTAMP < ?",
            arrayOf(cutoffTime.toString())
        )
        
        Logger.debug("Cleared $deletedRows old exchange rates older than $keepDays days")
    }

    data class ExchangeRate(val rate: Double, val timestamp: Long)

    companion object {
        private const val DATABASE_VERSION = 1
        private const val DATABASE_NAME = "exchange_rates.db"
        private const val TABLE_EXCHANGE_RATES = "exchange_rates"
        private const val COLUMN_ID = "id"
        private const val COLUMN_RATE = "rate"
        private const val COLUMN_TIMESTAMP = "timestamp"
        
        private const val CREATE_TABLE_EXCHANGE_RATES = """
            CREATE TABLE $TABLE_EXCHANGE_RATES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_RATE REAL NOT NULL,
                $COLUMN_TIMESTAMP INTEGER NOT NULL
            )
        """
        
        private const val DROP_TABLE_EXCHANGE_RATES = """
            DROP TABLE IF EXISTS $TABLE_EXCHANGE_RATES
        """
    }
}