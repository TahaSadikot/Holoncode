package com.example.restaurant_table_management.viewmodel

import androidx.lifecycle.SavedStateHandle
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.restaurant_table_management.data.RestaurantRepository
import com.example.restaurant_table_management.model.MenuItem
import com.example.restaurant_table_management.model.OrderLine
import com.example.restaurant_table_management.model.RestaurantTable
import com.example.restaurant_table_management.navigation.OrderRoute
import com.example.restaurant_table_management.ui.state.OrderUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class OrderViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {
    private val repo = RestaurantRepository.get(application)

    // Type-safe argument: no string keys.
    private val tableId: Int = savedStateHandle.toRoute<OrderRoute>().tableId

    val uiState: StateFlow<OrderUiState> =
        combine(repo.tables, repo.orders, repo.menu) { tables, orders, menu ->
            build(tables, orders[tableId].orEmpty(), menu)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = OrderUiState()
        )

    /** From the menu picker: set the quantity of a menu item on this table's order. */
    fun onMenuQuantityChange(item: MenuItem, quantity: Int) =
        repo.setLine(tableId, OrderLine(item.id, item.name, item.price, quantity))

    /** From an order row: change that line's quantity (0 removes it). */
    fun onLineQuantityChange(line: OrderLine, quantity: Int) =
        repo.setLine(tableId, line.copy(quantity = quantity))

    fun checkout() = repo.checkout(tableId)

    private fun build(tables: List<RestaurantTable>, lines: List<OrderLine>, menu: List<MenuItem>) =
        OrderUiState(
            table = tables.firstOrNull { it.id == tableId },
            lines = lines,
            menu = menu,
            isLoading = false
        )
}