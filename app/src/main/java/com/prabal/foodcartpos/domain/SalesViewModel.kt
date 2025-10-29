package com.prabal.foodcartpos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prabal.foodcartpos.data.local.SalesEntity
import com.prabal.foodcartpos.data.repository.SalesRepository
import kotlinx.coroutines.launch

class SalesViewModel(private val repository: SalesRepository) : ViewModel() {

    fun insertSale(sale: SalesEntity) {
        viewModelScope.launch {
            repository.insertSale(sale)
        }
    }

    fun insertSales(salesList: List<SalesEntity>) {
        viewModelScope.launch {
            salesList.forEach { repository.insertSale(it) }
        }
    }

    fun getSalesSummary(onResult: (List<com.prabal.foodcartpos.data.local.SalesSummaryRow>) -> Unit) {
        viewModelScope.launch {
            val summary = repository.getSalesSummary()
            onResult(summary)
        }
    }

    fun getSalesSummaryBetween(start: Long, end: Long, onResult: (List<com.prabal.foodcartpos.data.local.SalesSummaryRow>) -> Unit) {
        viewModelScope.launch {
            val summary = repository.getSalesSummaryBetween(start, end)
            onResult(summary)
        }
    }
}
