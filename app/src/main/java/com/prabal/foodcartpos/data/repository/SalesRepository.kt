package com.prabal.foodcartpos.data.repository


import com.prabal.foodcartpos.data.local.PosDao
import com.prabal.foodcartpos.data.local.SalesEntity
import com.prabal.foodcartpos.data.local.SalesSummaryRow

class SalesRepository(private val dao: PosDao) {

    suspend fun insertSale(sale: SalesEntity): Long {
        return dao.insertSale(sale)
    }

    suspend fun getSalesSummary(): List<SalesSummaryRow> {
        return dao.getSalesSummary()
    }

    suspend fun getSalesSummaryBetween(startTime: Long, endTime: Long): List<SalesSummaryRow> {
        return dao.getSalesSummaryBetween(startTime, endTime)
    }
}
