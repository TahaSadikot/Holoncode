package com.example.restaurant_table_management.data

import android.content.Context
import android.util.Log
import androidx.room.withTransaction
import com.example.restaurant_table_management.data.local.RestaurantDatabase
import com.example.restaurant_table_management.data.local.entity.MenuItemEntity
import com.example.restaurant_table_management.data.local.entity.OrderEntity
import com.example.restaurant_table_management.data.local.entity.OrderItemEntity
import com.example.restaurant_table_management.data.local.entity.RestaurantTableEntity
import com.example.restaurant_table_management.model.MenuCategory
import com.example.restaurant_table_management.model.MenuItem
import com.example.restaurant_table_management.model.OrderLine
import com.example.restaurant_table_management.model.RestaurantTable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Single source of truth backed by the Room database.
 * Reads are Flows that re-emit on every change; writes go through one FIFO queue
 * that lives as long as the app, so a write (e.g. checkout) still completes after
 * the screen that started it is closed, and quick taps are applied in order.
 */
class RestaurantRepository private constructor(private val db: RestaurantDatabase) {

    private val tableDao = db.tableDao()
    private val menuDao = db.menuItemDao()
    private val orderDao = db.orderDao()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val writes = Channel<suspend () -> Unit>(Channel.UNLIMITED)

    init {
        scope.launch {
            for (write in writes) {
                runCatching { write() }.onFailure { Log.e(TAG, "Database write failed", it) }
            }
        }
    }

    private fun enqueue(write: suspend () -> Unit) {
        writes.trySend(write)
    }

    val tables: Flow<List<RestaurantTable>> =
        tableDao.observeAll().map { rows -> rows.map { it.toModel() } }

    val menu: Flow<List<MenuItem>> =
        menuDao.observeAll().map { rows -> rows.map { it.toModel() } }

    /** tableId -> lines of that table's OPEN order. */
    val orders: Flow<Map<Int, List<OrderLine>>> =
        orderDao.observeOpenLines().map { rows -> rows.groupBy({ it.tableId }, { it.toModel() }) }

    fun addTable(number: Int, capacity: Int) = enqueue {
        tableDao.insert(RestaurantTableEntity(number = number, capacity = capacity))
    }

    fun addMenuItem(name: String, price: Double, category: MenuCategory) = enqueue {
        menuDao.insert(MenuItemEntity(name = name.trim(), price = price, category = category))
    }

    fun deleteMenuItem(id: Int) = enqueue { menuDao.deleteById(id) }

    /** Sets a line's quantity on the table's open order; a quantity of 0 removes the line. */
    fun setLine(tableId: Int, line: OrderLine) = enqueue {
        db.withTransaction {
            val orderId = orderDao.findOpenOrder(tableId)?.id
                ?: if (line.quantity > 0) orderDao.insertOrder(OrderEntity(tableId = tableId)).toInt()
                else return@withTransaction

            val existing = orderDao.findItem(orderId, line.menuItemId)
            when {
                line.quantity <= 0 -> existing?.let { orderDao.deleteItem(it.id) }
                existing != null -> orderDao.updateQuantity(existing.id, line.quantity)
                else -> orderDao.insertItem(
                    OrderItemEntity(
                        orderId = orderId,
                        menuItemId = line.menuItemId,
                        name = line.name,
                        unitPrice = line.unitPrice,
                        quantity = line.quantity
                    )
                )
            }

            // A table is Occupied exactly while its open order has at least one line.
            val hasItems = orderDao.countItems(orderId) > 0
            if (!hasItems) orderDao.deleteOrder(orderId)
            tableDao.setOccupied(tableId, hasItems)
        }
    }

    /** Closes the open order as PAID with its final bill and frees the table. */
    fun checkout(tableId: Int) = enqueue {
        db.withTransaction {
            orderDao.findOpenOrder(tableId)?.let { order ->
                orderDao.markPaid(order.id, System.currentTimeMillis(), orderDao.orderTotal(order.id))
            }
            tableDao.setOccupied(tableId, false)
        }
    }

    companion object {
        private const val TAG = "RestaurantRepository"

        @Volatile
        private var INSTANCE: RestaurantRepository? = null

        fun get(context: Context): RestaurantRepository =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: RestaurantRepository(RestaurantDatabase.getInstance(context))
                    .also { INSTANCE = it }
            }
    }
}
