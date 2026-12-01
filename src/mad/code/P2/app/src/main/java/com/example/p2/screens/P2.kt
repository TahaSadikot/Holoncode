package com.example.p2.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController


data class Restaurant(
    val id: Long,
    val name: String,
    val address: String,
    val phone: String,
    val cost: String,
    val type: String,
    val amenities: List<String>
)

data class RestaurantType(val title: String, val description: String)

val restaurantTypes = listOf(
    RestaurantType("Dine-In", "Full table service with indoor seating"),
    RestaurantType("Fast Food / Quick Service", "Counter service and quick takeaway"),
    RestaurantType("Cafe / Bistro", "Coffee, beverages, and light snacks"),
    RestaurantType("Cloud Kitchen / Delivery", "Online orders and doorstep delivery only"),
    RestaurantType("Buffet / Family Restaurant", "All-you-can-eat self-service spread")
)

val amenityOptions = listOf("AC", "Free Wi-Fi", "Valet Parking", "Pure Veg", "Outdoor Seating")

private val PrimaryBlue = Color(0xFF4C5E87)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun P2(navController: NavController) {

    // Form fields
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("500") }
    var selectedType by remember { mutableStateOf(restaurantTypes[0].title) }
    val selectedAmenities = remember { mutableStateListOf<String>() }

    // The list of registered restaurants (this drives the bottom cards)
    val restaurants = remember { mutableStateListOf<Restaurant>() }

    // Validation
    var showErrors by remember { mutableStateOf(false) }
    val nameError = name.trim().length < 3
    val addressError = address.isBlank()
    val phoneError = phone.length != 10
    val isValid = !nameError && !addressError && !phoneError

    fun resetForm() {
        name = ""; address = ""; phone = ""; cost = "500"
        selectedType = restaurantTypes[0].title
        selectedAmenities.clear()
        showErrors = false
    }

    fun registerRestaurant() {
        showErrors = true
        if (!isValid) return
        restaurants.add(
            0, // index 0 puts the newest restaurant on top
            Restaurant(
                id = System.currentTimeMillis(),
                name = name.trim(),
                address = address.trim(),
                phone = phone,
                cost = cost,
                type = selectedType,
                amenities = selectedAmenities.toList()
            )
        )
        resetForm()
    }


    Scaffold(
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0.dp),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFD0D7E5) // Gives color to the top bar
                ),
                title = {
                    Text(
                        text = "Practical 2",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0XFF4C5E87)
                        )
                    )
                },
                actions = {
                    // Outlined button matching the design image
                    OutlinedButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.padding(end = 16.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                            width = 1.dp
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0XFF4C5E87)
                        )
                    ) {
                        Text(
                            text = "← Back to Practicals",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Restaurant Registration",
                        style = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Fill in the details below to register a new dining establishment.",
                        fontSize = 16.sp,
                        color = Color.DarkGray
                    )
                }
            }
            item {
                BasicDetailsCard(
                    name = name, onNameChange = { name = it }, nameError = showErrors && nameError,
                    address = address, onAddressChange = { address = it }, addressError = showErrors && addressError,
                    phone = phone,
                    onPhoneChange = { input -> phone = input.filter { it.isDigit() }.take(10) },
                    phoneError = showErrors && phoneError,
                    cost = cost, onCostChange = { cost = it.filter { c -> c.isDigit() } }
                )
            }
            item {
                RestaurantTypeCard(
                    selectedType = selectedType,
                    onTypeSelected = { selectedType = it }
                )
            }
            item {
                AmenitiesCard(
                    selected = selectedAmenities,
                    onToggle = { amenity ->
                        if (amenity in selectedAmenities) selectedAmenities.remove(amenity)
                        else selectedAmenities.add(amenity)
                    }
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedButton(
                        onClick = { resetForm() },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Reset", fontSize = 18.sp)
                    }
                    Button(
                        onClick = { registerRestaurant() },
                        modifier = Modifier.weight(1.5f).height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text("Register Restaurant", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            item {
                Column {
                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Registered Establishments", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text("(${restaurants.size})", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    }
                }
            }
            items(restaurants, key = { it.id }) { restaurant ->
                RestaurantCard(
                    restaurant = restaurant,
                    onDelete = { restaurants.remove(restaurant) }
                )
            }
        }
    }
}


@Composable
fun BasicDetailsCard(
    name: String, onNameChange: (String) -> Unit, nameError: Boolean,
    address: String, onAddressChange: (String) -> Unit, addressError: Boolean,
    phone: String, onPhoneChange: (String) -> Unit, phoneError: Boolean,
    cost: String, onCostChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F6FD)),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Basic Details", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)

            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Restaurant Name *") },
                leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                supportingText = { Text("Minimum 3 characters") },
                isError = nameError,
                singleLine = true,
                shape = RoundedCornerShape(20.dp)
            )

            OutlinedTextField(
                value = address,
                onValueChange = onAddressChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Address / Location *") },
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                supportingText = { Text("Enter full street address") },
                isError = addressError,
                shape = RoundedCornerShape(20.dp)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = onPhoneChange,
                    modifier = Modifier.weight(1.5f),
                    label = { Text("Phone *") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    supportingText = { Text("${phone.length}/10 digits") },
                    isError = phoneError,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(20.dp)
                )
                OutlinedTextField(
                    value = cost,
                    onValueChange = onCostChange,
                    modifier = Modifier.weight(1f),
                    label = { Text("Cost (₹)") },
                    supportingText = { Text("For two") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(20.dp)
                )
            }
        }
    }
}


@Composable
fun RestaurantTypeCard(selectedType: String, onTypeSelected: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F6FD)),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = PrimaryBlue)
                Spacer(Modifier.width(12.dp))
                Text("Restaurant Type *", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
            }
            Spacer(Modifier.height(8.dp))
            Text("Select the operational category of your restaurant:", color = Color.DarkGray)
            HorizontalDivider(Modifier.padding(vertical = 12.dp))

            restaurantTypes.forEach { type ->
                val isSelected = type.title == selectedType
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = isSelected,
                            onClick = { onTypeSelected(type.title) },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = isSelected, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            type.title,
                            fontSize = 18.sp,
                            color = if (isSelected) PrimaryBlue else Color.Black
                        )
                        Text(type.description, fontSize = 14.sp, color = Color.DarkGray)
                    }
                }
            }
        }
    }
}



@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AmenitiesCard(selected: List<String>, onToggle: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F6FD)),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text("Available Amenities", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
            Spacer(Modifier.height(8.dp))
            Text("Tap to select the facilities available at your venue:", color = Color.DarkGray)
            Spacer(Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                amenityOptions.forEach { amenity ->
                    FilterChip(
                        selected = amenity in selected,
                        onClick = { onToggle(amenity) },
                        label = { Text(amenity) }
                    )
                }
            }
        }
    }
}



@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RestaurantCard(restaurant: Restaurant, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F6FD)),
        border = BorderStroke(1.dp, Color.Gray)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(Modifier.weight(1f)) {
                    Text(restaurant.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFD6E4FF)) {
                        Text(
                            restaurant.type,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = PrimaryBlue
                        )
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFB3261E))
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray)
                Spacer(Modifier.width(8.dp))
                Text(restaurant.address, fontSize = 18.sp)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Phone, contentDescription = null, tint = Color.Gray)
                    Spacer(Modifier.width(8.dp))
                    Text("+91 ${restaurant.phone}", fontSize = 16.sp)
                }
                Text("₹${restaurant.cost} for two", fontWeight = FontWeight.Medium)
            }

            if (restaurant.amenities.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    restaurant.amenities.forEach { amenity ->
                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFE1E2EC)) {
                            Text(
                                amenity,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                fontSize = 13.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun P2Preview() {
    // rememberNavController() creates a mock controller suitable for Android Studio layout previews
    val mockNavController = androidx.navigation.compose.rememberNavController()

    P2(navController = mockNavController)
}

