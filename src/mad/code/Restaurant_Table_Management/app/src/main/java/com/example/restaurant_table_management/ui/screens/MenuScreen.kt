package com.example.restaurant_table_management.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.restaurant_table_management.model.MenuCategory
import com.example.restaurant_table_management.model.MenuItem
import com.example.restaurant_table_management.ui.components.ChipChoiceRow
import com.example.restaurant_table_management.ui.components.EmptyState
import com.example.restaurant_table_management.ui.components.MenuItemCard
import com.example.restaurant_table_management.ui.dialogs.AddMenuItemSheet
import com.example.restaurant_table_management.ui.state.MenuUiState
import com.example.restaurant_table_management.ui.util.toListPadding
import com.example.restaurant_table_management.viewmodel.MenuViewModel

@Composable
fun MenuDestination(viewModel: MenuViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MenuScreen(
        state = state,
        onFilterChange = viewModel::onFilterChange,
        onAddItem = viewModel::addItem,
        onDeleteItem = viewModel::deleteItem
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    state: MenuUiState,
    onFilterChange: (MenuCategory?) -> Unit,
    onAddItem: (name: String, price: Double, category: MenuCategory) -> Unit,
    onDeleteItem: (MenuItem) -> Unit
) {
    var showAddSheet by rememberSaveable { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<MenuItem?>(null) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val visible = state.visibleItems
    val filterOptions: List<MenuCategory?> = listOf<MenuCategory?>(null) + MenuCategory.entries

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            LargeTopAppBar(
                title = { Text("Menu") },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddSheet = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Add item") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = padding.toListPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ChipChoiceRow(
                    options = filterOptions,
                    selected = state.filter,
                    onSelect = onFilterChange,
                    label = { category ->
                        if (category == null) "All (${state.items.size})"
                        else "${category.label} (${state.items.count { it.category == category }})"
                    }
                )
            }
            if (state.isLoading) {
                // Wait for the first database read instead of flashing the empty state.
            } else if (visible.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Filled.RestaurantMenu,
                        title = "No dishes yet",
                        message = "Add your first menu item to start taking orders."
                    )
                }
            } else {
                items(visible, key = { it.id }) { item ->
                    MenuItemCard(item = item, onDelete = { pendingDelete = item })
                }
            }
        }
    }

    if (showAddSheet) {
        AddMenuItemSheet(
            onDismiss = { showAddSheet = false },
            onSave = onAddItem
        )
    }

    pendingDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            icon = { Icon(Icons.Filled.Delete, contentDescription = null) },
            title = { Text("Delete ${item.name}?") },
            text = { Text("This dish will be removed from the menu.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteItem(item)
                    pendingDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Keep") }
            }
        )
    }
}