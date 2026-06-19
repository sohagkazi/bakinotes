package com.bakitool.notes.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BakiDao {
    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun getAllCustomers(): Flow<List<Customer>>

    @Query("SELECT * FROM customers WHERE id = :customerId")
    fun getCustomerById(customerId: Long): Flow<Customer?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: Customer): Long

    @Update
    suspend fun updateCustomer(customer: Customer)

    @Query("DELETE FROM customers WHERE id = :customerId")
    suspend fun deleteCustomer(customerId: Long)

    @Query("SELECT * FROM transactions WHERE customerId = :customerId ORDER BY timestamp DESC")
    fun getTransactionsForCustomer(customerId: Long): Flow<List<Transaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactionInternal(transaction: Transaction): Long

    @Update
    suspend fun updateTransactionInternal(transaction: Transaction)

    @Query("DELETE FROM transactions WHERE id = :transactionId")
    suspend fun deleteTransactionInternal(transactionId: Long)

    @Query("SELECT * FROM transactions WHERE id = :transactionId")
    suspend fun getTransactionById(transactionId: Long): Transaction?

    @androidx.room.Transaction
    suspend fun insertTransaction(transaction: Transaction) {
        insertTransactionInternal(transaction)
        recalculateCustomerDue(transaction.customerId)
    }

    @androidx.room.Transaction
    suspend fun updateTransaction(transaction: Transaction) {
        updateTransactionInternal(transaction)
        recalculateCustomerDue(transaction.customerId)
    }

    @androidx.room.Transaction
    suspend fun deleteTransaction(transactionId: Long) {
        val transaction = getTransactionById(transactionId)
        if (transaction != null) {
            deleteTransactionInternal(transactionId)
            recalculateCustomerDue(transaction.customerId)
        }
    }

    @Query("SELECT SUM(CASE WHEN type = 'DUE' THEN amount ELSE -amount END) FROM transactions WHERE customerId = :customerId")
    suspend fun calculateTotalDue(customerId: Long): Double?

    @androidx.room.Transaction
    suspend fun recalculateCustomerDue(customerId: Long) {
        val calculated = calculateTotalDue(customerId) ?: 0.0
        updateCustomerDue(customerId, calculated)
    }

    @Query("UPDATE customers SET totalDue = :totalDue WHERE id = :customerId")
    suspend fun updateCustomerDue(customerId: Long, totalDue: Double)
}
