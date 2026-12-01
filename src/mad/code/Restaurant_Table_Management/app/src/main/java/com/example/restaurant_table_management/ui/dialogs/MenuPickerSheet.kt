package com.example.restaurant_table_management.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.restaurant_table_management.model.MenuCategory
import com.example.restaurant_table_management.model.MenuItem
import com.example.restaurant_table_management.ui.components.CategoryTile
import com.example.restaurant_table_management.ui.components.ChipChoiceRow
import com.example.restaurant_table_management.ui.components.EmptyState
import com.example.restaurant_table_management.ui.components.QuantityStepper
import com.example.restaurant_table_management.ui.util.formatPrice
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuPickerSheet(
    menu: List<MenuItem>,
    quantityOf: (Int) -> Int,
    onQuantityChange: (MenuItem, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var filter by remember { mutableStateOf<MenuCategory?>(null) }
    val visible = if (filter == null) menu else menu.filter { it.category == filter }
    val options: List<MenuCategory?> = listOf<MenuCategory?>(null) + MenuCategory.entries

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Text("Add items", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Tap Add, then adjust quantities live.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            ChipChoiceRow(
                options = options,
                selected = filter,
                onSelect = { filter = it },
                label = { it?.label ?: "All" }
            )
            Spacer(Modifier.height(8.dp))

            if (visible.isEmpty()) {
                EmptyState(
                    icon = Icons.Filled.RestaurantMenu,
                    title = "Nothing here",
                    message = "Add dishes from the Menu tab to see them here."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(visible, key = { it.id }) { item ->
                        PickerRow(item, quantityOf(item.id)) { onQuantityChange(item, it) }
                    }
                }
            }

            Button(
                onClick = { scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() } },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .height(52.dp)
            ) { Text("Done") }
        }
    }
}

@Composable
private fun PickerRow(item: MenuItem, quantity: Int, onQuantityChange: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryTile(item.category, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                item.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                formatPrice(item.price),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (quantity == 0) {
            FilledTonalButton(onClick = { onQuantityChange(1) }) { Text("Add") }
        } else {
            QuantityStepper(quantity, onQuantityChange)
        }
    }
}