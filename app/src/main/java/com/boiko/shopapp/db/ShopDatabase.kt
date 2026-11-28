package com.boiko.shopapp.db

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import kotlinx.coroutines.Dispatchers

/** ЛР4. Локальна БД SQLite (файл shop.db) на основі Room 3 */
@Database(
    entities = [CategoryEntity::class, ProductEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ShopDatabase : RoomDatabase() {

    abstract fun warehouseDao(): WarehouseDao

    companion object {
        @Volatile
        private var instance: ShopDatabase? = null

        fun getInstance(context: Context): ShopDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder<ShopDatabase>(
                    context = context.applicationContext,
                    name = "shop.db"
                )
                    .setDriver(AndroidSQLiteDriver())          // Room 3 вимагає драйвер SQLite
                    .setQueryCoroutineContext(Dispatchers.IO)
                    .build()
                    .also { instance = it }
            }
    }
}
