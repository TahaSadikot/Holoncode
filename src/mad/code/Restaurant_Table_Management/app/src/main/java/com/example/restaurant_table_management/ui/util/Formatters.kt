package com.example.restaurant_table_management.ui.util

import java.util.Locale

/** 280.0 -> "₹280", 49.5 -> "₹49.50" */
fun formatPrice(amount: Double): String =
    if (amount % 1.0 == 0.0) "₹${amount.toLong()}"
    else "₹" + "%.2f".format(Locale.US, amount)