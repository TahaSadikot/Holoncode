package com.example.restaurant_table_management.data

import com.example.restaurant_table_management.data.local.dao.OpenLineRow
import com.example.restaurant_table_management.data.local.entity.MenuItemEntity
import com.example.restaurant_table_management.data.local.entity.RestaurantTableEntity
import com.example.restaurant_table_management.model.MenuItem
import com.example.restaurant_table_management.model.OrderLine
import com.example.restaurant_table_management.model.RestaurantTable

// Database rows -> plain UI models, so screens never depend on Room classes.

fun RestaurantTableEntity.toModel() = RestaurantTable(
    id = id,
    number = number,
    capacity = capacity,
    isOccupied = isOccupied
)

fun MenuItemEntity.toModel() = MenuItem(
    id = id,
    name = name,
    price = price,
    category = category
)

fun OpenLineRow.toModel() = OrderLine(
    menuItemId = menuItemId,
    name = name,
    unitPrice = unitPrice,
    quantity = quantity
)
