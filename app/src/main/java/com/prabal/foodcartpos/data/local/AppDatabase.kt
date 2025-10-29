package com.prabal.foodcartpos.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase


@Database(entities = [MenuItemEntity::class, SalesEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun posDao(): PosDao


    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null


        fun getInstance(context: android.content.Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "offline_pos_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
