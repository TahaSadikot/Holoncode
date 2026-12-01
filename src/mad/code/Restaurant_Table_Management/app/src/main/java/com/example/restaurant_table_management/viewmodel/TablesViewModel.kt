package com.example.restaurant_table_management.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.restaurant_table_management.data.RestaurantRepository
import com.example.restaurant_table_management.model.OrderLine
import com.example.restaurant_table_management.model.RestaurantTable
import com.example.restaurant_table_management.ui.state.TableFilter
import com.example.restaurant_table_management.ui.state.TableItemUi
import com.example.restaurant_table_management.ui.state.TablesUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class TablesViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = RestaurantRepository.get(application)
    private val filter = MutableStateFlow(TableFilter.All)

    val uiState: StateFlow<TablesUiState> =
        combine(repo.tables, repo.orders, filter) { tables, orders, f -> build(tables, orders, f) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = TablesUiState()
            )

    fun onFilterChange(newFilter: TableFilter) {
        filter.value = newFilter
    }

    fun addTable(number: Int, capacity: Int) = repo.addTable(number, capacity)

    private fun build(
        tables: List<RestaurantTable>,
        orders: Map<Int, List<OrderLine>>,
        filter: TableFilter
    ) = TablesUiState(
        tables = tables.map { table ->
            val lines = orders[table.id].orEmpty()
            TableItemUi(table, lines.sumOf { it.quantity }, lines.sumOf { it.lineTotal })
        },
        filter = filter,
        isLoading = false
    )
}