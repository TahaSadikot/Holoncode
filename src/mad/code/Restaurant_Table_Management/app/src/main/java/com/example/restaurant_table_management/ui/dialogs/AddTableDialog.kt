package com.example.restaurant_table_management.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TableRestaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun AddTableDialog(
    existingNumbers: Set<Int>,
    suggestedNumber: Int,
    onDismiss: () -> Unit,
    onConfirm: (number: Int, capacity: Int) -> Unit
) {
    var numberText by rememberSaveable { mutableStateOf(suggestedNumber.toString()) }
    var capacityText by rememberSaveable { mutableStateOf("4") }

    val number = numberText.toIntOrNull()
    val capacity = capacityText.toIntOrNull()

    val numberError: String? = when {
        numberText.isBlank() -> null
        number == null || number <= 0 -> "Enter a valid number"
        number in existingNumbers -> "Table $number already exists"
        else -> null
    }
    val capacityError: String? = when {
        capacityText.isBlank() -> null
        capacity == null || capacity !in 1..20 -> "Capacity must be 1 to 20"
        else -> null
    }
    val canSave = number != null && capacity != null && numberError == null && capacityError == null

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.TableRestaurant, contentDescription = null) },
        title = { Text("Add table") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = numberText,
                    onValueChange = { input -> numberText = input.filter { it.isDigit() }.take(3) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Table number") },
                    leadingIcon = { Icon(Icons.Filled.TableRestaurant, contentDescription = null) },
                    singleLine = true,
                    isError = numberError != null,
                    supportingText = { numberError?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next)
                )
                OutlinedTextField(
                    value = capacityText,
                    onValueChange = { input -> capacityText = input.filter { it.isDigit() }.take(2) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Seating capacity") },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    singleLine = true,
                    isError = capacityError != null,
                    supportingText = { capacityError?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done)
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = { if (number != null && capacity != null) onConfirm(number, capacity) }
            ) { Text("Add table") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}