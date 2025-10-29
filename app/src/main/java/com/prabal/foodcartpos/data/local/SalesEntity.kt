package com.prabal.foodcartpos.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "sales")
data class SalesEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val menuItemId: Long,
    val itemName: String,
    val unitPriceCents: Long,
    val quantity: Int,
    val taxCents: Long,
    val tipCents: Long,
    val timestamp: Long
)
