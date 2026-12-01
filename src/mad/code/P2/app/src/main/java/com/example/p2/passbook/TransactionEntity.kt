package com.example.p2.passbook

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val amount: Double,
    val type: String,        // "CREDIT" or "DEBIT"
    val category: String,    // Food, Bills, ...
    val timestamp: Long = System.currentTimeMillis()
)

object TxnType {
    const val CREDIT = "CREDIT"
    const val DEBIT = "DEBIT"
}

object TxnCategory {
    val all = listOf("Food", "Bills", "Shopping", "Travel", "Salary", "Other")
}