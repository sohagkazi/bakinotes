package com.bakitool.notes.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bakitool.notes.data.BakiDatabase
import com.bakitool.notes.data.Customer
import com.bakitool.notes.data.Transaction
import com.bakitool.notes.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BakiViewModel(application: Application) : AndroidViewModel(application) {
    private val bakiDao = BakiDatabase.getDatabase(application).bakiDao()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _customers = bakiDao.getAllCustomers()

    val customersState: StateFlow<List<Customer>> = combine(_customers, _searchQuery) { list, query ->
        if (query.isBlank()) {
            list
        } else {
            list.filter { it.name.contains(query, ignoreCase = true) || it.phone.contains(query) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addCustomer(name: String, phone: String, initialDue: Double, initialDetails: String) {
        viewModelScope.launch {
            val customer = Customer(name = name, phone = phone, totalDue = 0.0)
            val customerId = bakiDao.insertCustomer(customer)
            if (initialDue > 0) {
                bakiDao.insertTransaction(
                    Transaction(
                        customerId = customerId,
                        amount = initialDue,
                        type = "DUE",
                        details = initialDetails,
                        notes = getApplication<Application>().getString(R.string.initial_due_note)
                    )
                )
            }
        }
    }

    fun deleteCustomer(customerId: Long) {
        viewModelScope.launch {
            bakiDao.deleteCustomer(customerId)
        }
    }

    fun addTransaction(customerId: Long, amount: Double, type: String, details: String, notes: String, customTime: Long?) {
        viewModelScope.launch {
            bakiDao.insertTransaction(
                Transaction(
                    customerId = customerId,
                    amount = amount,
                    type = type,
                    timestamp = customTime ?: System.currentTimeMillis(),
                    details = details,
                    notes = notes
                )
            )
        }
    }

    fun updateTransaction(transactionId: Long, customerId: Long, amount: Double, type: String, details: String, notes: String, timestamp: Long) {
        viewModelScope.launch {
            bakiDao.updateTransaction(
                Transaction(
                    id = transactionId,
                    customerId = customerId,
                    amount = amount,
                    type = type,
                    details = details,
                    notes = notes,
                    timestamp = timestamp
                )
            )
        }
    }

    fun deleteTransaction(transactionId: Long) {
        viewModelScope.launch {
            bakiDao.deleteTransaction(transactionId)
        }
    }

    fun getCustomer(customerId: Long): Flow<Customer?> {
        return bakiDao.getCustomerById(customerId)
    }

    fun getTransactions(customerId: Long): Flow<List<Transaction>> {
        return bakiDao.getTransactionsForCustomer(customerId)
    }
}
