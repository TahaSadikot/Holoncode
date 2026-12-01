package com.example.restaurant_table_management.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.restaurant_table_management.data.local.entity.OrderEntity
import com.example.restaurant_table_management.data.local.entity.OrderItemEntity
import kotlinx.coroutines.flow.Flow

/** Result row of the JOIN between order_items and their OPEN order. */
data class OpenLineRow(
    val tableId: Int,
    val menuItemId: Int,
    val name: String,
    val unitPrice: Double,
    val quantity: Int
)

@Dao
interface OrderDao {

    /** Every line of every OPEN order, tagged with its table. Re-emits on any change. */
    @Query(
        """
        SELECT o.tableId AS tableId, i.menuItemId AS menuItemId, i.name AS name,
               i.unitPrice AS unitPrice, i.quantity AS quantity
        FROM order_items i
        INNER JOIN orders o ON o.id = i.orderId
        WHERE o.status = 'OPEN'
        ORDER BY i.id
        """
    )
    fun observeOpenLines(): Flow<List<OpenLineRow>>

    @Query("SELECT * FROM orders WHERE tableId = :tableId AND status = 'OPEN' LIMIT 1")
    suspend fun findOpenOrder(tableId: Int): OrderEntity?

    @Insert
    suspend fun insertOrder(order: OrderEntity): Long

    @Query("DELETE FROM orders WHERE id = :orderId")
    suspend fun deleteOrder(orderId: Int)

    @Query("UPDATE orders SET status = 'PAID', closedAt = :closedAt, total = :total WHERE id = :orderId")
    suspend fun markPaid(orderId: Int, closedAt: Long, total: Double)

    @Query("SELECT * FROM order_items WHERE orderId = :orderId AND menuItemId = :menuItemId")
    suspend fun findItem(orderId: Int, menuItemId: Int): OrderItemEntity?

    @Insert
    suspend fun insertItem(item: OrderItemEntity): Long

    @Query("UPDATE order_items SET quantity = :quantity WHERE id = :itemId")
    suspend fun updateQuantity(itemId: Int, quantity: Int)

    @Query("DELETE FROM order_items WHERE id = :itemId")
    suspend fun deleteItem(itemId: Int)

    @Query("SELECT COUNT(*) FROM order_items WHERE orderId = :orderId")
    suspend fun countItems(orderId: Int): Int

    @Query("SELECT COALESCE(SUM(unitPrice * quantity), 0) FROM order_items WHERE orderId = :orderId")
    suspend fun orderTotal(orderId: Int): Double
}
