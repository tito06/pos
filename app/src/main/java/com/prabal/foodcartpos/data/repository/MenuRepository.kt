package com.prabal.foodcartpos.data.repository

import com.prabal.foodcartpos.data.local.MenuItemEntity
import com.prabal.foodcartpos.data.local.PosDao
import kotlinx.coroutines.flow.Flow

class MenuRepository(private val posDao: PosDao) {

    fun getAllMenuItems(): Flow<List<MenuItemEntity>> = posDao.getAllMenuItems()

    suspend fun insertMenuItem(item: MenuItemEntity) {
        posDao.insertMenuItem(item)
    }

    suspend fun updateMenuItem(item: MenuItemEntity) {
        posDao.updateMenuItem(item)
    }

    suspend fun deleteMenuItem(item: MenuItemEntity) {
        posDao.deleteMenuItem(item)
    }
}
