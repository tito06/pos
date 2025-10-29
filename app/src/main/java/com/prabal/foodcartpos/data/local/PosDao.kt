package com.prabal.foodcartpos.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow


@Dao
interface PosDao {
    @Query("SELECT * FROM menu_items ORDER BY category, name")
    fun getAllMenuItems(): Flow<List<MenuItemEntity>>


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItem(item: MenuItemEntity): Long


    @Update
    suspend fun updateMenuItem(item: MenuItemEntity)


    @Delete
    suspend fun deleteMenuItem(item: MenuItemEntity)


    @Insert
    suspend fun insertSale(sale: SalesEntity): Long


    @Query("SELECT menuItemId, itemName, SUM(quantity) as totalQty, SUM(unitPriceCents*quantity + taxCents + tipCents) as totalCents FROM sales GROUP BY menuItemId, itemName ORDER BY totalQty DESC")
    suspend fun getSalesSummary(): List<SalesSummaryRow>


    @Query("""
        SELECT menuItemId, itemName, SUM(quantity) as totalQty,
        SUM(unitPriceCents*quantity + taxCents + tipCents) as totalCents
        FROM sales
        WHERE timestamp BETWEEN :startTime AND :endTime
        GROUP BY menuItemId, itemName
        ORDER BY totalCents DESC
    """)
    suspend fun getSalesSummaryBetween(startTime: Long, endTime: Long): List<SalesSummaryRow>
}


data class SalesSummaryRow(
    val menuItemId: Long,
    val itemName: String,
    val totalQty: Int,
    val totalCents: Long
)