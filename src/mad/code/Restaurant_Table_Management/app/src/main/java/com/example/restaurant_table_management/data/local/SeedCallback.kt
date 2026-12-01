package com.example.restaurant_table_management.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.restaurant_table_management.data.SampleData

/**
 * Runs once, when the database file is first created, and fills it with the
 * demo floor plan, menu and two open orders from [SampleData].
 * After that, everything the user adds or deletes is kept across restarts.
 */
object SeedCallback : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        val now = System.currentTimeMillis()

        SampleData.tables.forEach { t ->
            db.execSQL(
                "INSERT INTO restaurant_tables (id, number, capacity, isOccupied) VALUES (?, ?, ?, ?)",
                arrayOf<Any>(t.id, t.number, t.capacity, if (t.isOccupied) 1 else 0)
            )
        }

        SampleData.menu.forEach { m ->
            db.execSQL(
                "INSERT INTO menu_items (id, name, price, category) VALUES (?, ?, ?, ?)",
                arrayOf<Any>(m.id, m.name, m.price, m.category.name)
            )
        }

        // One OPEN order per occupied demo table; the order id reuses the table id.
        SampleData.orders.forEach { (tableId, lines) ->
            db.execSQL(
                "INSERT INTO orders (id, tableId, status, openedAt, total) VALUES (?, ?, 'OPEN', ?, 0)",
                arrayOf<Any>(tableId, tableId, now)
            )
            lines.forEach { line ->
                db.execSQL(
                    "INSERT INTO order_items (orderId, menuItemId, name, unitPrice, quantity) VALUES (?, ?, ?, ?, ?)",
                    arrayOf<Any>(tableId, line.menuItemId, line.name, line.unitPrice, line.quantity)
                )
            }
        }
    }
}
