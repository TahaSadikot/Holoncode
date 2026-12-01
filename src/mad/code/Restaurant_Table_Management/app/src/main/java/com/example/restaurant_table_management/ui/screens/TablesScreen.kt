package com.example.restaurant_table_management.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.TableRestaurant
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.restaurant_table_management.ui.components.ChipChoiceRow
import com.example.restaurant_table_management.ui.components.EmptyState
import com.example.restaurant_table_management.ui.components.TableCard
import com.example.restaurant_table_management.ui.components.TableSummaryRow
import com.example.restaurant_table_management.ui.dialogs.AddTableDialog
import com.example.restaurant_table_management.ui.state.TableFilter
import com.example.restaurant_table_management.ui.state.TablesUiState
import com.example.restaurant_table_management.ui.util.toListPadding
import com.example.restaurant_table_management.viewmodel.TablesViewModel

/** Connects the ViewModel to the stateless [TablesScreen]. */
@Composable
fun TablesDestination(
    onOpenTable: (Int) -> Unit,
    viewModel: TablesViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TablesScreen(
        state = state,
        onTableClick = onOpenTable,
        onFilterChange = viewModel::onFilterChange,
        onAddTable = viewModel::addTable
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TablesScreen(
    state: TablesUiState,
    onTableClick: (Int) -> Unit,
    onFilterChange: (TableFilter) -> Unit,
    onAddTable: (number: Int, capacity: Int) -> Unit
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val visible = state.visibleTables

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            LargeTopAppBar(
                title = { Text("Floor plan") },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Add table") }
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 168.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = padding.toListPadding(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                TableSummaryRow(state.availableCount, state.occupiedCount)
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                ChipChoiceRow(
                    options = TableFilter.entries.toList(),
                    selected = state.filter,
                    onSelect = onFilterChange,
                    label = { filter ->
                        when (filter) {
                            TableFilter.All -> "All (${state.tables.size})"
                            TableFilter.Available -> "Available (${state.availableCount})"
                            TableFilter.Occupied -> "Occupied (${state.occupiedCount})"
                        }
                    }
                )
            }
            if (state.isLoading) {
                // Wait for the first database read instead of flashing the empty state.
            } else if (visible.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyState(
                        icon = Icons.Filled.TableRestaurant,
                        title = "No tables here",
                        message = "Try another filter or add a new table."
                    )
                }
            } else {
                items(visible, key = { it.table.id }) { item ->
                    TableCard(item = item, onClick = { onTableClick(item.table.id) })
                }
            }
        }
    }

    if (showAddDialog) {
        AddTableDialog(
            existingNumbers = state.existingNumbers,
            suggestedNumber = (state.existingNumbers.maxOrNull() ?: 0) + 1,
            onDismiss = { showAddDialog = false },
            onConfirm = { number, capacity ->
                onAddTable(number, capacity)
                showAddDialog = false
            }
        )
    }
}