package com.example.restaurant_table_management.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.restaurant_table_management.data.local.dao.MenuItemDao
import com.example.restaurant_table_management.data.local.dao.OrderDao
import com.example.restaurant_table_management.data.local.dao.TableDao
import com.example.restaurant_table_management.data.local.entity.MenuItemEntity
import com.example.restaurant_table_management.data.local.entity.OrderEntity
import com.example.restaurant_table_management.data.local.entity.OrderItemEntity
import com.example.restaurant_table_management.data.local.entity.RestaurantTableEntity

@Database(
    entities = [
        RestaurantTableEntity::class,
        MenuItemEntity::class,
        OrderEntity::class,
        OrderItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RestaurantDatabase : RoomDatabase() {

    abstract fun tableDao(): TableDao
    abstract fun menuItemDao(): MenuItemDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: RestaurantDatabase? = null

        /** Thread-safe singleton: one database connection for the whole app. */
        fun getInstance(context: Context): RestaurantDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RestaurantDatabase::class.java,
                    "restaurant.db"
                )
                    .addCallback(SeedCallback)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
