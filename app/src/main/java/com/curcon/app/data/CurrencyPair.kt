package com.curcon.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "currency_pairs")
data class CurrencyPair(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fromCurrency: String,
    val toCurrency: String,
    val exchangeRate: Double
)
