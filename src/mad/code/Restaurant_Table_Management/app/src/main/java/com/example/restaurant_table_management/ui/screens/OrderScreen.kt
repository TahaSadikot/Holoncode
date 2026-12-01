package com.example.restaurant_table_management.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.restaurant_table_management.model.MenuItem
import com.example.restaurant_table_management.model.OrderLine
import com.example.restaurant_table_management.ui.components.BillBar
import com.example.restaurant_table_management.ui.components.EmptyState
import com.example.restaurant_table_management.ui.components.OrderLineCard
import com.example.restaurant_table_management.ui.components.SectionHeader
import com.example.restaurant_table_management.ui.dialogs.MenuPickerSheet
import com.example.restaurant_table_management.ui.state.OrderUiState
import com.example.restaurant_table_management.ui.util.formatPrice
import com.example.restaurant_table_management.ui.util.toListPadding
import com.example.restaurant_table_management.viewmodel.OrderViewModel

@Composable
fun OrderDestination(
    onBack: () -> Unit,
    viewModel: OrderViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    OrderScreen(
        state = state,
        onBack = onBack,
        onLineQuantityChange = viewModel::onLineQuantityChange,
        onMenuQuantityChange = viewModel::onMenuQuantityChange,
        onCheckout = {
            viewModel.checkout()
            onBack()
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderScreen(
    state: OrderUiState,
    onBack: () -> Unit,
    onLineQuantityChange: (OrderLine, Int) -> Unit,
    onMenuQuantityChange: (MenuItem, Int) -> Unit,
    onCheckout: () -> Unit
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    var showCheckout by rememberSaveable { mutableStateOf(false) }
    val table = state.table

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            if (table != null) "Table ${table.number}" else "Order",
                            style = MaterialTheme.typography.titleLarge
                        )
                        if (table != null) {
                            val status = if (table.isOccupied) "Occupied" else "Available"
                            Text(
                                "${table.capacity} seats · $status",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            BillBar(
                total = state.total,
                itemCount = state.itemCount,
                canCheckout = state.lines.isNotEmpty(),
                onCheckout = { showCheckout = true }
            )
        },
        floatingActionButton = {
            if (table != null) {
                ExtendedFloatingActionButton(
                    onClick = { showPicker = true },
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Add items") }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = padding.toListPadding(extraBottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.isLoading) {
                // Wait for the first database read instead of flashing "Table not found".
            } else if (table == null) {
                item {
                    EmptyState(Icons.Filled.RestaurantMenu, "Table not found", "Go back and pick another table.")
                }
            } else if (state.lines.isEmpty()) {
                item {
                    EmptyState(
                        Icons.Filled.RestaurantMenu,
                        "No items yet",
                        "Tap Add items to pick dishes from the menu."
                    )
                }
            } else {
                item { SectionHeader("Order items", trailing = "${state.lines.size} dishes") }
                items(state.lines, key = { it.menuItemId }) { line ->
                    OrderLineCard(line, onQuantityChange = { onLineQuantityChange(line, it) })
                }
            }
        }
    }

    if (showPicker) {
        MenuPickerSheet(
            menu = state.menu,
            quantityOf = state::quantityOf,
            onQuantityChange = onMenuQuantityChange,
            onDismiss = { showPicker = false }
        )
    }

    if (showCheckout) {
        AlertDialog(
            onDismissRequest = { showCheckout = false },
            icon = { Icon(Icons.Filled.Payments, contentDescription = null) },
            title = { Text("Complete checkout?") },
            text = {
                Text("Total bill ${formatPrice(state.total)} for ${state.itemCount} items. The table will be marked Available.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showCheckout = false
                    onCheckout()
                }) { Text("Checkout") }
            },
            dismissButton = {
                TextButton(onClick = { showCheckout = false }) { Text("Not yet") }
            }
        )
    }
}