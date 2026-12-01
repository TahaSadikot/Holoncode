package com.example.restaurant_table_management.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.restaurant_table_management.data.RestaurantRepository
import com.example.restaurant_table_management.model.MenuCategory
import com.example.restaurant_table_management.model.MenuItem
import com.example.restaurant_table_management.ui.state.MenuUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class MenuViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = RestaurantRepository.get(application)
    private val filter = MutableStateFlow<MenuCategory?>(null)

    val uiState: StateFlow<MenuUiState> =
        combine(repo.menu, filter) { items, f -> MenuUiState(items, f, isLoading = false) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = MenuUiState()
            )

    fun onFilterChange(category: MenuCategory?) {
        filter.value = category
    }

    fun addItem(name: String, price: Double, category: MenuCategory) =
        repo.addMenuItem(name, price, category)

    fun deleteItem(item: MenuItem) = repo.deleteMenuItem(item.id)
}