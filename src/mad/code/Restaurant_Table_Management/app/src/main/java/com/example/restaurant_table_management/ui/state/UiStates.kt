package com.example.restaurant_table_management.ui.state

import androidx.compose.runtime.Immutable
import com.example.restaurant_table_management.model.MenuCategory
import com.example.restaurant_table_management.model.MenuItem
import com.example.restaurant_table_management.model.OrderLine
import com.example.restaurant_table_management.model.RestaurantTable

enum class TableFilter { All, Available, Occupied }

@Immutable
data class TableItemUi(
    val table: RestaurantTable,
    val itemCount: Int,
    val total: Double
)

@Immutable
data class TablesUiState(
    val tables: List<TableItemUi> = emptyList(),
    val filter: TableFilter = TableFilter.All,
    /** True until the first rows arrive from the database. */
    val isLoading: Boolean = true
) {
    val availableCount: Int get() = tables.count { !it.table.isOccupied }
    val occupiedCount: Int get() = tables.count { it.table.isOccupied }
    val existingNumbers: Set<Int> get() = tables.map { it.table.number }.toSet()
    val visibleTables: List<TableItemUi>
        get() = when (filter) {
            TableFilter.All -> tables
            TableFilter.Available -> tables.filter { !it.table.isOccupied }
            TableFilter.Occupied -> tables.filter { it.table.isOccupied }
        }
}

@Immutable
data class MenuUiState(
    val items: List<MenuItem> = emptyList(),
    val filter: MenuCategory? = null,
    val isLoading: Boolean = true
) {
    val visibleItems: List<MenuItem>
        get() = if (filter == null) items else items.filter { it.category == filter }
}

@Immutable
data class OrderUiState(
    val table: RestaurantTable? = null,
    val lines: List<OrderLine> = emptyList(),
    val menu: List<MenuItem> = emptyList(),
    val isLoading: Boolean = true
) {
    val total: Double get() = lines.sumOf { it.lineTotal }
    val itemCount: Int get() = lines.sumOf { it.quantity }

    fun quantityOf(menuItemId: Int): Int =
        lines.firstOrNull { it.menuItemId == menuItemId }?.quantity ?: 0
}