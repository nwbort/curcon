package com.curcon.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.curcon.app.data.AppDatabase
import com.curcon.app.data.CurrencyPair
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CurrencyViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).currencyPairDao()

    val pairs: StateFlow<List<CurrencyPair>> = dao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addPair(from: String, to: String, rate: Double) {
        viewModelScope.launch {
            dao.insert(CurrencyPair(fromCurrency = from, toCurrency = to, exchangeRate = rate))
        }
    }

    fun updatePair(pair: CurrencyPair) {
        viewModelScope.launch {
            dao.update(pair)
        }
    }

    fun deletePair(pair: CurrencyPair) {
        viewModelScope.launch {
            dao.delete(pair)
        }
    }

    suspend fun getPairById(id: Long): CurrencyPair? = dao.getById(id)
}
