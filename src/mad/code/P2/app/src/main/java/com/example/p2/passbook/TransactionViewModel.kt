package com.example.p2.passbook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TransactionViewModel(private val dao: TransactionDao) : ViewModel() {

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Database rows filtered by the selected category chip.
    val transactions: StateFlow<List<TransactionEntity>> =
        combine(dao.getAllTransactions(), _selectedCategory) { list, category ->
            if (category == "All") list else list.filter { it.category == category }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalCredit: StateFlow<Double> = dao.getTotalCredit()
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalDebit: StateFlow<Double> = dao.getTotalDebit()
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun selectCategory(category: String) { _selectedCategory.value = category }

    fun addTransaction(title: String, amount: Double, type: String, category: String) {
        viewModelScope.launch {
            dao.insert(TransactionEntity(title = title, amount = amount, type = type, category = category))
        }
    }

    fun deleteTransaction(t: TransactionEntity) { viewModelScope.launch { dao.delete(t) } }

    fun restoreTransaction(t: TransactionEntity) { viewModelScope.launch { dao.insert(t) } }

    fun loadSamples() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val hour = 60 * 60 * 1000L
            dao.insertAll(
                listOf(
                    TransactionEntity(title = "Monthly salary", amount = 45000.0, type = TxnType.CREDIT, category = "Salary", timestamp = now - 50 * hour),
                    TransactionEntity(title = "Electricity bill", amount = 1840.0, type = TxnType.DEBIT, category = "Bills", timestamp = now - 28 * hour),
                    TransactionEntity(title = "Zomato", amount = 350.0, type = TxnType.DEBIT, category = "Food", timestamp = now - 26 * hour),
                    TransactionEntity(title = "Metro recharge", amount = 500.0, type = TxnType.DEBIT, category = "Travel", timestamp = now - 5 * hour),
                    TransactionEntity(title = "Refund from Myntra", amount = 1299.0, type = TxnType.CREDIT, category = "Shopping", timestamp = now - 3 * hour),
                    TransactionEntity(title = "Chai and snacks", amount = 120.0, type = TxnType.DEBIT, category = "Food", timestamp = now - 1 * hour)
                )
            )
        }
    }
}

class TransactionViewModelFactory(private val dao: TransactionDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TransactionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TransactionViewModel(dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}