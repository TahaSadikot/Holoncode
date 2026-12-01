package com.example.restaurant_table_management.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class OrderStatus { OPEN, PAID }

/**
 * An order placed at a table. A table has at most one OPEN order at a time;
 * checkout marks it PAID and stores the final bill, so paid orders remain as history.
 */
@Entity(
    tableName = "orders",
    foreignKeys = [
        ForeignKey(
            entity = RestaurantTableEntity::class,
            parentColumns = ["id"],
            childColumns = ["tableId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("tableId")]
)
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tableId: Int,
    val status: OrderStatus = OrderStatus.OPEN,
    val openedAt: Long = System.currentTimeMillis(),
    val closedAt: Long? = null,
    val total: Double = 0.0
)
